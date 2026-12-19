package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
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
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.DirectionsWalk
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.theme.LocalLociGenderColors
import com.example.ui.theme.LociLingoTheme
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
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

    LaunchedEffect(uiState.statusNotice) {
        if (uiState.statusNotice != null) {
            delay(2400)
            viewModel.clearStatusNotice()
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets.safeDrawing
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp)
        ) {
            Spacer(modifier = Modifier.height(6.dp))

            PalaceTopBar(
                streak = uiState.streak,
                masteredCount = uiState.masteredCount,
                totalCount = uiState.loci.size,
                isSfxMuted = uiState.isSfxMuted,
                onToggleSfxMuted = viewModel::toggleSfxMuted
            )

            Spacer(modifier = Modifier.height(10.dp))

            ModeSegmentedToggle(
                selectedMode = uiState.mode,
                onSelectMode = viewModel::selectMode
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Compute which loci display their procedural visual memory aids on the canvas
            val visibleMemoryAidIds = when (uiState.mode) {
                PalaceMode.EXPLORE -> if (uiState.showExploreVisualAids) {
                    uiState.loci.map { it.id }.toSet()
                } else {
                    emptySet()
                }
                PalaceMode.WALK_RECALL -> {
                    val activeId = uiState.walkSession.activeLocusId
                    if (activeId != null && (uiState.walkSession.isHintShown || uiState.walkSession.isAnswerRevealed)) {
                        setOf(activeId)
                    } else {
                        emptySet()
                    }
                }
            }

            // Adaptive canvas + controls layout (Compact phone vs Expanded tablet/landscape)
            BoxWithConstraints(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                val isWideLayout = maxWidth >= 680.dp

                if (isWideLayout) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(bottom = 12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .weight(1.25f)
                                .fillMaxHeight()
                        ) {
                            KitchenCanvas(
                                loci = uiState.loci,
                                progressMap = uiState.progressMap,
                                engine = viewModel.gameEngine,
                                mode = uiState.mode,
                                activeWalkLocusId = uiState.walkSession.activeLocusId,
                                isWalkCompleted = uiState.walkSession.isCompleted,
                                visibleMemoryAidIds = visibleMemoryAidIds,
                                showExploreVisualAids = uiState.showExploreVisualAids,
                                onToggleExploreVisualAids = viewModel::toggleExploreVisualAids,
                                onFurnitureTapped = viewModel::onFurnitureTapped,
                                onPinTapped = { id ->
                                    if (uiState.mode == PalaceMode.EXPLORE) {
                                        viewModel.openExplorePin(id)
                                    } else if (id == uiState.walkSession.activeLocusId) {
                                        if (uiState.walkSession.isAnswerRevealed) {
                                            uiState.activeWalkLocus?.let { viewModel.speakSpanish(it.spanishFull) }
                                        } else {
                                            viewModel.showWalkHint()
                                        }
                                    }
                                }
                            )
                            StatusToastOverlay(
                                notice = uiState.statusNotice ?: uiState.ttsError,
                                modifier = Modifier
                                    .align(Alignment.TopCenter)
                                    .padding(top = 12.dp)
                            )
                        }

                        Column(
                            verticalArrangement = Arrangement.Center,
                            modifier = Modifier
                                .weight(0.9f)
                                .fillMaxHeight()
                        ) {
                            ModeActionPanel(
                                uiState = uiState,
                                viewModel = viewModel
                            )
                        }
                    }
                } else {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(bottom = 12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth()
                        ) {
                            KitchenCanvas(
                                loci = uiState.loci,
                                progressMap = uiState.progressMap,
                                engine = viewModel.gameEngine,
                                mode = uiState.mode,
                                activeWalkLocusId = uiState.walkSession.activeLocusId,
                                isWalkCompleted = uiState.walkSession.isCompleted,
                                visibleMemoryAidIds = visibleMemoryAidIds,
                                showExploreVisualAids = uiState.showExploreVisualAids,
                                onToggleExploreVisualAids = viewModel::toggleExploreVisualAids,
                                onFurnitureTapped = viewModel::onFurnitureTapped,
                                onPinTapped = { id ->
                                    if (uiState.mode == PalaceMode.EXPLORE) {
                                        viewModel.openExplorePin(id)
                                    } else if (id == uiState.walkSession.activeLocusId) {
                                        if (uiState.walkSession.isAnswerRevealed) {
                                            uiState.activeWalkLocus?.let { viewModel.speakSpanish(it.spanishFull) }
                                        } else {
                                            viewModel.showWalkHint()
                                        }
                                    }
                                }
                            )
                            StatusToastOverlay(
                                notice = uiState.statusNotice ?: uiState.ttsError,
                                modifier = Modifier
                                    .align(Alignment.TopCenter)
                                    .padding(top = 10.dp)
                            )
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        ModeActionPanel(
                            uiState = uiState,
                            viewModel = viewModel
                        )
                    }
                }
            }
        }
    }

    // Explore mode vocabulary detail sheet
    val selectedLocus = uiState.selectedExploreLocus
    if (uiState.mode == PalaceMode.EXPLORE && selectedLocus != null) {
        ExploreLocusBottomSheet(
            locus = selectedLocus,
            isMastered = uiState.isMastered(selectedLocus.id),
            onSpeakText = viewModel::speakSpanish,
            onToggleMastered = { viewModel.toggleMastered(selectedLocus.id) },
            onDismiss = viewModel::dismissExploreSheet
        )
    }
}

