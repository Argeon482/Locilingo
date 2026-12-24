package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.DirectionsWalk
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Hearing
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material.icons.rounded.WbTwilight
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.gl3d.Loft3DViewport
import com.example.ui.theme.GlassBorderLight
import com.example.ui.theme.LocalLociGenderColors
import com.example.ui.theme.LociLingoTheme
import com.example.ui.theme.ObsidianPin
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )
        setContent {
            LociLingoTheme {
                val viewModel: PalaceViewModel = viewModel()
                LociLingoScreen(viewModel = viewModel)
            }
        }
    }
}

@Composable
fun LociLingoScreen(
    viewModel: PalaceViewModel
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    // System back closes House Pathway sheet or Close-Up inspection first, then returns to Explore mode
    BackHandler(
        enabled = uiState.showHousePathwaySheet ||
            uiState.selectedExploreLocusId != null ||
            uiState.mode != PalaceMode.EXPLORE
    ) {
        when {
            uiState.showHousePathwaySheet -> viewModel.dismissHousePathway()
            uiState.selectedExploreLocusId != null -> viewModel.dismissExploreSheet()
            else -> viewModel.selectMode(PalaceMode.EXPLORE)
        }
    }

    LaunchedEffect(uiState.statusNotice) {
        if (uiState.statusNotice != null) {
            delay(2400)
            viewModel.clearStatusNotice()
        }
    }

    val findItSpotlightId = if (
        uiState.mode == PalaceMode.FIND_IT &&
        uiState.findItSession.isSpotlightHintActive
    ) {
        uiState.findItSession.targetLocusId
    } else {
        null
    }

    val onPinTapped: (Int) -> Unit = { id ->
        if (uiState.mode == PalaceMode.EXPLORE) {
            viewModel.openExplorePin(id)
        } else if (uiState.mode == PalaceMode.WALK_RECALL && id == uiState.walkSession.activeLocusId) {
            if (uiState.walkSession.isAnswerRevealed) {
                uiState.activeWalkLocus?.let { viewModel.speakSpanish(it.spanishFull) }
            } else {
                viewModel.showWalkHint()
            }
        }
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        val isWideLayout = maxWidth >= 680.dp

        // 1. FULL-BLEED REAL-TIME OPENGL ES 3.0 ARCHITECTURAL LOFT VIEWPORT
        Loft3DViewport(
            roomId = uiState.currentRoomId,
            loci = uiState.loci,
            progressMap = uiState.progressMap,
            engine = viewModel.gameEngine,
            atmosphere = uiState.atmosphere,
            mode = uiState.mode,
            selectedExploreLocusId = uiState.selectedExploreLocusId,
            activeWalkLocusId = uiState.walkSession.activeLocusId,
            isWalkCompleted = uiState.walkSession.isCompleted,
            findItSpotlightLocusId = findItSpotlightId,
            showExplorePins = uiState.showExploreVisualAids,
            onFurnitureTapped = viewModel::onFurnitureTapped,
            onPinTapped = onPinTapped,
            modifier = Modifier.fillMaxSize()
        )

        // Subtle architectural top vignette scrim so floating glass HUD stays razor-sharp
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(185.dp)
                .align(Alignment.TopCenter)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color(0xD80B0E12),
                            Color(0x780B0E12),
                            Color.Transparent
                        )
                    )
                )
        )

        // 2. FLOATING FROSTED-SLATE TOP HUD
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.TopCenter)
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 8.dp)
        ) {
            PalaceTopBar(
                currentRoom = uiState.currentRoom,
                totalRooms = uiState.rooms.size,
                streak = uiState.streak,
                dueCount = uiState.dueCount,
                masteredCount = uiState.masteredCount,
                totalCount = uiState.loci.size,
                isSfxMuted = uiState.isSfxMuted,
                onOpenPathway = viewModel::openHousePathway,
                onToggleSfxMuted = viewModel::toggleSfxMuted
            )

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                ModeSegmentedToggle(
                    selectedMode = uiState.mode,
                    onSelectMode = viewModel::selectMode,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Secondary compact architectural bar: Atmosphere + Prev/Next Room Pathway + Pins toggle
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                AtmosphereCyclePill(
                    atmosphere = uiState.atmosphere,
                    onClick = viewModel::cycleAtmosphere
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    RoomStepCapsule(
                        hasPrevious = uiState.hasPreviousRoom,
                        hasNext = uiState.hasNextRoom,
                        onPreviousRoom = viewModel::goToPreviousRoom,
                        onNextRoom = viewModel::goToNextRoom
                    )

                    if (uiState.mode == PalaceMode.EXPLORE && uiState.selectedExploreLocusId == null) {
                        Spacer(modifier = Modifier.width(4.dp))
                        Surface(
                            onClick = viewModel::toggleExploreVisualAids,
                            shape = RoundedCornerShape(50),
                            color = ObsidianPin.copy(alpha = 0.78f),
                            border = BorderStroke(1.dp, GlassBorderLight),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("visual_aids_toggle_button")
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                            ) {
                                Icon(
                                    imageVector = if (uiState.showExploreVisualAids) {
                                        Icons.Rounded.Visibility
                                    } else {
                                        Icons.Rounded.VisibilityOff
                                    },
                                    contentDescription = stringResource(
                                        if (uiState.showExploreVisualAids) R.string.visual_aids_on_cd else R.string.visual_aids_off_cd
                                    ),
                                    tint = if (uiState.showExploreVisualAids) {
                                        MaterialTheme.colorScheme.primary
                                    } else {
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                    },
                                    modifier = Modifier.size(15.dp)
                                )
                                Spacer(modifier = Modifier.width(5.dp))
                                Text(
                                    text = if (uiState.showExploreVisualAids) "Pins" else "Hidden",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
            }
        }

        // 3. FLOATING STATUS TOAST (centered neatly below the top HUD)
        StatusToastOverlay(
            notice = uiState.statusNotice ?: uiState.ttsError,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .statusBarsPadding()
                .padding(top = 166.dp)
        )

        // 4. FLOATING BOTTOM (OR SIDE-DOCKED ON TABLETS) ACTION & CLOSE-UP INSPECTION DECK
        Box(
            modifier = Modifier
                .align(if (isWideLayout) Alignment.BottomEnd else Alignment.BottomCenter)
                .then(
                    if (isWideLayout) {
                        Modifier
                            .widthIn(max = 410.dp)
                            .padding(end = 16.dp, bottom = 14.dp)
                    } else {
                        Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp)
                    }
                )
                .navigationBarsPadding()
        ) {
            ModeActionPanel(
                uiState = uiState,
                viewModel = viewModel
            )
        }

        // 5. FULL 10-ROOM ARCHITECTURAL HOUSE PATHWAY SHEET
        AnimatedVisibility(
            visible = uiState.showHousePathwaySheet,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier.fillMaxSize()
        ) {
            HousePathwaySheet(
                uiState = uiState,
                onSelectRoom = viewModel::selectRoom,
                onDismiss = viewModel::dismissHousePathway
            )
        }
    }
}

@Composable
private fun ModeActionPanel(
    uiState: PalaceUiState,
    viewModel: PalaceViewModel
) {
    when (uiState.mode) {
        PalaceMode.EXPLORE -> {
            val selectedLocus = uiState.selectedExploreLocus
            if (selectedLocus != null) {
                AnimatedVisibility(
                    visible = true,
                    enter = fadeIn() + slideInVertically { it / 3 },
                    exit = fadeOut() + slideOutVertically { it / 3 }
                ) {
                    ExploreCloseUpDeck(
                        locus = selectedLocus,
                        progress = uiState.progressMap[selectedLocus.id],
                        effectiveHook = uiState.effectiveMemoryHook(selectedLocus),
                        onReplayAction = { viewModel.replayObjectAction(selectedLocus.id) },
                        onSpeakText = viewModel::speakSpanish,
                        onSaveCustomHook = { updatedHook ->
                            viewModel.saveCustomMemoryHook(selectedLocus.id, updatedHook)
                        },
                        onToggleMastered = { viewModel.toggleMastered(selectedLocus.id) },
                        onDismiss = viewModel::dismissExploreSheet
                    )
                }
            } else {
                ExploreQuickBar(
                    loci = uiState.loci,
                    progressMap = uiState.progressMap,
                    onPinSelect = viewModel::openExplorePin
                )
            }
        }

        PalaceMode.WALK_RECALL -> {
            val activeLocus = uiState.activeWalkLocus
            if (uiState.walkSession.isCompleted || activeLocus == null) {
                WalkCompleteCard(
                    roomSpanishTitle = uiState.currentRoom.spanishTitle,
                    streak = uiState.streak,
                    masteredCount = uiState.masteredCount,
                    totalCount = uiState.loci.size,
                    nextRoomTitle = uiState.nextRoom?.title,
                    onNextRoom = if (uiState.hasNextRoom) viewModel::goToNextRoom else null,
                    onWalkAgain = { viewModel.startWalkSession(WalkFilter.ALL) },
                    onBackToExplore = { viewModel.selectMode(PalaceMode.EXPLORE) }
                )
            } else {
                WalkRecallCard(
                    locus = activeLocus,
                    progress = uiState.progressMap[activeLocus.id],
                    effectiveHook = uiState.effectiveMemoryHook(activeLocus),
                    session = uiState.walkSession,
                    dueCount = uiState.dueCount,
                    unmasteredCount = uiState.unmasteredCount,
                    onChangeFilter = viewModel::startWalkSession,
                    onSelectGenderGuess = viewModel::selectWalkGenderGuess,
                    onShowMemoryHint = viewModel::showWalkHint,
                    onRevealAnswer = viewModel::revealWalkAnswer,
                    onSpeakText = viewModel::speakSpanish,
                    onGrade = viewModel::gradeWalkLocus
                )
            }
        }

        PalaceMode.FIND_IT -> {
            val session = uiState.findItSession
            if (session.isCompleted || uiState.activeFindItLocus == null) {
                FindItCompleteCard(
                    firstTryHits = session.firstTryHits,
                    totalCount = session.queue.size.coerceAtLeast(1),
                    streak = uiState.streak,
                    nextRoomTitle = uiState.nextRoom?.title,
                    onNextRoom = if (uiState.hasNextRoom) viewModel::goToNextRoom else null,
                    onPlayAgain = { viewModel.startFindItSession(session.usePhrasePrompt) },
                    onBackToExplore = { viewModel.selectMode(PalaceMode.EXPLORE) }
                )
            } else {
                val lastMatched = session.lastMatchedLocusId?.let { id ->
                    uiState.loci.find { it.id == id }
                }
                FindItCard(
                    session = session,
                    lastMatchedLocus = lastMatched,
                    isTtsSpeaking = uiState.isTtsSpeaking,
                    onSelectPromptType = viewModel::setFindItPromptType,
                    onReplayAudio = viewModel::replayFindItAudio,
                    onActivateSpotlight = viewModel::activateFindItSpotlightHint
                )
            }
        }
    }
}

@Composable
private fun PalaceTopBar(
    currentRoom: PalaceRoom,
    totalRooms: Int,
    streak: Int,
    dueCount: Int,
    masteredCount: Int,
    totalCount: Int,
    isSfxMuted: Boolean,
    onOpenPathway: () -> Unit,
    onToggleSfxMuted: () -> Unit
) {
    val genderColors = LocalLociGenderColors.current
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier.fillMaxWidth()
    ) {
        Surface(
            onClick = onOpenPathway,
            shape = RoundedCornerShape(16.dp),
            color = ObsidianPin.copy(alpha = 0.80f),
            border = BorderStroke(1.dp, GlassBorderLight),
            modifier = Modifier
                .weight(1f)
                .minimumInteractiveComponentSize()
                .testTag("house_pathway_button")
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp)
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(24.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary)
                ) {
                    Text(
                        text = currentRoom.id.toString(),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = currentRoom.title,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${currentRoom.spanishTitle} · ${currentRoom.id}/$totalRooms",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(modifier = Modifier.width(4.dp))
                Icon(
                    imageVector = Icons.Rounded.KeyboardArrowDown,
                    contentDescription = stringResource(R.string.open_pathway_cd),
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp)
                )
            }
        }

        Spacer(modifier = Modifier.width(6.dp))

        Row(
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onToggleSfxMuted,
                modifier = Modifier.testTag("sfx_mute_button")
            ) {
                Icon(
                    imageVector = if (isSfxMuted) {
                        Icons.AutoMirrored.Rounded.VolumeOff
                    } else {
                        Icons.AutoMirrored.Rounded.VolumeUp
                    },
                    contentDescription = stringResource(
                        if (isSfxMuted) R.string.sfx_unmute_cd else R.string.sfx_mute_cd
                    ),
                    tint = if (isSfxMuted) {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    } else {
                        MaterialTheme.colorScheme.primary
                    },
                    modifier = Modifier.size(20.dp)
                )
            }

            Surface(
                shape = RoundedCornerShape(50),
                color = if (dueCount > 0 && masteredCount > 0) {
                    genderColors.streakAccent.copy(alpha = 0.20f)
                } else {
                    ObsidianPin.copy(alpha = 0.78f)
                },
                border = BorderStroke(
                    width = 1.dp,
                    color = if (dueCount > 0 && masteredCount > 0) {
                        genderColors.streakAccent.copy(alpha = 0.55f)
                    } else {
                        GlassBorderLight
                    }
                ),
                modifier = Modifier.testTag("due_or_mastered_badge")
            ) {
                Text(
                    text = if (dueCount > 0 && masteredCount > 0) {
                        stringResource(R.string.due_badge, dueCount)
                    } else {
                        stringResource(R.string.mastered_progress, masteredCount, totalCount)
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                )
            }

            Surface(
                shape = RoundedCornerShape(50),
                color = ObsidianPin.copy(alpha = 0.78f),
                border = BorderStroke(1.dp, genderColors.streakAccent.copy(alpha = 0.45f)),
                modifier = Modifier.testTag("streak_badge")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.LocalFireDepartment,
                        contentDescription = stringResource(R.string.streak_label),
                        tint = genderColors.streakAccent,
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(modifier = Modifier.width(3.dp))
                    Text(
                        text = streak.toString(),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }
    }
}

