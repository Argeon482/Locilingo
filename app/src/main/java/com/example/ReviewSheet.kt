package com.example

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import com.example.ui.theme.GlassBorderLight
import com.example.ui.theme.LocalLociGenderColors

/**
 * Non-obscuring frosted-slate Close-Up Inspection Deck docked at the lower edge so the live
 * OpenGL ES 3.0 close-up of the animated fixture stays prominently visible above it.
 */
@Composable
fun ExploreCloseUpDeck(
    locus: LocusItem,
    progress: LocusProgress?,
    effectiveHook: String,
    onReplayAction: () -> Unit,
    onSpeakText: (String) -> Unit,
    onSaveCustomHook: (String?) -> Unit,
    onToggleMastered: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val genderColors = LocalLociGenderColors.current
    val isMasculine = locus.gender == NounGender.MASCULINE
    val accentColor = if (isMasculine) genderColors.masculineAccent else genderColors.feminineAccent
    val containerColor = if (isMasculine) genderColors.masculineContainer else genderColors.feminineContainer
    val onContainerColor = if (isMasculine) genderColors.masculineOnContainer else genderColors.feminineOnContainer

    val isMastered = progress?.mastered == true
    val strength = SrsScheduler.memoryStrength(progress)
    val statusLabel = SrsScheduler.formatStatusLabel(progress)
    val hasCustomHook = !progress?.customMemoryHook.isNullOrBlank()

    var isEditingHook by remember(locus.id) { mutableStateOf(false) }
    var draftHook by remember(locus.id, effectiveHook) { mutableStateOf(effectiveHook) }

    Surface(
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.90f),
        shadowElevation = 12.dp,
        border = BorderStroke(1.dp, GlassBorderLight),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 390.dp)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp, vertical = 14.dp)
        ) {
            // Header: Pin badge, Landmark, Gender Tag, and Close Button
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Surface(
                    shape = CircleShape,
                    color = accentColor,
                    modifier = Modifier.size(28.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = locus.roomOrder.toString(),
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF0F1215)
                        )
                    }
                }
                Text(
                    text = locus.landmark,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f)
                )
                GenderTagPill(
                    isMasculine = isMasculine,
                    containerColor = containerColor,
                    contentColor = onContainerColor
                )
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("close_inspection_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = stringResource(R.string.close_sheet_cd),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Primary Spanish Word + English + Live 3D Action & TTS buttons
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    ColorCodedSpanishWord(
                        locus = locus,
                        accentColor = accentColor,
                        large = true
                    )
                    Text(
                        text = locus.english,
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                FilledTonalIconButton(
                    onClick = onReplayAction,
                    colors = IconButtonDefaults.filledTonalIconButtonColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        contentColor = MaterialTheme.colorScheme.primary
                    ),
                    modifier = Modifier.testTag("replay_3d_action_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PlayArrow,
                        contentDescription = stringResource(R.string.replay_action),
                        modifier = Modifier.size(22.dp)
                    )
                }

                Spacer(modifier = Modifier.width(4.dp))

                FilledTonalIconButton(
                    onClick = { onSpeakText(locus.spanishFull) },
                    colors = IconButtonDefaults.filledTonalIconButtonColors(
                        containerColor = containerColor,
                        contentColor = accentColor
                    ),
                    modifier = Modifier.testTag("explore_speak_word_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                        contentDescription = stringResource(R.string.speak_word_cd),
                        modifier = Modifier.size(22.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // SM-2 Memory Strength progress bar
            MemoryStrengthRow(
                strength = strength,
                statusLabel = statusLabel,
                barColor = if (SrsScheduler.isOverdueLearned(progress)) {
                    genderColors.streakAccent
                } else {
                    genderColors.masteredAccent
                }
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Sensory / Action Memory Hook with offline inline editor
            EditableMemoryHookCard(
                memoryHook = effectiveHook,
                hookKeyword = locus.hookKeyword,
                hasCustomHook = hasCustomHook,
                isEditing = isEditingHook,
                draftHook = draftHook,
                accentColor = accentColor,
                onStartEdit = {
                    draftHook = effectiveHook
                    isEditingHook = true
                },
                onDraftChanged = { draftHook = it },
                onSave = {
                    onSaveCustomHook(draftHook)
                    isEditingHook = false
                },
                onResetDefault = {
                    onSaveCustomHook(null)
                    draftHook = locus.memoryHook
                    isEditingHook = false
                },
                onCancelEdit = {
                    draftHook = effectiveHook
                    isEditingHook = false
                }
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Context sentence + audio playback
            ExampleSentenceCard(
                exampleSpanish = locus.exampleSpanish,
                exampleEnglish = locus.exampleEnglish,
                onSpeak = { onSpeakText(locus.exampleSpanish) },
                buttonTag = "explore_speak_phrase_button",
                compact = true
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Interactive 3D Action + Familiar toggle row
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                OutlinedButton(
                    onClick = onReplayAction,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("trigger_3d_action_pill")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PlayArrow,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = stringResource(R.string.replay_action),
                        style = MaterialTheme.typography.labelLarge,
                        maxLines = 1
                    )
                }

                if (isMastered) {
                    Button(
                        onClick = onToggleMastered,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = genderColors.masteredAccent,
                            contentColor = Color(0xFF0A1D12)
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(0.95f)
                            .height(48.dp)
                            .testTag("mark_familiar_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = stringResource(R.string.marked_familiar),
                            style = MaterialTheme.typography.labelLarge,
                            maxLines = 1
                        )
                    }
                } else {
                    FilledTonalButton(
                        onClick = onToggleMastered,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(0.95f)
                            .height(48.dp)
                            .testTag("mark_familiar_button")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.CheckCircle,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = stringResource(R.string.mark_familiar),
                            style = MaterialTheme.typography.labelLarge,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun WalkRecallCard(
    locus: LocusItem,
    progress: LocusProgress?,
    effectiveHook: String,
    session: WalkSessionState,
    dueCount: Int,
    unmasteredCount: Int,
    onChangeFilter: (WalkFilter) -> Unit,
    onSelectGenderGuess: (NounGender) -> Unit,
    onShowMemoryHint: () -> Unit,
    onRevealAnswer: () -> Unit,
    onSpeakText: (String) -> Unit,
    onGrade: (RecallGrade) -> Unit,
    modifier: Modifier = Modifier
) {
    val genderColors = LocalLociGenderColors.current
    val isMasculine = locus.gender == NounGender.MASCULINE
    val accentColor = if (isMasculine) genderColors.masculineAccent else genderColors.feminineAccent
    val containerColor = if (isMasculine) genderColors.masculineContainer else genderColors.feminineContainer
    val onContainerColor = if (isMasculine) genderColors.masculineOnContainer else genderColors.feminineOnContainer

    Surface(
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.90f),
        shadowElevation = 12.dp,
        border = BorderStroke(1.dp, GlassBorderLight),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 14.dp)
        ) {
            // Walk step header + Due / New / All filter
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = stringResource(
                            R.string.walk_step_counter,
                            session.currentStepNumber,
                            session.queue.size.coerceAtLeast(1)
                        ),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    if (locus.id in session.requeuedIds) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = genderColors.fuzzyAccent.copy(alpha = 0.18f)
                        ) {
                            Text(
                                text = "Retry",
                                style = MaterialTheme.typography.labelSmall,
                                color = genderColors.fuzzyAccent,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }
                    }
                }

                WalkFilterToggleRow(
                    selected = session.filter,
                    dueCount = dueCount,
                    unmasteredCount = unmasteredCount,
                    onSelect = onChangeFilter
                )
            }

            Spacer(modifier = Modifier.height(8.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
            Spacer(modifier = Modifier.height(10.dp))

            AnimatedContent(
                targetState = session.isAnswerRevealed,
                transitionSpec = { fadeIn() togetherWith fadeOut() },
                label = "recall_reveal"
            ) { revealed ->
                if (!revealed) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .verticalScroll(rememberScrollState())
                    ) {
                        Text(
                            text = stringResource(R.string.pin_landmark_header, locus.roomOrder, locus.landmark),
                            style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = stringResource(R.string.recall_prompt),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        GenderQuickCheckRow(
                            expectedGender = locus.gender,
                            selectedGuess = session.selectedGenderGuess,
                            onSelectGuess = onSelectGenderGuess
                        )

                        // Non-spoiler Memory Hint paired with the live 3D close-up animation above
                        if (session.isHintShown) {
                            Spacer(modifier = Modifier.height(10.dp))
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = containerColor.copy(alpha = 0.72f),
                                border = BorderStroke(1.dp, accentColor.copy(alpha = 0.42f)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("walk_memory_hint_box")
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(
                                                imageVector = Icons.Rounded.Lightbulb,
                                                contentDescription = null,
                                                tint = accentColor,
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(
                                                text = stringResource(R.string.hint_active_label),
                                                style = MaterialTheme.typography.labelMedium,
                                                color = accentColor
                                            )
                                        }
                                        Surface(
                                            shape = RoundedCornerShape(50),
                                            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.85f)
                                        ) {
                                            Text(
                                                text = stringResource(R.string.hint_article_clue, locus.article),
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = accentColor,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                            )
                                        }
                                    }

                                    HighlightedHookText(
                                        memoryHook = effectiveHook,
                                        hookKeyword = locus.hookKeyword,
                                        accentColor = accentColor,
                                        baseColor = onContainerColor,
                                        compact = true
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            if (!session.isHintShown) {
                                OutlinedButton(
                                    onClick = onShowMemoryHint,
                                    shape = RoundedCornerShape(14.dp),
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("show_memory_hint_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Lightbulb,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = stringResource(R.string.show_memory_hint),
                                        style = MaterialTheme.typography.labelLarge,
                                        maxLines = 1
                                    )
                                }
                            }
                            Button(
                                onClick = onRevealAnswer,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("reveal_answer_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Visibility,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = stringResource(R.string.reveal_answer),
                                    style = MaterialTheme.typography.labelLarge,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                } else {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .verticalScroll(rememberScrollState())
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = stringResource(R.string.pin_landmark_header, locus.roomOrder, locus.landmark),
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    GenderTagPill(
                                        isMasculine = isMasculine,
                                        containerColor = containerColor,
                                        contentColor = onContainerColor
                                    )
                                }
                                Spacer(modifier = Modifier.height(3.dp))
                                ColorCodedSpanishWord(
                                    locus = locus,
                                    accentColor = accentColor,
                                    large = false
                                )
                                Text(
                                    text = locus.english,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            FilledTonalIconButton(
                                onClick = { onSpeakText(locus.spanishFull) },
                                colors = IconButtonDefaults.filledTonalIconButtonColors(
                                    containerColor = containerColor,
                                    contentColor = accentColor
                                ),
                                modifier = Modifier.testTag("walk_speak_word_button")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                                    contentDescription = stringResource(R.string.speak_word_cd),
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        MemoryHookCompactCard(
                            memoryHook = effectiveHook,
                            hookKeyword = locus.hookKeyword,
                            accentColor = accentColor
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        ExampleSentenceCard(
                            exampleSpanish = locus.exampleSpanish,
                            exampleEnglish = locus.exampleEnglish,
                            onSpeak = { onSpeakText(locus.exampleSpanish) },
                            buttonTag = "walk_speak_phrase_button",
                            compact = true
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            SrsGradeButton(
                                label = stringResource(R.string.still_fuzzy),
                                intervalPreview = SrsScheduler.formatIntervalPreview(progress, RecallGrade.STILL_FUZZY),
                                containerColor = genderColors.fuzzyAccent.copy(alpha = 0.18f),
                                contentColor = genderColors.fuzzyAccent,
                                onClick = { onGrade(RecallGrade.STILL_FUZZY) },
                                tag = "still_fuzzy_button",
                                modifier = Modifier.weight(1f)
                            )
                            SrsGradeButton(
                                label = stringResource(R.string.got_it),
                                intervalPreview = SrsScheduler.formatIntervalPreview(progress, RecallGrade.GOT_IT),
                                containerColor = genderColors.masteredAccent,
                                contentColor = Color(0xFF0A1D12),
                                onClick = { onGrade(RecallGrade.GOT_IT) },
                                tag = "got_it_button",
                                modifier = Modifier.weight(1.1f)
                            )
                            SrsGradeButton(
                                label = stringResource(R.string.easy_grade),
                                intervalPreview = SrsScheduler.formatIntervalPreview(progress, RecallGrade.EASY),
                                containerColor = genderColors.masculineContainer,
                                contentColor = genderColors.masculineOnContainer,
                                onClick = { onGrade(RecallGrade.EASY) },
                                tag = "easy_grade_button",
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun WalkCompleteCard(
    roomSpanishTitle: String,
    streak: Int,
    masteredCount: Int,
    totalCount: Int,
    nextRoomTitle: String? = null,
    onNextRoom: (() -> Unit)? = null,
    onWalkAgain: () -> Unit,
    onBackToExplore: () -> Unit,
    modifier: Modifier = Modifier
) {
    val genderColors = LocalLociGenderColors.current
    Surface(
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.90f),
        shadowElevation = 12.dp,
        border = BorderStroke(1.dp, GlassBorderLight),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 18.dp)
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(genderColors.streakAccent.copy(alpha = 0.18f))
            ) {
                Icon(
                    imageVector = Icons.Rounded.EmojiEvents,
                    contentDescription = null,
                    tint = genderColors.streakAccent,
                    modifier = Modifier.size(26.dp)
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = stringResource(R.string.walk_complete_title),
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = stringResource(R.string.walk_complete_subtitle_room, roomSpanishTitle),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    modifier = Modifier.weight(1f)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                        modifier = Modifier.padding(vertical = 11.dp, horizontal = 10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.LocalFireDepartment,
                            contentDescription = null,
                            tint = genderColors.streakAccent,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "$streak ${stringResource(R.string.streak_label)}",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    modifier = Modifier.weight(1f)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                        modifier = Modifier.padding(vertical = 11.dp, horizontal = 10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = null,
                            tint = genderColors.masteredAccent,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = stringResource(R.string.mastered_progress, masteredCount, totalCount),
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                OutlinedButton(
                    onClick = onBackToExplore,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("back_to_explore_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Explore,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = stringResource(R.string.back_to_explore),
                        style = MaterialTheme.typography.labelLarge
                    )
                }
                Button(
                    onClick = onWalkAgain,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("walk_again_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = stringResource(R.string.walk_again),
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }

            if (nextRoomTitle != null && onNextRoom != null) {
                Spacer(modifier = Modifier.height(10.dp))
                Button(
                    onClick = onNextRoom,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("walk_next_room_button")
                ) {
                    Text(
                        text = stringResource(R.string.next_room_button, nextRoomTitle),
                        style = MaterialTheme.typography.labelLarge
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun MemoryStrengthRow(
    strength: Float,
    statusLabel: String,
    barColor: Color
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = stringResource(R.string.memory_strength_label),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = statusLabel,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
        Spacer(modifier = Modifier.height(5.dp))
        LinearProgressIndicator(
            progress = { strength.coerceIn(0f, 1f) },
            color = barColor,
            trackColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            strokeCap = StrokeCap.Round,
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(50))
        )
    }
}

@Composable
private fun GenderQuickCheckRow(
    expectedGender: NounGender,
    selectedGuess: NounGender?,
    onSelectGuess: (NounGender) -> Unit
) {
    val genderColors = LocalLociGenderColors.current
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            text = stringResource(R.string.gender_check_label),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        GenderQuickChip(
            gender = NounGender.MASCULINE,
            expectedGender = expectedGender,
            selectedGuess = selectedGuess,
            accent = genderColors.masculineAccent,
            container = genderColors.masculineContainer,
            onClick = { onSelectGuess(NounGender.MASCULINE) },
            tag = "gender_guess_el_button"
        )
        GenderQuickChip(
            gender = NounGender.FEMININE,
            expectedGender = expectedGender,
            selectedGuess = selectedGuess,
            accent = genderColors.feminineAccent,
            container = genderColors.feminineContainer,
            onClick = { onSelectGuess(NounGender.FEMININE) },
            tag = "gender_guess_la_button"
        )
    }
}

@Composable
private fun GenderQuickChip(
    gender: NounGender,
    expectedGender: NounGender,
    selectedGuess: NounGender?,
    accent: Color,
    container: Color,
    onClick: () -> Unit,
    tag: String
) {
    val genderColors = LocalLociGenderColors.current
    val isSelected = selectedGuess == gender
    val isCorrect = isSelected && gender == expectedGender
    val isWrong = isSelected && gender != expectedGender

    val bgColor = when {
        isCorrect -> genderColors.masteredAccent.copy(alpha = 0.18f)
        isWrong -> genderColors.fuzzyAccent.copy(alpha = 0.18f)
        else -> container.copy(alpha = 0.65f)
    }
    val borderColor = when {
        isCorrect -> genderColors.masteredAccent
        isWrong -> genderColors.fuzzyAccent
        else -> accent.copy(alpha = 0.55f)
    }
    val textColor = when {
        isCorrect -> genderColors.masteredAccent
        isWrong -> genderColors.fuzzyAccent
        else -> accent
    }

    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        color = bgColor,
        border = BorderStroke(1.2.dp, borderColor),
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .testTag(tag)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)
        ) {
            Text(
                text = gender.article,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = textColor
            )
            if (isCorrect) {
                Spacer(modifier = Modifier.width(4.dp))
                Icon(
                    imageVector = Icons.Rounded.Check,
                    contentDescription = null,
                    tint = genderColors.masteredAccent,
                    modifier = Modifier.size(15.dp)
                )
            } else if (isWrong) {
                Spacer(modifier = Modifier.width(4.dp))
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = null,
                    tint = genderColors.fuzzyAccent,
                    modifier = Modifier.size(15.dp)
                )
            }
        }
    }
}

@Composable
private fun SrsGradeButton(
    label: String,
    intervalPreview: String,
    containerColor: Color,
    contentColor: Color,
    onClick: () -> Unit,
    tag: String,
    modifier: Modifier = Modifier
) {
    Button(
        onClick = onClick,
        colors = ButtonDefaults.buttonColors(
            containerColor = containerColor,
            contentColor = contentColor
        ),
        shape = RoundedCornerShape(14.dp),
        contentPadding = PaddingValues(horizontal = 6.dp, vertical = 6.dp),
        modifier = modifier
            .height(54.dp)
            .testTag(tag)
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                maxLines = 1
            )
            Text(
                text = intervalPreview,
                style = MaterialTheme.typography.labelSmall,
                color = contentColor.copy(alpha = 0.80f),
                maxLines = 1
            )
        }
    }
}

@Composable
private fun WalkFilterToggleRow(
    selected: WalkFilter,
    dueCount: Int,
    unmasteredCount: Int,
    onSelect: (WalkFilter) -> Unit
) {
    Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
        if (dueCount > 0) {
            FilterPillChip(
                label = stringResource(R.string.walk_filter_due, dueCount),
                selected = selected == WalkFilter.DUE,
                onClick = { onSelect(WalkFilter.DUE) },
                tag = "walk_filter_due_chip"
            )
        }
        if (unmasteredCount > 0 && unmasteredCount != dueCount) {
            FilterPillChip(
                label = stringResource(R.string.walk_filter_unmastered, unmasteredCount),
                selected = selected == WalkFilter.UNMASTERED,
                onClick = { onSelect(WalkFilter.UNMASTERED) },
                tag = "walk_filter_unmastered_chip"
            )
        }
        FilterPillChip(
            label = stringResource(R.string.walk_filter_all),
            selected = selected == WalkFilter.ALL,
            onClick = { onSelect(WalkFilter.ALL) },
            tag = "walk_filter_all_chip"
        )
    }
}

@Composable
private fun FilterPillChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    tag: String
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(50),
        color = if (selected) {
            MaterialTheme.colorScheme.primaryContainer
        } else {
            MaterialTheme.colorScheme.surfaceContainer
        },
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .testTag(tag)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = if (selected) {
                MaterialTheme.colorScheme.onPrimaryContainer
            } else {
                MaterialTheme.colorScheme.onSurfaceVariant
            },
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp)
        )
    }
}

@Composable
private fun GenderTagPill(
    isMasculine: Boolean,
    containerColor: Color,
    contentColor: Color
) {
    Surface(
        shape = RoundedCornerShape(50),
        color = containerColor
    ) {
        Text(
            text = if (isMasculine) {
                stringResource(R.string.gender_masculine)
            } else {
                stringResource(R.string.gender_feminine)
            },
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = contentColor,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
        )
    }
}

@Composable
private fun ColorCodedSpanishWord(
    locus: LocusItem,
    accentColor: Color,
    large: Boolean
) {
    val style = if (large) {
        MaterialTheme.typography.headlineLarge
    } else {
        MaterialTheme.typography.headlineMedium
    }
    Text(
        text = buildAnnotatedString {
            withStyle(SpanStyle(color = accentColor, fontWeight = FontWeight.Bold)) {
                append(locus.article)
            }
            append(" ")
            withStyle(SpanStyle(color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)) {
                append(locus.nounWithoutArticle)
            }
        },
        style = style
    )
}

@Composable
private fun EditableMemoryHookCard(
    memoryHook: String,
    hookKeyword: String,
    hasCustomHook: Boolean,
    isEditing: Boolean,
    draftHook: String,
    accentColor: Color,
    onStartEdit: () -> Unit,
    onDraftChanged: (String) -> Unit,
    onSave: () -> Unit,
    onResetDefault: () -> Unit,
    onCancelEdit: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(start = 14.dp, end = 6.dp, top = 6.dp, bottom = 10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        tint = accentColor,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (hasCustomHook) {
                            "${stringResource(R.string.memory_hook_label)} · Custom"
                        } else {
                            stringResource(R.string.memory_hook_label)
                        },
                        style = MaterialTheme.typography.labelMedium,
                        color = accentColor
                    )
                }

                if (!isEditing) {
                    IconButton(
                        onClick = onStartEdit,
                        modifier = Modifier.testTag("edit_memory_hook_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Edit,
                            contentDescription = stringResource(R.string.edit_hook_cd),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            if (isEditing) {
                Column(modifier = Modifier.padding(end = 8.dp)) {
                    OutlinedTextField(
                        value = draftHook,
                        onValueChange = onDraftChanged,
                        placeholder = { Text(stringResource(R.string.custom_hook_placeholder)) },
                        minLines = 2,
                        maxLines = 4,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("custom_hook_text_field")
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        if (hasCustomHook) {
                            TextButton(
                                onClick = onResetDefault,
                                modifier = Modifier.testTag("reset_hook_button")
                            ) {
                                Text(stringResource(R.string.reset_hook))
                            }
                        } else {
                            TextButton(onClick = onCancelEdit) {
                                Text("Cancel")
                            }
                        }
                        Button(
                            onClick = onSave,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("save_hook_button")
                        ) {
                            Text(stringResource(R.string.save_hook))
                        }
                    }
                }
            } else {
                Box(modifier = Modifier.padding(end = 8.dp)) {
                    HighlightedHookText(
                        memoryHook = memoryHook,
                        hookKeyword = hookKeyword,
                        accentColor = accentColor,
                        baseColor = MaterialTheme.colorScheme.onSurface,
                        compact = true
                    )
                }
            }
        }
    }
}

@Composable
private fun MemoryHookCompactCard(
    memoryHook: String,
    hookKeyword: String,
    accentColor: Color
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Rounded.AutoAwesome,
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = stringResource(R.string.memory_hook_label),
                    style = MaterialTheme.typography.labelMedium,
                    color = accentColor
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            HighlightedHookText(
                memoryHook = memoryHook,
                hookKeyword = hookKeyword,
                accentColor = accentColor,
                baseColor = MaterialTheme.colorScheme.onSurface,
                compact = true
            )
        }
    }
}

@Composable
private fun HighlightedHookText(
    memoryHook: String,
    hookKeyword: String,
    accentColor: Color,
    baseColor: Color,
    compact: Boolean
) {
    Text(
        text = buildAnnotatedString {
            val idx = memoryHook.indexOf(hookKeyword, ignoreCase = true)
            if (idx >= 0) {
                append(memoryHook.substring(0, idx))
                withStyle(
                    SpanStyle(
                        fontWeight = FontWeight.Bold,
                        fontStyle = FontStyle.Italic,
                        color = accentColor
                    )
                ) {
                    append(memoryHook.substring(idx, idx + hookKeyword.length))
                }
                append(memoryHook.substring(idx + hookKeyword.length))
            } else {
                append(memoryHook)
            }
        },
        style = if (compact) MaterialTheme.typography.bodyMedium else MaterialTheme.typography.bodyLarge,
        color = baseColor
    )
}

@Composable
private fun ExampleSentenceCard(
    exampleSpanish: String,
    exampleEnglish: String,
    onSpeak: () -> Unit,
    buttonTag: String,
    compact: Boolean = false
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(
                start = 14.dp,
                end = 8.dp,
                top = if (compact) 8.dp else 12.dp,
                bottom = if (compact) 8.dp else 12.dp
            )
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.example_phrase_label),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = exampleSpanish,
                    style = if (compact) MaterialTheme.typography.bodyMedium else MaterialTheme.typography.bodyLarge,
                    fontStyle = FontStyle.Italic,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = exampleEnglish,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            FilledTonalIconButton(
                onClick = onSpeak,
                modifier = Modifier.testTag(buttonTag)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                    contentDescription = stringResource(R.string.speak_phrase_cd),
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}
