package com.myexam.app.ui.screens

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AdminPanelSettings
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.DeleteForever
import androidx.compose.material.icons.outlined.LockOpen
import androidx.compose.material.icons.outlined.OpenInNew
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.R
import com.myexam.app.data.remote.StudentProfile
import com.myexam.app.ui.theme.BotanicalForestGreen
import com.myexam.app.ui.theme.BotanicalForestGreenTint
import com.myexam.app.ui.theme.CardShape
import com.myexam.app.ui.theme.CharcoalInk
import com.myexam.app.ui.theme.HairlineBorder
import com.myexam.app.ui.theme.MonoTabularBase
import com.myexam.app.ui.theme.MutedStone
import com.myexam.app.ui.theme.PureSurface
import com.myexam.app.ui.theme.SemanticDanger
import com.myexam.app.ui.theme.SemanticSuccess
import com.myexam.app.ui.theme.SemanticWarning
import com.myexam.app.ui.theme.WarmOffWhite

private data class PermissionRowItem(
    val title: String,
    val permissionKey: String,
    val statusText: String,
    val isGranted: Boolean
)

@Composable
fun SettingsScreen(
    student: StudentProfile,
    schoolName: String,
    isPinned: Boolean,
    onRequestPinning: () -> Unit,
    onReleasePinning: () -> Unit,
    onLogout: () -> Unit,
    onResetSchoolConfig: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var showLogoutDialog by remember { mutableStateOf(false) }
    var showResetDialog by remember { mutableStateOf(false) }

    val permissionsList = remember(isPinned) {
        val internetGranted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.INTERNET
        ) == PackageManager.PERMISSION_GRANTED
        val networkStateGranted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_NETWORK_STATE
        ) == PackageManager.PERMISSION_GRANTED
        val audioSettingsGranted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.MODIFY_AUDIO_SETTINGS
        ) == PackageManager.PERMISSION_GRANTED

        val cm = context.getSystemService(ConnectivityManager::class.java)
        val hasActiveNetwork = cm?.activeNetwork?.let { net ->
            cm.getNetworkCapabilities(net)
                ?.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
        } == true

        val screenCaptureGranted = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.DETECT_SCREEN_CAPTURE
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }

        listOf(
            PermissionRowItem(
                title = "Akses Internet",
                permissionKey = "INTERNET",
                statusText = if (internetGranted) {
                    if (hasActiveNetwork) "Diizinkan · Daring" else "Diizinkan · Luring"
                } else {
                    "Ditolak"
                },
                isGranted = internetGranted
            ),
            PermissionRowItem(
                title = "Status Koneksi Jaringan",
                permissionKey = "ACCESS_NETWORK_STATE",
                statusText = if (networkStateGranted) "Diizinkan" else "Ditolak",
                isGranted = networkStateGranted
            ),
            PermissionRowItem(
                title = "Kontrol Volume & Alarm Keamanan",
                permissionKey = "MODIFY_AUDIO_SETTINGS",
                statusText = if (audioSettingsGranted) "Diizinkan" else "Ditolak",
                isGranted = audioSettingsGranted
            ),
            PermissionRowItem(
                title = "Proteksi Tangkap & Rekam Layar",
                permissionKey = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
                    "DETECT_SCREEN_CAPTURE · FLAG_SECURE"
                } else {
                    "FLAG_SECURE"
                },
                statusText = if (screenCaptureGranted) "Aktif saat ujian" else "Terbatas",
                isGranted = screenCaptureGranted
            ),
            PermissionRowItem(
                title = "System App Pinning (Kiosk)",
                permissionKey = "LOCK_TASK_MODE",
                statusText = if (isPinned) "Aktif" else "Belum Aktif",
                isGranted = isPinned
            ),
            PermissionRowItem(
                title = "Anti-Floating & Blokir Split-Screen",
                permissionKey = "RESIZEABLE_FALSE · OBSCURED_TOUCH",
                statusText = "Siap Mengawasi",
                isGranted = true
            )
        )
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(WarmOffWhite)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 560.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Column {
                    Text(
                        text = stringResource(R.string.settings_title),
                        style = MaterialTheme.typography.headlineSmall
                    )
                    Text(
                        text = "Kelola profil peserta, izin sistem ujian, dan kontrol keamanan akun.",
                        style = MaterialTheme.typography.bodySmall
                    )
                }

                // 1. PROFILE SECTION
                NaturalPanel(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Person,
                            contentDescription = "Profil peserta",
                            tint = BotanicalForestGreen,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = stringResource(R.string.settings_section_profile),
                            style = MaterialTheme.typography.titleMedium
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    HorizontalDivider(color = HairlineBorder, thickness = 1.dp)
                    Spacer(modifier = Modifier.height(14.dp))

                    val initials = remember(student.fullName, student.username) {
                        val source = student.fullName.ifBlank { student.username }.trim()
                        source.split(" ")
                            .filter { it.isNotBlank() }
                            .take(2)
                            .joinToString("") { it.first().uppercase() }
                            .ifBlank { "MS" }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .background(BotanicalForestGreenTint, CardShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = initials,
                                style = MaterialTheme.typography.titleMedium.copy(
                                    color = BotanicalForestGreen,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = student.fullName.ifBlank { student.username },
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                text = "${student.className.ifBlank { "-" }} · $schoolName",
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    ProfileDetailRow(label = "Username", value = student.username.ifBlank { "-" }, mono = true)
                    ProfileDetailRow(label = "NISN", value = student.nisn.ifBlank { "-" }, mono = true)
                    ProfileDetailRow(label = "Kelas", value = student.className.ifBlank { "-" }, mono = false)
                    ProfileDetailRow(label = "Sekolah", value = schoolName.ifBlank { "-" }, mono = false)
                }

                // 2. ALL PERMISSION SECTION
                NaturalPanel(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.AdminPanelSettings,
                                contentDescription = "Izin aplikasi",
                                tint = BotanicalForestGreen,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = stringResource(R.string.settings_section_permissions),
                                style = MaterialTheme.typography.titleMedium
                            )
                        }

                        if (!isPinned) {
                            TextButton(
                                onClick = onRequestPinning,
                                modifier = Modifier.testTag("settings_enable_pinning_button")
                            ) {
                                Text(
                                    text = "Pin Sekarang",
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        color = BotanicalForestGreen
                                    )
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    HorizontalDivider(color = HairlineBorder, thickness = 1.dp)
                    Spacer(modifier = Modifier.height(8.dp))

                    permissionsList.forEachIndexed { index, item ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = item.title,
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        fontWeight = FontWeight.Medium
                                    )
                                )
                                Text(
                                    text = item.permissionKey,
                                    style = MonoTabularBase.copy(
                                        fontSize = 11.sp,
                                        color = MutedStone
                                    )
                                )
                            }

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Icon(
                                    imageVector = if (item.isGranted) {
                                        Icons.Outlined.CheckCircle
                                    } else {
                                        Icons.Outlined.WarningAmber
                                    },
                                    contentDescription = item.statusText,
                                    tint = if (item.isGranted) SemanticSuccess else SemanticWarning,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = item.statusText,
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        color = if (item.isGranted) SemanticSuccess else SemanticWarning,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                )
                            }
                        }
                        if (index < permissionsList.lastIndex) {
                            HorizontalDivider(color = HairlineBorder, thickness = 1.dp)
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    NaturalSecondaryButton(
                        text = stringResource(R.string.settings_open_os_permissions),
                        onClick = {
                            val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                                data = Uri.fromParts("package", context.packageName, null)
                            }
                            runCatching { context.startActivity(intent) }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("open_system_permissions_button")
                    )
                }

                // 3. DANGER SECTION
                NaturalPanel(
                    modifier = Modifier.fillMaxWidth(),
                    borderColor = SemanticDanger
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.WarningAmber,
                            contentDescription = "Zona berbahaya",
                            tint = SemanticDanger,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = stringResource(R.string.settings_section_danger),
                            style = MaterialTheme.typography.titleMedium.copy(color = SemanticDanger)
                        )
                    }

                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Tindakan berikut melepaskan pengamanan kiosk, mengakhiri sesi akun, atau menghapus konfigurasi server sekolah.",
                        style = MaterialTheme.typography.bodySmall
                    )

                    Spacer(modifier = Modifier.height(14.dp))
                    HorizontalDivider(color = HairlineBorder, thickness = 1.dp)
                    Spacer(modifier = Modifier.height(14.dp))

                    if (isPinned) {
                        NaturalSecondaryButton(
                            text = stringResource(R.string.settings_release_pinning),
                            onClick = onReleasePinning,
                            contentColor = SemanticWarning,
                            borderColor = SemanticWarning,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("settings_release_pinning_button")
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                    }

                    NaturalSecondaryButton(
                        text = "Keluar dari Akun Siswa",
                        onClick = { showLogoutDialog = true },
                        contentColor = SemanticDanger,
                        borderColor = SemanticDanger,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("settings_logout_button")
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    NaturalPrimaryButton(
                        text = stringResource(R.string.settings_reset_school),
                        onClick = { showResetDialog = true },
                        containerColor = SemanticDanger,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("settings_reset_school_button")
                    )
                }
            }
        }
    }

    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutDialog = false },
            containerColor = PureSurface,
            icon = {
                Icon(
                    imageVector = Icons.Outlined.LockOpen,
                    contentDescription = "Keluar akun",
                    tint = SemanticDanger
                )
            },
            title = {
                Text(
                    text = stringResource(R.string.home_logout_confirm_title),
                    style = MaterialTheme.typography.titleLarge
                )
            },
            text = {
                Text(
                    text = stringResource(R.string.home_logout_confirm_message),
                    style = MaterialTheme.typography.bodyMedium.copy(color = MutedStone)
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showLogoutDialog = false
                        onLogout()
                    },
                    modifier = Modifier.testTag("confirm_settings_logout_button")
                ) {
                    Text(
                        text = stringResource(R.string.home_logout),
                        style = MaterialTheme.typography.labelLarge.copy(color = SemanticDanger)
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { showLogoutDialog = false }) {
                    Text(
                        text = "Batal",
                        style = MaterialTheme.typography.labelLarge.copy(color = CharcoalInk)
                    )
                }
            }
        )
    }

    if (showResetDialog) {
        AlertDialog(
            onDismissRequest = { showResetDialog = false },
            containerColor = PureSurface,
            icon = {
                Icon(
                    imageVector = Icons.Outlined.DeleteForever,
                    contentDescription = "Reset server sekolah",
                    tint = SemanticDanger
                )
            },
            title = {
                Text(
                    text = stringResource(R.string.settings_reset_school_confirm_title),
                    style = MaterialTheme.typography.titleLarge.copy(color = SemanticDanger)
                )
            },
            text = {
                Text(
                    text = stringResource(R.string.settings_reset_school_confirm_message),
                    style = MaterialTheme.typography.bodyMedium.copy(color = MutedStone)
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showResetDialog = false
                        onResetSchoolConfig()
                    },
                    modifier = Modifier.testTag("confirm_reset_school_button")
                ) {
                    Text(
                        text = "Reset Semua",
                        style = MaterialTheme.typography.labelLarge.copy(color = SemanticDanger)
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetDialog = false }) {
                    Text(
                        text = "Batal",
                        style = MaterialTheme.typography.labelLarge.copy(color = CharcoalInk)
                    )
                }
            }
        )
    }
}

@Composable
private fun ProfileDetailRow(
    label: String,
    value: String,
    mono: Boolean
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall
        )
        Spacer(modifier = Modifier.size(12.dp))
        Text(
            text = value,
            style = if (mono) {
                MonoTabularBase.copy(
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    color = CharcoalInk
                )
            } else {
                MaterialTheme.typography.bodyMedium.copy(
                    fontWeight = FontWeight.Medium,
                    color = CharcoalInk
                )
            },
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