@Composable
private fun RoomStepCapsule(
    hasPrevious: Boolean,
    hasNext: Boolean,
    onPreviousRoom: () -> Unit,
    onNextRoom: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(50),
        color = ObsidianPin.copy(alpha = 0.78f),
        border = BorderStroke(1.dp, GlassBorderLight)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(
                onClick = onPreviousRoom,
                enabled = hasPrevious,
                modifier = Modifier.testTag("prev_room_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                    contentDescription = stringResource(R.string.prev_room_cd),
                    tint = if (hasPrevious) {
                        MaterialTheme.colorScheme.onSurface
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.35f)
                    },
                    modifier = Modifier.size(20.dp)
                )
            }
            IconButton(
                onClick = onNextRoom,
                enabled = hasNext,
                modifier = Modifier.testTag("next_room_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                    contentDescription = stringResource(R.string.next_room_cd),
                    tint = if (hasNext) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.35f)
                    },
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@Composable
private fun AtmosphereCyclePill(
    atmosphere: RoomAtmosphere,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val (icon, labelRes, tint) = when (atmosphere) {
        RoomAtmosphere.MORNING -> Triple(Icons.Rounded.WbSunny, R.string.atmosphere_morning, Color(0xFFF3CE74))
        RoomAtmosphere.GOLDEN_HOUR -> Triple(Icons.Rounded.WbTwilight, R.string.atmosphere_golden, Color(0xFFF09F63))
        RoomAtmosphere.CANDLELIT_DUSK -> Triple(Icons.Rounded.NightsStay, R.string.atmosphere_dusk, Color(0xFFA8C2EC))
    }

    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(50),
        color = ObsidianPin.copy(alpha = 0.78f),
        border = BorderStroke(1.dp, GlassBorderLight),
        modifier = modifier
            .minimumInteractiveComponentSize()
            .testTag("atmosphere_cycle_button")
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 11.dp, vertical = 7.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = stringResource(R.string.atmosphere_cycle_cd),
                tint = tint,
                modifier = Modifier.size(15.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = stringResource(labelRes),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
private fun ModeSegmentedToggle(
    selectedMode: PalaceMode,
    onSelectMode: (PalaceMode) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = ObsidianPin.copy(alpha = 0.80f),
        border = BorderStroke(1.dp, GlassBorderLight),
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            SegmentedTabItem(
                label = stringResource(R.string.mode_explore),
                icon = Icons.Rounded.Explore,
                selected = selectedMode == PalaceMode.EXPLORE,
                onClick = { onSelectMode(PalaceMode.EXPLORE) },
                testTag = "mode_explore_tab",
                modifier = Modifier.weight(1f)
            )
            SegmentedTabItem(
                label = stringResource(R.string.mode_walk_recall),
                icon = Icons.AutoMirrored.Rounded.DirectionsWalk,
                selected = selectedMode == PalaceMode.WALK_RECALL,
                onClick = { onSelectMode(PalaceMode.WALK_RECALL) },
                testTag = "mode_walk_recall_tab",
                modifier = Modifier.weight(1f)
            )
            SegmentedTabItem(
                label = stringResource(R.string.mode_find_it),
                icon = Icons.Rounded.Hearing,
                selected = selectedMode == PalaceMode.FIND_IT,
                onClick = { onSelectMode(PalaceMode.FIND_IT) },
                testTag = "mode_find_it_tab",
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun SegmentedTabItem(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    val background = if (selected) MaterialTheme.colorScheme.primary else Color.Transparent
    val contentColor = if (selected) {
        MaterialTheme.colorScheme.onPrimary
    } else {
        MaterialTheme.colorScheme.onSurfaceVariant
    }

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .height(48.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(background)
            .clickable(onClick = onClick)
            .testTag(testTag)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = contentColor,
                modifier = Modifier.size(17.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = contentColor,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun ExploreQuickBar(
    loci: List<LocusItem>,
    progressMap: Map<Int, LocusProgress>,
    onPinSelect: (Int) -> Unit
) {
    val genderColors = LocalLociGenderColors.current
    val nowMs = System.currentTimeMillis()
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.88f),
        shadowElevation = 10.dp,
        border = BorderStroke(1.dp, GlassBorderLight),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 11.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.TouchApp,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = stringResource(R.string.explore_hint),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Spacer(modifier = Modifier.width(8.dp))

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    LegendDot(color = genderColors.masculineAccent, label = "el")
                    LegendDot(color = genderColors.feminineAccent, label = "la")
                }
            }

            Spacer(modifier = Modifier.height(9.dp))

            LazyRow(
                contentPadding = PaddingValues(horizontal = 14.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(loci, key = { it.id }) { locus ->
                    val progress = progressMap[locus.id]
                    val strength = SrsScheduler.memoryStrength(progress, nowMs)
                    val isOverdue = SrsScheduler.isOverdueLearned(progress, nowMs)
                    val accent = if (locus.gender == NounGender.MASCULINE) {
                        genderColors.masculineAccent
                    } else {
                        genderColors.feminineAccent
                    }
                    Surface(
                        onClick = { onPinSelect(locus.id) },
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.92f),
                        border = BorderStroke(
                            width = 1.dp,
                            color = when {
                                isOverdue -> genderColors.streakAccent.copy(alpha = 0.7f)
                                strength >= 0.5f -> genderColors.masteredAccent.copy(alpha = 0.65f)
                                else -> MaterialTheme.colorScheme.outlineVariant
                            }
                        ),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("quick_locus_chip_${locus.id}")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 10.dp)
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(22.dp)
                                    .clip(CircleShape)
                                    .background(accent)
                            ) {
                                Text(
                                    text = locus.roomOrder.toString(),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color(0xFF0F1215),
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Spacer(modifier = Modifier.width(7.dp))
                            Text(
                                text = locus.landmark,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            if (isOverdue) {
                                Spacer(modifier = Modifier.width(6.dp))
                                Box(
                                    modifier = Modifier
                                        .size(7.dp)
                                        .clip(CircleShape)
                                        .background(genderColors.streakAccent)
                                )
                            } else if (strength >= 0.5f) {
                                Spacer(modifier = Modifier.width(5.dp))
                                Icon(
                                    imageVector = Icons.Rounded.Check,
                                    contentDescription = null,
                                    tint = genderColors.masteredAccent,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LegendDot(
    color: Color,
    label: String
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(color)
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = color
        )
    }
}

@Composable
private fun StatusToastOverlay(
    notice: String?,
    modifier: Modifier = Modifier
) {
    AnimatedVisibility(
        visible = !notice.isNullOrBlank(),
        enter = fadeIn(),
        exit = fadeOut(),
        modifier = modifier
    ) {
        Surface(
            shape = RoundedCornerShape(50),
            color = ObsidianPin.copy(alpha = 0.88f),
            border = BorderStroke(1.dp, GlassBorderLight),
            shadowElevation = 6.dp
        ) {
            Text(
                text = notice.orEmpty(),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
            )
        }
    }
}
