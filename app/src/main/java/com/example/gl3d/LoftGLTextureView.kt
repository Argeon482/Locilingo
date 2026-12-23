package com.example.gl3d

import android.content.Context
import android.graphics.SurfaceTexture
import android.opengl.EGL14
import android.opengl.EGLConfig
import android.opengl.EGLContext
import android.opengl.EGLDisplay
import android.opengl.EGLSurface
import android.util.Log
import android.view.TextureView

/**
 * Hardware-accelerated TextureView hosting a dedicated EGL14 OpenGL ES 3.0 render thread.
 * Unlike GLSurfaceView (which creates a separate child SurfaceControl that can deadlock
 * Android 14+ SurfaceSyncGroup transactions inside Jetpack Compose), TextureView composites
 * seamlessly within the main Compose ViewRootImpl surface with zero sync timeouts or Z-order glitches.
 */
class LoftGLTextureView(
    context: Context,
    private val renderer: LoftSceneRenderer
) : TextureView(context), TextureView.SurfaceTextureListener {

    private var renderThread: RenderThread? = null
    @Volatile
    private var lifecyclePaused = false

    init {
        isOpaque = true
        surfaceTextureListener = this
    }

    fun onHostResume() {
        lifecyclePaused = false
        renderThread?.setPaused(false)
    }

    fun onHostPause() {
        lifecyclePaused = true
        renderThread?.setPaused(true)
    }

    override fun onSurfaceTextureAvailable(surface: SurfaceTexture, width: Int, height: Int) {
        stopThread()
        val thread = RenderThread(surface, width, height, renderer, lifecyclePaused)
        renderThread = thread
        thread.start()
    }

    override fun onSurfaceTextureSizeChanged(surface: SurfaceTexture, width: Int, height: Int) {
        renderThread?.onResize(width, height)
    }

    override fun onSurfaceTextureDestroyed(surface: SurfaceTexture): Boolean {
        stopThread()
        return true
    }

    override fun onSurfaceTextureUpdated(surface: SurfaceTexture) = Unit

    private fun stopThread() {
        val thread = renderThread ?: return
        renderThread = null
        thread.requestExit()
        runCatching { thread.join(600) }
    }

    private class RenderThread(
        private val surfaceTexture: SurfaceTexture,
        initialWidth: Int,
        initialHeight: Int,
        private val renderer: LoftSceneRenderer,
        initialPaused: Boolean
    ) : Thread("LoftGL3DRenderThread") {

        private val lock = Object()
        @Volatile
        private var shouldExit = false
        @Volatile
        private var paused = initialPaused
        @Volatile
        private var pendingWidth = initialWidth
        @Volatile
        private var pendingHeight = initialHeight
        @Volatile
        private var sizeDirty = true

        private var eglDisplay: EGLDisplay = EGL14.EGL_NO_DISPLAY
        private var eglContext: EGLContext = EGL14.EGL_NO_CONTEXT
        private var eglSurface: EGLSurface = EGL14.EGL_NO_SURFACE

        fun setPaused(isPaused: Boolean) {
            synchronized(lock) {
                paused = isPaused
                lock.notifyAll()
            }
        }

        fun onResize(width: Int, height: Int) {
            synchronized(lock) {
                pendingWidth = width.coerceAtLeast(1)
                pendingHeight = height.coerceAtLeast(1)
                sizeDirty = true
                lock.notifyAll()
            }
        }

        fun requestExit() {
            synchronized(lock) {
                shouldExit = true
                lock.notifyAll()
            }
        }

        override fun run() {
            if (!initEgl()) {
                releaseEgl()
                return
            }

            try {
                renderer.onSurfaceCreated(null, null)
                while (!shouldExit) {
                    var w = 1
                    var h = 1
                    var resized = false
                    synchronized(lock) {
                        while (paused && !shouldExit) {
                            runCatching { lock.wait(250) }
                        }
                        if (shouldExit) break
                        if (sizeDirty) {
                            w = pendingWidth
                            h = pendingHeight
                            sizeDirty = false
                            resized = true
                        }
                    }

                    if (resized) {
                        renderer.onSurfaceChanged(null, w, h)
                    }

                    val frameStartMs = System.nanoTime() / 1_000_000L
                    renderer.onDrawFrame(null)
                    if (!EGL14.eglSwapBuffers(eglDisplay, eglSurface)) {
                        val err = EGL14.eglGetError()
                        if (err == EGL14.EGL_CONTEXT_LOST) {
                            break
                        }
                    }

                    // Gentle frame pacing (~60fps cap + guaranteed yield so UI thread never starves)
                    val elapsedMs = (System.nanoTime() / 1_000_000L) - frameStartMs
                    val sleepMs = (16L - elapsedMs).coerceAtLeast(2L)
                    runCatching { sleep(sleepMs) }
                }
            } catch (t: Throwable) {
                Log.e(TAG, "3D render loop terminated", t)
            } finally {
                releaseEgl()
            }
        }

        private fun initEgl(): Boolean {
            eglDisplay = EGL14.eglGetDisplay(EGL14.EGL_DEFAULT_DISPLAY)
            if (eglDisplay == EGL14.EGL_NO_DISPLAY) return false

            val version = IntArray(2)
            if (!EGL14.eglInitialize(eglDisplay, version, 0, version, 1)) return false

            val config = chooseEglConfig(eglDisplay) ?: return false

            val contextAttribs = intArrayOf(
                EGL14.EGL_CONTEXT_CLIENT_VERSION, 3,
                EGL14.EGL_NONE
            )
            eglContext = EGL14.eglCreateContext(
                eglDisplay,
                config,
                EGL14.EGL_NO_CONTEXT,
                contextAttribs,
                0
            )
            if (eglContext == EGL14.EGL_NO_CONTEXT) {
                Log.e(TAG, "Failed to create OpenGL ES 3.0 context: ${EGL14.eglGetError()}")
                return false
            }

            val surfaceAttribs = intArrayOf(EGL14.EGL_NONE)
            eglSurface = EGL14.eglCreateWindowSurface(
                eglDisplay,
                config,
                surfaceTexture,
                surfaceAttribs,
                0
            )
            if (eglSurface == EGL14.EGL_NO_SURFACE) {
                Log.e(TAG, "Failed to create EGL window surface: ${EGL14.eglGetError()}")
                return false
            }

            if (!EGL14.eglMakeCurrent(eglDisplay, eglSurface, eglSurface, eglContext)) {
                Log.e(TAG, "eglMakeCurrent failed: ${EGL14.eglGetError()}")
                return false
            }
            return true
        }

        private fun chooseEglConfig(display: EGLDisplay): EGLConfig? {
            val attempts = arrayOf(
                intArrayOf(
                    EGL14.EGL_RENDERABLE_TYPE, EGL_OPENGL_ES3_BIT,
                    EGL14.EGL_SURFACE_TYPE, EGL14.EGL_WINDOW_BIT,
                    EGL14.EGL_RED_SIZE, 8,
                    EGL14.EGL_GREEN_SIZE, 8,
                    EGL14.EGL_BLUE_SIZE, 8,
                    EGL14.EGL_ALPHA_SIZE, 8,
                    EGL14.EGL_DEPTH_SIZE, 16,
                    EGL14.EGL_NONE
                ),
                intArrayOf(
                    EGL14.EGL_RENDERABLE_TYPE, EGL14.EGL_OPENGL_ES2_BIT,
                    EGL14.EGL_SURFACE_TYPE, EGL14.EGL_WINDOW_BIT,
                    EGL14.EGL_RED_SIZE, 8,
                    EGL14.EGL_GREEN_SIZE, 8,
                    EGL14.EGL_BLUE_SIZE, 8,
                    EGL14.EGL_DEPTH_SIZE, 16,
                    EGL14.EGL_NONE
                )
            )
            val configs = arrayOfNulls<EGLConfig>(1)
            val numConfigs = IntArray(1)
            for (attribs in attempts) {
                if (EGL14.eglChooseConfig(display, attribs, 0, configs, 0, 1, numConfigs, 0) &&
                    numConfigs[0] > 0 && configs[0] != null
                ) {
                    return configs[0]
                }
            }
            return null
        }

        private fun releaseEgl() {
            if (eglDisplay != EGL14.EGL_NO_DISPLAY) {
                EGL14.eglMakeCurrent(
                    eglDisplay,
                    EGL14.EGL_NO_SURFACE,
                    EGL14.EGL_NO_SURFACE,
                    EGL14.EGL_NO_CONTEXT
                )
                if (eglSurface != EGL14.EGL_NO_SURFACE) {
                    EGL14.eglDestroySurface(eglDisplay, eglSurface)
                }
                if (eglContext != EGL14.EGL_NO_CONTEXT) {
                    EGL14.eglDestroyContext(eglDisplay, eglContext)
                }
                EGL14.eglTerminate(eglDisplay)
            }
            eglSurface = EGL14.EGL_NO_SURFACE
            eglContext = EGL14.EGL_NO_CONTEXT
            eglDisplay = EGL14.EGL_NO_DISPLAY
        }
    }

    companion object {
        private const val TAG = "LoftGLTextureView"
        private const val EGL_OPENGL_ES3_BIT = 0x0040
    }
}
