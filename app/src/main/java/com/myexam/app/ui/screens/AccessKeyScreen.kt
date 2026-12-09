package com.myexam.app.ui.screens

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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.myexam.app.ui.theme.BotanicalForestGreen
import com.myexam.app.ui.theme.HairlineBorder
import com.myexam.app.ui.theme.InputShape
import com.myexam.app.ui.theme.MonoTabularBase
import com.myexam.app.ui.theme.MutedStone
import com.myexam.app.ui.theme.WarmOffWhite

@Composable
fun AccessKeyScreen(
    accessKey: String,
    isLoading: Boolean,
    errorMessage: String?,
    onAccessKeyChange: (String) -> Unit,
    onSubmit: () -> Unit,
    onOpenDeveloper: () -> Unit = {}
) {
    val keyboardController = LocalSoftwareKeyboardController.current

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(WarmOffWhite)
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .imePadding()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 480.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.VerifiedUser,
                        contentDescription = "Ikon verifikasi sekolah",
                        tint = BotanicalForestGreen,
                        modifier = Modifier.size(28.dp)
                    )
                    Column {
                        Text(
                            text = stringResource(R.string.app_name),
                            style = MaterialTheme.typography.headlineMedium
                        )
                        Text(
                            text = stringResource(R.string.access_key_subtitle),
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                NaturalPanel(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = stringResource(R.string.access_key_title),
                        style = MaterialTheme.typography.titleLarge
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = stringResource(R.string.access_key_description),
                        style = MaterialTheme.typography.bodyMedium.copy(color = MutedStone)
                    )

                    Spacer(modifier = Modifier.height(16.dp))
                    HorizontalDivider(color = HairlineBorder, thickness = 1.dp)
                    Spacer(modifier = Modifier.height(16.dp))

                    OutlinedTextField(
                        value = accessKey,
                        onValueChange = { onAccessKeyChange(it.uppercase()) },
                        label = { Text(stringResource(R.string.access_key_label)) },
                        placeholder = {
                            Text(
                                text = stringResource(R.string.access_key_placeholder),
                                style = MonoTabularBase.copy(color = MutedStone, fontSize = 15.sp)
                            )
                        },
                        singleLine = true,
                        enabled = !isLoading,
                        shape = InputShape,
                        colors = naturalTextFieldColors(),
                        textStyle = MonoTabularBase.copy(
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Medium,
                            letterSpacing = 1.sp
                        ),
                        keyboardOptions = KeyboardOptions(
                            capitalization = KeyboardCapitalization.Characters,
                            imeAction = ImeAction.Done
                        ),
                        keyboardActions = KeyboardActions(
                            onDone = {
                                keyboardController?.hide()
                                onSubmit()
                            }
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("access_key_input")
                    )

                    if (!errorMessage.isNullOrBlank()) {
                        Spacer(modifier = Modifier.height(12.dp))
                        InlineErrorBanner(message = errorMessage)
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    NaturalPrimaryButton(
                        text = stringResource(R.string.access_key_submit),
                        onClick = {
                            keyboardController?.hide()
                            onSubmit()
                        },
                        isLoading = isLoading,
                        enabled = accessKey.isNotBlank(),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("verify_access_key_button")
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                androidx.compose.material3.TextButton(
                    onClick = onOpenDeveloper,
                    enabled = !isLoading,
                    modifier = Modifier
                        .align(Alignment.CenterHorizontally)
                        .testTag("gate_developer_button")
                ) {
                    Text(
                        text = "Tentang Pengembang · EpannXD",
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = MutedStone
                        )
                    )
                }
            }
        }
    }
}
