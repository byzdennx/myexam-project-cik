package com.myexam.app.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.myexam.app.data.remote.ExamQuestion
import com.myexam.app.data.remote.ExamRoomInfo
import com.myexam.app.data.remote.QuestionOption
import com.myexam.app.ui.theme.BotanicalForestGreen
import com.myexam.app.ui.theme.BotanicalForestGreenTint
import com.myexam.app.ui.theme.CharcoalInk
import com.myexam.app.ui.theme.HairlineBorder
import com.myexam.app.ui.theme.InputShape
import com.myexam.app.ui.theme.MonoTabularBase
import com.myexam.app.ui.theme.MutedStone
import com.myexam.app.ui.theme.PureSurface
import com.myexam.app.ui.theme.PureWhite
import com.myexam.app.ui.theme.SemanticDanger
import com.myexam.app.ui.theme.SemanticWarning
import com.myexam.app.ui.theme.WarmOffWhite

@Composable
fun ExamRoomScreen(
    examRoom: ExamRoomInfo,
    questions: List<ExamQuestion>,
    currentQuestionIndex: Int,
    answers: Map<String, List<String>>,
    remainingSeconds: Int,
    violationCount: Int,
    isSubmitting: Boolean,
    errorMessage: String?,
    onSelectQuestion: (Int) -> Unit,
    onSelectSingleOption: (Int, String) -> Unit,
    onToggleMultiOption: (Int, String) -> Unit,
    onSubmitExam: () -> Unit,
    onConfirmExitExam: () -> Unit,
    onDialogVisibilityChanged: () -> Unit
) {
    var showSubmitDialog by remember { mutableStateOf(false) }
    var showExitDialog by remember { mutableStateOf(false) }

    BackHandler(enabled = !isSubmitting) {
        onDialogVisibilityChanged()
        showExitDialog = true
    }

    val currentQuestion = questions.getOrNull(currentQuestionIndex)
    val answeredCount = remember(answers, questions) {
        questions.count { q -> !answers[q.id.toString()].isNullOrEmpty() }
    }
    val inputsLocked = isSubmitting || remainingSeconds <= 0

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(WarmOffWhite)
    ) {
        // Header Ringkas
        Surface(
            color = PureSurface,
            shadowElevation = 0.dp,
            tonalElevation = 0.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .windowInsetsPadding(WindowInsets.statusBars)
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = examRoom.title,
                            style = MaterialTheme.typography.titleMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "${examRoom.subjectName} · $answeredCount/${questions.size} Terjawab",
                            style = MaterialTheme.typography.bodySmall,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    val timerColor = when {
                        remainingSeconds <= 60 -> SemanticDanger
                        remainingSeconds <= 300 -> SemanticWarning
                        else -> CharcoalInk
                    }
                    Text(
                        text = formatCountdownMmSs(remainingSeconds),
                        style = MonoTabularBase.copy(
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = timerColor
                        ),
                        modifier = Modifier.testTag("exam_timer_text")
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Pelanggaran $violationCount/${examRoom.maxViolations}",
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = if (violationCount > 0) SemanticDanger else MutedStone
                        )
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        NaturalSecondaryButton(
                            text = stringResource(R.string.exam_exit_button),
                            onClick = {
                                onDialogVisibilityChanged()
                                showExitDialog = true
                            },
                            enabled = !inputsLocked,
                            contentColor = SemanticDanger,
                            borderColor = HairlineBorder,
                            modifier = Modifier.testTag("exam_exit_button")
                        )

                        NaturalPrimaryButton(
                            text = stringResource(R.string.exam_submit_button),
                            onClick = {
                                onDialogVisibilityChanged()
                                showSubmitDialog = true
                            },
                            isLoading = isSubmitting,
                            enabled = !inputsLocked,
                            modifier = Modifier.testTag("exam_submit_button")
                        )
                    }
                }
            }
        }
        HorizontalDivider(color = HairlineBorder, thickness = 1.dp)

        if (!errorMessage.isNullOrBlank()) {
            Box(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                InlineErrorBanner(message = errorMessage)
            }
        }

        // Isi Soal & Navigasi Adaptif (Tablet vs Ponsel)
        BoxWithConstraints(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.navigationBars)
        ) {
            val isWide = maxWidth >= 720.dp

            if (isWide) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .weight(0.65f)
                            .fillMaxHeight()
                            .verticalScroll(rememberScrollState())
                    ) {
                        if (currentQuestion != null) {
                            QuestionContentCard(
                                question = currentQuestion,
                                questionIndex = currentQuestionIndex,
                                totalQuestions = questions.size,
                                selectedOptionIds = answers[currentQuestion.id.toString()].orEmpty(),
                                inputsLocked = inputsLocked,
                                onSelectSingleOption = { optId ->
                                    onSelectSingleOption(currentQuestion.id, optId)
                                },
                                onToggleMultiOption = { optId ->
                                    onToggleMultiOption(currentQuestion.id, optId)
                                },
                                onPrevious = {
                                    if (currentQuestionIndex > 0) {
                                        onSelectQuestion(currentQuestionIndex - 1)
                                    }
                                },
                                onNext = {
                                    if (currentQuestionIndex < questions.lastIndex) {
                                        onSelectQuestion(currentQuestionIndex + 1)
                                    }
                                },
                                onRequestSubmit = {
                                    onDialogVisibilityChanged()
                                    showSubmitDialog = true
                                }
                            )
                        }
                    }

                    Column(
                        modifier = Modifier
                            .weight(0.35f)
                            .fillMaxHeight()
                            .verticalScroll(rememberScrollState())
                    ) {
                        QuestionNavigationGridCard(
                            questions = questions,
                            currentIndex = currentQuestionIndex,
                            answers = answers,
                            answeredCount = answeredCount,
                            columns = 4,
                            onSelectQuestion = onSelectQuestion
                        )
                    }
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    if (currentQuestion != null) {
                        QuestionContentCard(
                            question = currentQuestion,
                            questionIndex = currentQuestionIndex,
                            totalQuestions = questions.size,
                            selectedOptionIds = answers[currentQuestion.id.toString()].orEmpty(),
                            inputsLocked = inputsLocked,
                            onSelectSingleOption = { optId ->
                                onSelectSingleOption(currentQuestion.id, optId)
                            },
                            onToggleMultiOption = { optId ->
                                onToggleMultiOption(currentQuestion.id, optId)
                            },
                            onPrevious = {
                                if (currentQuestionIndex > 0) {
                                    onSelectQuestion(currentQuestionIndex - 1)
                                }
                            },
                            onNext = {
                                if (currentQuestionIndex < questions.lastIndex) {
                                    onSelectQuestion(currentQuestionIndex + 1)
                                }
                            },
                            onRequestSubmit = {
                                onDialogVisibilityChanged()
                                showSubmitDialog = true
                            }
                        )
                    }

                    QuestionNavigationGridCard(
                        questions = questions,
                        currentIndex = currentQuestionIndex,
                        answers = answers,
                        answeredCount = answeredCount,
                        columns = 5,
                        onSelectQuestion = onSelectQuestion
                    )
                }
            }
        }
    }

    if (showSubmitDialog) {
        val unansweredCount = (questions.size - answeredCount).coerceAtLeast(0)
        AlertDialog(
            onDismissRequest = { showSubmitDialog = false },
            containerColor = PureSurface,
            title = {
                Text(
                    text = stringResource(R.string.exam_submit_confirm_title),
                    style = MaterialTheme.typography.titleLarge
                )
            },
            text = {
                Text(
                    text = if (unansweredCount > 0) {
                        "Anda telah menjawab $answeredCount dari ${questions.size} soal. Masih ada $unansweredCount soal belum dijawab. Jawaban tidak dapat diubah setelah dikumpulkan."
                    } else {
                        "Seluruh ${questions.size} soal telah terjawab. Jawaban tidak dapat diubah setelah dikumpulkan."
                    },
                    style = MaterialTheme.typography.bodyMedium.copy(color = MutedStone)
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showSubmitDialog = false
                        onSubmitExam()
                    },
                    modifier = Modifier.testTag("confirm_exam_submit_button")
                ) {
                    Text(
                        text = stringResource(R.string.exam_finish_button),
                        style = MaterialTheme.typography.labelLarge.copy(color = BotanicalForestGreen)
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { showSubmitDialog = false }) {
                    Text(
                        text = "Periksa Lagi",
                        style = MaterialTheme.typography.labelLarge.copy(color = CharcoalInk)
                    )
                }
            }
        )
    }

    if (showExitDialog) {
        AlertDialog(
            onDismissRequest = { showExitDialog = false },
            containerColor = PureSurface,
            title = {
                Text(
                    text = stringResource(R.string.exam_exit_confirm_title),
                    style = MaterialTheme.typography.titleLarge.copy(color = SemanticDanger)
                )
            },
            text = {
                Text(
                    text = stringResource(R.string.exam_exit_confirm_message),
                    style = MaterialTheme.typography.bodyMedium.copy(color = MutedStone)
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showExitDialog = false
                        onConfirmExitExam()
                    },
                    modifier = Modifier.testTag("confirm_exam_exit_button")
                ) {
                    Text(
                        text = "Keluar Ruang Ujian",
                        style = MaterialTheme.typography.labelLarge.copy(color = SemanticDanger)
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { showExitDialog = false }) {
                    Text(
                        text = "Lanjutkan Ujian",
                        style = MaterialTheme.typography.labelLarge.copy(color = CharcoalInk)
                    )
                }
            }
        )
    }
}

