package com.myexam.app.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.myexam.app.data.remote.SubmitExamResponse
import com.myexam.app.ui.theme.BotanicalForestGreen
import com.myexam.app.ui.theme.HairlineBorder
import com.myexam.app.ui.theme.MonoTabularBase
import com.myexam.app.ui.theme.MutedStone
import com.myexam.app.ui.theme.SemanticSuccess
import com.myexam.app.ui.theme.SemanticWarning
import com.myexam.app.ui.theme.WarmOffWhite

@Composable
fun ExamResultScreen(
    examTitle: String,
    subjectName: String,
    submitResult: SubmitExamResponse,
    isForceSubmitted: Boolean,
    onBackToHome: () -> Unit
) {
    BackHandler {
        onBackToHome()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(WarmOffWhite)
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            NaturalPanel(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 500.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.CheckCircle,
                        contentDescription = "Ujian selesai",
                        tint = SemanticSuccess,
                        modifier = Modifier.size(28.dp)
                    )
                    Column {
                        Text(
                            text = stringResource(R.string.result_title),
                            style = MaterialTheme.typography.headlineSmall
                        )
                        Text(
                            text = "$examTitle · $subjectName",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }

                if (isForceSubmitted) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = stringResource(R.string.result_force_submitted_badge),
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = SemanticWarning,
                            fontWeight = FontWeight.Medium
                        )
                    )
                } else if (submitResult.autoSubmitted) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = stringResource(R.string.result_auto_submitted_badge),
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = SemanticWarning,
                            fontWeight = FontWeight.Medium
                        )
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))
                HorizontalDivider(color = HairlineBorder, thickness = 1.dp)
                Spacer(modifier = Modifier.height(16.dp))

                if (submitResult.showResult && !submitResult.scoreHidden) {
                    Text(
                        text = "Nilai Akhir",
                        style = MaterialTheme.typography.bodySmall
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    val scoreValue = submitResult.score?.toString() ?: "-"
                    val maxScoreSuffix = submitResult.maxScore?.let { " / $it" }.orEmpty()
                    Text(
                        text = "$scoreValue$maxScoreSuffix",
                        style = MonoTabularBase.copy(
                            fontSize = 34.sp,
                            fontWeight = FontWeight.Bold,
                            color = BotanicalForestGreen
                        ),
                        modifier = Modifier.testTag("result_score_text")
                    )

                    if (submitResult.correctCount != null && submitResult.totalQuestions != null) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Jawaban benar: ${submitResult.correctCount} / ${submitResult.totalQuestions} soal",
                            style = MonoTabularBase.copy(
                                fontSize = 14.sp,
                                color = MutedStone
                            )
                        )
                    }

                    if (!submitResult.message.isNullOrBlank()) {
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = submitResult.message,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                } else {
                    // Nilai disembunyikan: jangan tampilkan angka nilai sama sekali
                    Text(
                        text = submitResult.message?.takeIf { it.isNotBlank() }
                            ?: "Ujian selesai dan jawaban berhasil disimpan. Nilai disembunyikan oleh sekolah.",
                        style = MaterialTheme.typography.bodyLarge,
                        modifier = Modifier.testTag("result_hidden_message")
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))

                NaturalPrimaryButton(
                    text = stringResource(R.string.result_back_home),
                    onClick = onBackToHome,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("result_back_home_button")
                )
            }
        }
    }
}