@Composable
private fun ModeActionPanel(
    uiState: PalaceUiState,
    viewModel: PalaceViewModel
) {
    when (uiState.mode) {
        PalaceMode.EXPLORE -> {
            ExploreQuickBar(
                loci = uiState.loci,
                progressMap = uiState.progressMap,
                onPinSelect = viewModel::openExplorePin
            )
        }

        PalaceMode.WALK_RECALL -> {
            val activeLocus = uiState.activeWalkLocus
            if (uiState.walkSession.isCompleted || activeLocus == null) {
                WalkCompleteCard(
                    streak = uiState.streak,
                    masteredCount = uiState.masteredCount,
                    totalCount = uiState.loci.size,
                    onWalkAgain = { viewModel.startWalkSession(WalkFilter.ALL) },
                    onBackToExplore = { viewModel.selectMode(PalaceMode.EXPLORE) },
                    modifier = Modifier.navigationBarsPadding()
                )
            } else {
                WalkRecallCard(
                    locus = activeLocus,
                    session = uiState.walkSession,
                    unmasteredCount = uiState.unmasteredCount,
                    onChangeFilter = viewModel::startWalkSession,
                    onShowMemoryHint = viewModel::showWalkHint,
                    onRevealAnswer = viewModel::revealWalkAnswer,
                    onSpeakText = viewModel::speakSpanish,
                    onStillFuzzy = viewModel::markWalkStillFuzzy,
                    onGotIt = viewModel::markWalkGotIt,
                    modifier = Modifier.navigationBarsPadding()
                )
            }
        }
    }
}

@Composable
private fun PalaceTopBar(
    streak: Int,
    masteredCount: Int,
    totalCount: Int,
    isSfxMuted: Boolean,
    onToggleSfxMuted: () -> Unit
) {
    val genderColors = LocalLociGenderColors.current
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = stringResource(R.string.app_name),
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = "${stringResource(R.string.room_title)} · ${stringResource(R.string.room_subtitle)}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        Row(
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Sound Effects Mute / Unmute toggle (48.dp touch target)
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

            // Mastered counter pill
            Surface(
                shape = RoundedCornerShape(50),
                color = MaterialTheme.colorScheme.surfaceContainer,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Text(
                    text = stringResource(R.string.mastered_progress, masteredCount, totalCount),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                )
            }

            // Recall Streak flame badge
            Surface(
                shape = RoundedCornerShape(50),
                color = genderColors.streakAccent.copy(alpha = 0.16f),
                modifier = Modifier.testTag("streak_badge")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.LocalFireDepartment,
                        contentDescription = stringResource(R.string.streak_label),
                        tint = genderColors.streakAccent,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(3.dp))
                    Text(
                        text = streak.toString(),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }
    }
}

@Composable
private fun ModeSegmentedToggle(
    selectedMode: PalaceMode,
    onSelectMode: (PalaceMode) -> Unit
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth()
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
            .clip(RoundedCornerShape(14.dp))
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
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = contentColor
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
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 2.dp,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp)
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

                // Compact Gender Color Legend (el = Blue, la = Coral)
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    LegendDot(color = genderColors.masculineAccent, label = "el")
                    LegendDot(color = genderColors.feminineAccent, label = "la")
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Quick scrollable landmark pills for 1-tap inspection alongside direct canvas taps
            LazyRow(
                contentPadding = PaddingValues(horizontal = 14.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(loci, key = { it.id }) { locus ->
                    val isMastered = progressMap[locus.id]?.mastered == true
                    val accent = if (locus.gender == NounGender.MASCULINE) {
                        genderColors.masculineAccent
                    } else {
                        genderColors.feminineAccent
                    }
                    Surface(
                        onClick = { onPinSelect(locus.id) },
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surfaceContainer,
                        border = BorderStroke(
                            width = 1.dp,
                            color = if (isMastered) {
                                genderColors.masteredAccent.copy(alpha = 0.6f)
                            } else {
                                MaterialTheme.colorScheme.outlineVariant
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
                                    text = locus.id.toString(),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Spacer(modifier = Modifier.width(7.dp))
                            Text(
                                text = locus.landmark,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            if (isMastered) {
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
            color = MaterialTheme.colorScheme.inverseSurface.copy(alpha = 0.92f),
            shadowElevation = 4.dp
        ) {
            Text(
                text = notice.orEmpty(),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.inverseOnSurface,
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
            )
        }
    }
}