@Composable
private fun QuestionContentCard(
    question: ExamQuestion,
    questionIndex: Int,
    totalQuestions: Int,
    selectedOptionIds: List<String>,
    inputsLocked: Boolean,
    onSelectSingleOption: (String) -> Unit,
    onToggleMultiOption: (String) -> Unit,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    onRequestSubmit: () -> Unit
) {
    val questionTypeLabel = when (question.questionType) {
        "multiple_choice" -> "Pilihan Ganda"
        "complex_multiple_choice" -> "Pilihan Ganda Kompleks"
        "true_false" -> "Benar / Salah"
        else -> "Objektif"
    }

    val effectiveOptions = remember(question) {
        if (question.questionType == "true_false" && question.options.isEmpty()) {
            listOf(
                QuestionOption(id = "true", text = "Benar"),
                QuestionOption(id = "false", text = "Salah")
            )
        } else {
            question.options
        }
    }

    NaturalPanel(modifier = Modifier.fillMaxWidth()) {
        // Metadata bersih dengan pemisah · (tanpa pill/chip berwarna mencolok)
        Text(
            text = "Soal ${questionIndex + 1} dari $totalQuestions · $questionTypeLabel · ${question.points} Poin",
            style = MaterialTheme.typography.bodySmall.copy(
                color = MutedStone,
                fontWeight = FontWeight.Medium
            )
        )

        Spacer(modifier = Modifier.height(12.dp))
        HorizontalDivider(color = HairlineBorder, thickness = 1.dp)
        Spacer(modifier = Modifier.height(14.dp))

        Text(
            text = question.prompt,
            style = MaterialTheme.typography.bodyLarge.copy(
                lineHeight = 26.sp,
                color = CharcoalInk
            )
        )

        Spacer(modifier = Modifier.height(18.dp))

        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            when (question.questionType) {
                "complex_multiple_choice" -> {
                    effectiveOptions.forEach { option ->
                        val isChecked = option.id in selectedOptionIds
                        OptionRowSurface(
                            isSelected = isChecked,
                            enabled = !inputsLocked,
                            onClick = { onToggleMultiOption(option.id) },
                            testTag = "option_${question.id}_${option.id}"
                        ) {
                            Checkbox(
                                checked = isChecked,
                                onCheckedChange = null,
                                enabled = !inputsLocked,
                                colors = CheckboxDefaults.colors(
                                    checkedColor = BotanicalForestGreen,
                                    uncheckedColor = MutedStone,
                                    checkmarkColor = PureWhite
                                )
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "${option.id}. ${option.text}",
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    color = CharcoalInk,
                                    fontWeight = if (isChecked) FontWeight.Medium else FontWeight.Normal
                                ),
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }

                "true_false" -> {
                    effectiveOptions.take(2).forEachIndexed { idx, option ->
                        val isSelected = option.id in selectedOptionIds
                        val displayLabel = option.text.ifBlank {
                            if (idx == 0) stringResource(R.string.exam_true_label)
                            else stringResource(R.string.exam_false_label)
                        }
                        OptionRowSurface(
                            isSelected = isSelected,
                            enabled = !inputsLocked,
                            onClick = { onSelectSingleOption(option.id) },
                            testTag = "option_${question.id}_${option.id}"
                        ) {
                            RadioButton(
                                selected = isSelected,
                                onClick = null,
                                enabled = !inputsLocked,
                                colors = RadioButtonDefaults.colors(
                                    selectedColor = BotanicalForestGreen,
                                    unselectedColor = MutedStone
                                )
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = displayLabel,
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    color = CharcoalInk,
                                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal
                                ),
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }

                else -> {
                    // multiple_choice (radio tunggal)
                    effectiveOptions.forEach { option ->
                        val isSelected = option.id in selectedOptionIds
                        OptionRowSurface(
                            isSelected = isSelected,
                            enabled = !inputsLocked,
                            onClick = { onSelectSingleOption(option.id) },
                            testTag = "option_${question.id}_${option.id}"
                        ) {
                            RadioButton(
                                selected = isSelected,
                                onClick = null,
                                enabled = !inputsLocked,
                                colors = RadioButtonDefaults.colors(
                                    selectedColor = BotanicalForestGreen,
                                    unselectedColor = MutedStone
                                )
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "${option.id}. ${option.text}",
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    color = CharcoalInk,
                                    fontWeight = if (isSelected) FontWeight.Medium else FontWeight.Normal
                                ),
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            NaturalSecondaryButton(
                text = stringResource(R.string.exam_prev_button),
                onClick = onPrevious,
                enabled = !inputsLocked && questionIndex > 0,
                modifier = Modifier
                    .weight(1f)
                    .testTag("prev_question_button")
            )

            if (questionIndex < totalQuestions - 1) {
                NaturalPrimaryButton(
                    text = stringResource(R.string.exam_next_button),
                    onClick = onNext,
                    enabled = !inputsLocked,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("next_question_button")
                )
            } else {
                NaturalPrimaryButton(
                    text = stringResource(R.string.exam_finish_button),
                    onClick = onRequestSubmit,
                    enabled = !inputsLocked,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("finish_exam_button")
                )
            }
        }
    }
}

@Composable
private fun OptionRowSurface(
    isSelected: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
    testTag: String,
    content: @Composable () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = if (isSelected) BotanicalForestGreenTint else PureSurface,
        border = BorderStroke(
            width = if (isSelected) 1.5.dp else 1.dp,
            color = if (isSelected) BotanicalForestGreen else HairlineBorder
        ),
        shadowElevation = 0.dp,
        tonalElevation = 0.dp,
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 52.dp)
            .testTag(testTag)
            .clickable(enabled = enabled, onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            content()
        }
    }
}

@Composable
private fun QuestionNavigationGridCard(
    questions: List<ExamQuestion>,
    currentIndex: Int,
    answers: Map<String, List<String>>,
    answeredCount: Int,
    columns: Int,
    onSelectQuestion: (Int) -> Unit
) {
    NaturalPanel(
        modifier = Modifier.fillMaxWidth(),
        contentPadding = PaddingValues(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = stringResource(R.string.exam_nav_title),
                style = MaterialTheme.typography.titleMedium
            )
            Text(
                text = "$answeredCount / ${questions.size} Terjawab",
                style = MonoTabularBase.copy(
                    fontSize = 12.sp,
                    color = MutedStone
                )
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        val rows = questions.indices.chunked(columns)
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            rows.forEach { rowIndices ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    rowIndices.forEach { idx ->
                        val q = questions[idx]
                        val isAnswered = !answers[q.id.toString()].isNullOrEmpty()
                        val isCurrent = idx == currentIndex

                        val bgColor = if (isAnswered) BotanicalForestGreen else PureSurface
                        val txtColor = if (isAnswered) PureWhite else CharcoalInk
                        val border = when {
                            isCurrent && isAnswered -> BorderStroke(2.dp, CharcoalInk)
                            isCurrent -> BorderStroke(2.dp, BotanicalForestGreen)
                            isAnswered -> BorderStroke(1.dp, BotanicalForestGreen)
                            else -> BorderStroke(1.dp, HairlineBorder)
                        }

                        Surface(
                            shape = InputShape,
                            color = bgColor,
                            border = border,
                            shadowElevation = 0.dp,
                            tonalElevation = 0.dp,
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("nav_question_${idx + 1}")
                                .clickable { onSelectQuestion(idx) }
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = (idx + 1).toString(),
                                    style = MonoTabularBase.copy(
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = txtColor
                                    )
                                )
                            }
                        }
                    }
                    // Filler untuk menjaga lebar kolom rata
                    repeat(columns - rowIndices.size) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    }
}
