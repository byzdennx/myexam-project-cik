package com.myexam.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.myexam.app.ui.theme.BotanicalForestGreen
import com.myexam.app.ui.theme.ButtonShape
import com.myexam.app.ui.theme.CardShape
import com.myexam.app.ui.theme.CharcoalInk
import com.myexam.app.ui.theme.HairlineBorder
import com.myexam.app.ui.theme.MonoTabularBase
import com.myexam.app.ui.theme.MutedStone
import com.myexam.app.ui.theme.PureSurface
import com.myexam.app.ui.theme.PureWhite
import com.myexam.app.ui.theme.SemanticDanger
import com.myexam.app.ui.theme.SemanticDangerTint
import com.myexam.app.ui.theme.WarmOffWhite

@Composable
fun NaturalPanel(
    modifier: Modifier = Modifier,
    borderColor: androidx.compose.ui.graphics.Color = HairlineBorder,
    contentPadding: PaddingValues = PaddingValues(20.dp),
    content: @Composable ColumnScope.() -> Unit
) {
    Surface(
        modifier = modifier,
        shape = CardShape,
        color = PureSurface,
        border = BorderStroke(1.dp, borderColor),
        shadowElevation = 0.dp,
        tonalElevation = 0.dp
    ) {
        Column(
            modifier = Modifier.padding(contentPadding),
            content = content
        )
    }
}

@Composable
fun NaturalPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    isLoading: Boolean = false,
    containerColor: androidx.compose.ui.graphics.Color = BotanicalForestGreen
) {
    Button(
        onClick = onClick,
        enabled = enabled && !isLoading,
        modifier = modifier.heightIn(min = 48.dp),
        shape = ButtonShape,
        elevation = ButtonDefaults.buttonElevation(
            defaultElevation = 0.dp,
            pressedElevation = 0.dp,
            disabledElevation = 0.dp
        ),
        colors = ButtonDefaults.buttonColors(
            containerColor = containerColor,
            contentColor = PureWhite,
            disabledContainerColor = HairlineBorder,
            disabledContentColor = MutedStone
        )
    ) {
        if (isLoading) {
            CircularProgressIndicator(
                modifier = Modifier.size(18.dp),
                strokeWidth = 2.dp,
                color = PureWhite
            )
            Spacer(modifier = Modifier.width(10.dp))
        }
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge
        )
    }
}

@Composable
fun NaturalSecondaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    contentColor: androidx.compose.ui.graphics.Color = CharcoalInk,
    borderColor: androidx.compose.ui.graphics.Color = HairlineBorder
) {
    OutlinedButton(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.heightIn(min = 48.dp),
        shape = ButtonShape,
        border = BorderStroke(1.dp, borderColor),
        colors = ButtonDefaults.outlinedButtonColors(
            contentColor = contentColor,
            disabledContentColor = MutedStone
        )
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge
        )
    }
}

@Composable
fun naturalTextFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = BotanicalForestGreen,
    unfocusedBorderColor = HairlineBorder,
    errorBorderColor = SemanticDanger,
    focusedLabelColor = BotanicalForestGreen,
    unfocusedLabelColor = MutedStone,
    cursorColor = BotanicalForestGreen,
    focusedTextColor = CharcoalInk,
    unfocusedTextColor = CharcoalInk,
    focusedContainerColor = PureSurface,
    unfocusedContainerColor = PureSurface
)

@Composable
fun InlineErrorBanner(
    message: String,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(SemanticDangerTint, CardShape)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Icon(
            imageVector = Icons.Outlined.ErrorOutline,
            contentDescription = "Peringatan kesalahan",
            tint = SemanticDanger,
            modifier = Modifier.size(18.dp)
        )
        Text(
            text = message,
            style = MaterialTheme.typography.bodySmall.copy(
                color = SemanticDanger,
                fontWeight = FontWeight.Medium
            )
        )
    }
}

@Composable
fun SecurityBlockingOverlay(
    title: String,
    message: String,
    violationCount: Int?,
    maxViolations: Int?,
    isAlarmActive: Boolean,
    showAcknowledgeButton: Boolean,
    onAcknowledge: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(WarmOffWhite)
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        NaturalPanel(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 480.dp),
            borderColor = SemanticDanger
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.WarningAmber,
                    contentDescription = "Pelanggaran keamanan",
                    tint = SemanticDanger,
                    modifier = Modifier.size(24.dp)
                )
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge.copy(color = SemanticDanger)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))
            HorizontalDivider(color = HairlineBorder, thickness = 1.dp)
            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = message,
                style = MaterialTheme.typography.bodyLarge
            )

            if (violationCount != null && maxViolations != null) {
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "Pelanggaran tercatat: $violationCount / $maxViolations",
                    style = MonoTabularBase.copy(
                        fontSize = MaterialTheme.typography.bodyMedium.fontSize,
                        fontWeight = FontWeight.SemiBold,
                        color = SemanticDanger
                    )
                )
            }

            if (isAlarmActive) {
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Shield,
                        contentDescription = "Alarm aktif",
                        tint = SemanticDanger,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "Alarm keamanan aktif pada volume maksimum.",
                        style = MaterialTheme.typography.bodySmall.copy(color = SemanticDanger)
                    )
                }
            }

            if (showAcknowledgeButton) {
                Spacer(modifier = Modifier.height(20.dp))
                NaturalPrimaryButton(
                    text = stringResource(R.string.security_acknowledge_button),
                    onClick = onAcknowledge,
                    containerColor = SemanticDanger,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("security_acknowledge_button")
                )
            }
        }
    }
}

fun formatCountdownMmSs(totalSeconds: Int): String {
    val safe = totalSeconds.coerceAtLeast(0)
    val minutes = safe / 60
    val seconds = safe % 60
    return "%02d:%02d".format(minutes, seconds)
}
