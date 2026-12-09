package com.myexam.app.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.CloudDone
import androidx.compose.material.icons.outlined.CloudOff
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.MeetingRoom
import androidx.compose.material.icons.outlined.OpenInNew
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Quiz
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.ZoomIn
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.SubcomposeAsyncImage
import com.example.R
import com.myexam.app.data.remote.ExamRoomListItem
import com.myexam.app.data.remote.JadwalPayload
import com.myexam.app.data.remote.SimulationRoom
import com.myexam.app.data.remote.StudentProfile
import com.myexam.app.ui.theme.BotanicalForestGreen
import com.myexam.app.ui.theme.BotanicalForestGreenTint
import com.myexam.app.ui.theme.CardShape
import com.myexam.app.ui.theme.CharcoalInk
import com.myexam.app.ui.theme.HairlineBorder
import com.myexam.app.ui.theme.IbmPlexMonoFontFamily
import com.myexam.app.ui.theme.InputShape
import com.myexam.app.ui.theme.MonoTabularBase
import com.myexam.app.ui.theme.MutedStone
import com.myexam.app.ui.theme.PureSurface
import com.myexam.app.ui.theme.PureWhite
import com.myexam.app.ui.theme.SemanticDanger
import com.myexam.app.ui.theme.SemanticSuccess
import com.myexam.app.ui.theme.SemanticWarning
import com.myexam.app.ui.theme.WarmOffWhite

enum class ServerHealthStatus {
    CHECKING,
    CONNECTED,
    DISCONNECTED
}

@Composable
fun HomeJoinRoomScreen(
    schoolName: String,
    student: StudentProfile,
    healthStatus: ServerHealthStatus,
    isPinned: Boolean,
    examRooms: List<ExamRoomListItem>,
    simulations: List<SimulationRoom>,
    isLoadingRooms: Boolean,
    roomToken: String,
    isJoining: Boolean,
    errorMessage: String?,
    jadwalPayload: JadwalPayload = JadwalPayload.Empty,
    isLoadingJadwal: Boolean = false,
    jadwalError: String? = null,
    onRoomTokenChange: (String) -> Unit,
    onRefreshHealth: () -> Unit,
    onRefreshRooms: () -> Unit,
    onRefreshJadwal: () -> Unit = {},
    onRequestPinning: () -> Unit,
    onJoinRoom: () -> Unit,
    onJoinSimulation: (simulationId: Int, resetSimulation: Boolean) -> Unit,
    onClearJoinError: () -> Unit,
    onConfirmLogout: () -> Unit,
    applySafeDrawingInsets: Boolean = true
) {
    val context = LocalContext.current
    var showLogoutDialog by remember { mutableStateOf(false) }
    var showJadwalPreviewDialog by remember { mutableStateOf(false) }
    var showTokenDialog by remember { mutableStateOf(false) }
    var selectedRegularRoomTitle by remember { mutableStateOf<String?>(null) }
    var selectedRegularRoomSubtitle by remember { mutableStateOf<String?>(null) }
    var selectedSimulation by remember { mutableStateOf<SimulationRoom?>(null) }
    var resetSimulationOnJoin by remember { mutableStateOf(false) }

    val keyboardController = LocalSoftwareKeyboardController.current

    BackHandler(enabled = !isJoining) {
        showLogoutDialog = true
    }

    val openTokenPrompt: (title: String?, subtitle: String?) -> Unit = { title, subtitle ->
        onClearJoinError()
        onRoomTokenChange("")
        selectedRegularRoomTitle = title
        selectedRegularRoomSubtitle = subtitle
        showTokenDialog = true
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(WarmOffWhite)
            .then(
                if (applySafeDrawingInsets) {
                    Modifier.windowInsetsPadding(WindowInsets.safeDrawing)
                } else {
                    Modifier
                }
            )
            .imePadding()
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
                    .widthIn(max = 580.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.home_title),
                            style = MaterialTheme.typography.headlineSmall
                        )
                        Text(
                            text = schoolName,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }

                    TextButton(
                        onClick = { showLogoutDialog = true },
                        enabled = !isJoining,
                        modifier = Modifier.testTag("logout_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.Logout,
                            contentDescription = "Keluar akun",
                            tint = SemanticDanger,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.size(6.dp))
                        Text(
                            text = stringResource(R.string.home_logout),
                            style = MaterialTheme.typography.labelLarge.copy(color = SemanticDanger)
                        )
                    }
                }

                // 1. Profil Peserta & Status Koneksi
                NaturalPanel(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Person,
                            contentDescription = "Profil siswa",
                            tint = BotanicalForestGreen,
                            modifier = Modifier.size(22.dp)
                        )
                        Column {
                            Text(
                                text = student.fullName.ifBlank { student.username },
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                text = buildAnnotatedString {
                                    append("NISN ")
                                    withStyle(
                                        SpanStyle(
                                            fontFamily = IbmPlexMonoFontFamily,
                                            fontFeatureSettings = "tnum"
                                        )
                                    ) {
                                        append(student.nisn.ifBlank { "-" })
                                    }
                                    append(" · ")
                                    append(student.className.ifBlank { "-" })
                                },
                                style = MaterialTheme.typography.bodyMedium.copy(color = MutedStone)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    HorizontalDivider(color = HairlineBorder, thickness = 1.dp)
                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            val (statusColor, statusIcon, statusText) = when (healthStatus) {
                                ServerHealthStatus.CONNECTED -> Triple(
                                    SemanticSuccess,
                                    Icons.Outlined.CloudDone,
                                    stringResource(R.string.home_status_connected)
                                )
                                ServerHealthStatus.DISCONNECTED -> Triple(
                                    SemanticDanger,
                                    Icons.Outlined.CloudOff,
                                    stringResource(R.string.home_status_disconnected)
                                )
                                ServerHealthStatus.CHECKING -> Triple(
                                    MutedStone,
                                    Icons.Outlined.CloudDone,
                                    stringResource(R.string.home_status_checking)
                                )
                            }
                            Icon(
                                imageVector = statusIcon,
                                contentDescription = statusText,
                                tint = statusColor,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "$statusText · $schoolName",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    color = statusColor,
                                    fontWeight = FontWeight.Medium
                                )
                            )
                        }

                        IconButton(
                            onClick = onRefreshHealth,
                            modifier = Modifier.testTag("refresh_health_button")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Refresh,
                                contentDescription = "Periksa ulang koneksi server",
                                tint = MutedStone
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Lock,
                                contentDescription = "Status App Pinning",
                                tint = if (isPinned) SemanticSuccess else SemanticWarning,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = if (isPinned) {
                                    stringResource(R.string.home_pinning_active)
                                } else {
                                    stringResource(R.string.home_pinning_inactive)
                                },
                                style = MaterialTheme.typography.bodySmall.copy(
                                    color = if (isPinned) SemanticSuccess else SemanticWarning,
                                    fontWeight = FontWeight.Medium
                                )
                            )
                        }

                        if (!isPinned) {
                            TextButton(
                                onClick = onRequestPinning,
                                modifier = Modifier.testTag("enable_pinning_button")
                            ) {
                                Text(
                                    text = stringResource(R.string.home_pinning_activate_action),
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        color = BotanicalForestGreen
                                    )
                                )
                            }
                        }
                    }
                }

                // 2. Daftar Semua Ruang Ujian (Rooms + Simulasi)
                NaturalPanel(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.MeetingRoom,
                                contentDescription = "Daftar ruang ujian",
                                tint = BotanicalForestGreen,
                                modifier = Modifier.size(20.dp)
                            )
                            Column {
                                Text(
                                    text = "Daftar Ruang Ujian",
                                    style = MaterialTheme.typography.titleLarge
                                )
                                Text(
                                    text = "Pilih ruang ujian untuk memasukkan token atau mulai simulasi.",
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                        }

                        IconButton(
                            onClick = onRefreshRooms,
                            enabled = !isLoadingRooms,
                            modifier = Modifier.testTag("refresh_rooms_button")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Refresh,
                                contentDescription = "Muat ulang daftar ruang ujian",
                                tint = MutedStone
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    HorizontalDivider(color = HairlineBorder, thickness = 1.dp)
                    Spacer(modifier = Modifier.height(12.dp))

                    if (isLoadingRooms && examRooms.isEmpty() && simulations.isEmpty()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 18.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                strokeWidth = 2.dp,
                                color = BotanicalForestGreen
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = "Memuat daftar ruang ujian…",
                                style = MaterialTheme.typography.bodyMedium.copy(color = MutedStone)
                            )
                        }
                    } else {
                        val activeRegularRooms = remember(examRooms, jadwalPayload) {
                            if (examRooms.isNotEmpty()) {
                                examRooms
                            } else if (jadwalPayload is JadwalPayload.Table) {
                                jadwalPayload.rows.mapIndexed { idx, row ->
                                    ExamRoomListItem(
                                        id = idx + 1,
                                        title = row.subjectTitle,
                                        subjectName = row.classLabel.orEmpty(),
                                        subjectCode = "",
                                        durationMinutes = 0,
                                        status = "active",
                                        maxViolations = 3,
                                        showResult = false,
                                        scheduleSubtitle = row.scheduleLine
                                    )
                                }
                            } else {
                                emptyList()
                            }
                        }

                        if (activeRegularRooms.isNotEmpty()) {
                            Text(
                                text = "Ruang Ujian Aktif · ${activeRegularRooms.size} Ruang",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    color = MutedStone,
                                    fontWeight = FontWeight.SemiBold
                                )
                            )
                            Spacer(modifier = Modifier.height(8.dp))

                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                activeRegularRooms.forEach { room ->
                                    val metaParts = buildList {
                                        if (room.subjectName.isNotBlank()) add(room.subjectName)
                                        if (room.durationMinutes > 0) add("${room.durationMinutes} Menit")
                                        if (!room.scheduleSubtitle.isNullOrBlank()) add(room.scheduleSubtitle)
                                        add(if (room.status.equals("active", true)) "Aktif" else room.status)
                                        add("Perlu Token")
                                    }.joinToString(" · ")

                                    RoomSelectionRow(
                                        title = room.title,
                                        metadata = metaParts,
                                        isSimulation = false,
                                        onClick = {
                                            openTokenPrompt(room.title, metaParts)
                                        },
                                        testTag = "room_item_${room.id}"
                                    )
                                }
                            }
                        } else {
                            Text(
                                text = "Belum ada ruang ujian reguler yang ditampilkan secara terbuka. Gunakan tombol di bawah untuk masuk menggunakan Token Ruang.",
                                style = MaterialTheme.typography.bodySmall
                            )
                        }

                        if (simulations.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(16.dp))
                            HorizontalDivider(color = HairlineBorder, thickness = 1.dp)
                            Spacer(modifier = Modifier.height(14.dp))

                            Text(
                                text = "Ruang Simulasi Latihan · ${simulations.size} Ruang",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    color = MutedStone,
                                    fontWeight = FontWeight.SemiBold
                                )
                            )
                            Spacer(modifier = Modifier.height(8.dp))

                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                simulations.forEach { sim ->
                                    val typeLabel = when (sim.simulationQuestionType) {
                                        "multiple_choice" -> "Pilihan Ganda"
                                        "complex_multiple_choice" -> "PG Kompleks"
                                        "true_false" -> "Benar / Salah"
                                        else -> "Simulasi"
                                    }
                                    val tokenHint = if (sim.requiresToken) "Perlu Token" else "Tanpa Token"
                                    val meta = "$typeLabel · ${sim.questionCount} Soal · ${sim.durationMinutes} Menit · $tokenHint"

                                    RoomSelectionRow(
                                        title = sim.title,
                                        metadata = meta,
                                        isSimulation = true,
                                        onClick = {
                                            if (sim.requiresToken) {
                                                openTokenPrompt(sim.title, meta)
                                            } else {
                                                onClearJoinError()
                                                resetSimulationOnJoin = false
                                                selectedSimulation = sim
                                            }
                                        },
                                        testTag = "simulation_item_${sim.id}"
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        NaturalPrimaryButton(
                            text = "Masuk dengan Token Ruang",
                            onClick = {
                                openTokenPrompt(null, null)
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("open_manual_token_button")
                        )
                    }
                }

                // 3. Jadwal Ujian (GET /api/jadwal — Mode Gambar atau Mode Excel)
                NaturalPanel(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.CalendarMonth,
                                contentDescription = "Jadwal ujian",
                                tint = BotanicalForestGreen,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = "Jadwal Ujian",
                                style = MaterialTheme.typography.titleLarge
                            )
                        }

                        IconButton(
                            onClick = onRefreshJadwal,
                            enabled = !isLoadingJadwal,
                            modifier = Modifier.testTag("refresh_jadwal_button")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Refresh,
                                contentDescription = "Muat ulang jadwal ujian",
                                tint = MutedStone
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    HorizontalDivider(color = HairlineBorder, thickness = 1.dp)
                    Spacer(modifier = Modifier.height(14.dp))

                    when {
                        isLoadingJadwal -> {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 20.dp),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(22.dp),
                                    strokeWidth = 2.dp,
                                    color = BotanicalForestGreen
                                )
                                Spacer(modifier = Modifier.size(10.dp))
                                Text(
                                    text = "Memuat jadwal ujian…",
                                    style = MaterialTheme.typography.bodyMedium.copy(color = MutedStone)
                                )
                            }
                        }

                        !jadwalError.isNullOrBlank() -> {
                            InlineErrorBanner(message = jadwalError)
                            Spacer(modifier = Modifier.height(12.dp))
                            NaturalSecondaryButton(
                                text = "Muat Ulang Jadwal",
                                onClick = onRefreshJadwal,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }

                        jadwalPayload is JadwalPayload.Image -> {
                            SubcomposeAsyncImage(
                                model = jadwalPayload.imageUrl,
                                contentDescription = "Gambar jadwal ujian",
                                contentScale = ContentScale.FillWidth,
                                loading = {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(180.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(24.dp),
                                            strokeWidth = 2.dp,
                                            color = BotanicalForestGreen
                                        )
                                    }
                                },
                                error = {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(16.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        InlineErrorBanner(message = "Gagal memuat gambar jadwal ujian.")
                                    }
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(InputShape)
                                    .border(1.dp, HairlineBorder, InputShape)
                                    .clickable { showJadwalPreviewDialog = true }
                                    .testTag("jadwal_ujian_image")
                            )

                            Spacer(modifier = Modifier.height(8.dp))

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.ZoomIn,
                                    contentDescription = "Perbesar jadwal",
                                    tint = MutedStone,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = "Ketuk gambar jadwal untuk memperbesar.",
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                        }

                        jadwalPayload is JadwalPayload.Text -> {
                            Surface(
                                shape = InputShape,
                                color = WarmOffWhite,
                                border = BorderStroke(1.dp, HairlineBorder),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = jadwalPayload.text,
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        color = CharcoalInk,
                                        lineHeight = 22.sp
                                    ),
                                    modifier = Modifier.padding(14.dp)
                                )
                            }
                            if (jadwalPayload.isUrl) {
                                Spacer(modifier = Modifier.height(10.dp))
                                NaturalSecondaryButton(
                                    text = "Buka Dokumen Jadwal",
                                    onClick = {
                                        val intent = Intent(
                                            Intent.ACTION_VIEW,
                                            Uri.parse(jadwalPayload.text)
                                        )
                                        runCatching { context.startActivity(intent) }
                                    },
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }

                        jadwalPayload is JadwalPayload.Table -> {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                jadwalPayload.rows.forEachIndexed { idx, row ->
                                    Surface(
                                        shape = CardShape,
                                        color = WarmOffWhite,
                                        border = BorderStroke(1.dp, HairlineBorder),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable {
                                                openTokenPrompt(
                                                    row.subjectTitle,
                                                    listOfNotNull(row.scheduleLine.takeIf { it.isNotBlank() }, row.classLabel)
                                                        .joinToString(" · ")
                                                )
                                            }
                                    ) {
                                        Column(modifier = Modifier.padding(12.dp)) {
                                            Text(
                                                text = row.subjectTitle,
                                                style = MaterialTheme.typography.titleSmall.copy(
                                                    fontWeight = FontWeight.SemiBold
                                                )
                                            )
                                            if (row.scheduleLine.isNotBlank() || !row.classLabel.isNullOrBlank()) {
                                                Spacer(modifier = Modifier.height(4.dp))
                                                Text(
                                                    text = listOfNotNull(
                                                        row.scheduleLine.takeIf { it.isNotBlank() },
                                                        row.classLabel
                                                    ).joinToString(" · "),
                                                    style = MaterialTheme.typography.bodySmall
                                                )
                                            }
                                        }
                                    }
                                    if (idx < jadwalPayload.rows.lastIndex) {
                                        Spacer(modifier = Modifier.height(2.dp))
                                    }
                                }
                            }
                        }

                        else -> {
                            Text(
                                text = "Jadwal ujian belum tersedia dari server sekolah.",
                                style = MaterialTheme.typography.bodyMedium.copy(color = MutedStone)
                            )
                        }
                    }
                }
            }
        }
    }

    // Dialog Input Token saat klik salah satu Room Reguler atau Masuk Token Manual
    if (showTokenDialog) {
        AlertDialog(
            onDismissRequest = {
                if (!isJoining) {
                    showTokenDialog = false
                }
            },
            containerColor = PureSurface,
            title = {
                Column {
                    Text(
                        text = selectedRegularRoomTitle ?: stringResource(R.string.home_join_title),
                        style = MaterialTheme.typography.titleLarge
                    )
                    if (!selectedRegularRoomSubtitle.isNullOrBlank()) {
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = selectedRegularRoomSubtitle!!,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            },
            text = {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "Masukkan 6 karakter Token Ruang Ujian yang diberikan oleh pengawas.",
                        style = MaterialTheme.typography.bodyMedium.copy(color = MutedStone)
                    )
                    Spacer(modifier = Modifier.height(14.dp))

                    OutlinedTextField(
                        value = roomToken,
                        onValueChange = { raw ->
                            val filtered = raw
                                .uppercase()
                                .filter { it.isLetterOrDigit() }
                                .take(6)
                            onRoomTokenChange(filtered)
                        },
                        label = { Text(stringResource(R.string.home_room_token_label)) },
                        placeholder = {
                            Text(
                                text = stringResource(R.string.home_room_token_hint),
                                style = MaterialTheme.typography.bodyMedium.copy(color = MutedStone)
                            )
                        },
                        singleLine = true,
                        enabled = !isJoining,
                        shape = InputShape,
                        colors = naturalTextFieldColors(),
                        textStyle = MonoTabularBase.copy(
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 3.sp,
                            color = CharcoalInk
                        ),
                        keyboardOptions = KeyboardOptions(
                            capitalization = KeyboardCapitalization.Characters,
                            imeAction = ImeAction.Done
                        ),
                        keyboardActions = KeyboardActions(
                            onDone = {
                                keyboardController?.hide()
                                if (roomToken.length == 6 && !isJoining) {
                                    onJoinRoom()
                                }
                            }
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("room_token_input")
                    )

                    if (!errorMessage.isNullOrBlank()) {
                        Spacer(modifier = Modifier.height(12.dp))
                        InlineErrorBanner(message = errorMessage)
                    }
                }
            },
            confirmButton = {
                NaturalPrimaryButton(
                    text = stringResource(R.string.home_join_button),
                    onClick = {
                        keyboardController?.hide()
                        onJoinRoom()
                    },
                    isLoading = isJoining,
                    enabled = roomToken.length == 6,
                    modifier = Modifier.testTag("join_room_button")
                )
            },
            dismissButton = {
                TextButton(
                    onClick = { showTokenDialog = false },
                    enabled = !isJoining
                ) {
                    Text(
                        text = "Batal",
                        style = MaterialTheme.typography.labelLarge.copy(color = CharcoalInk)
                    )
                }
            }
        )
    }

    // Dialog Konfirmasi Ruang Simulasi (tanpa token)
    val activeSim = selectedSimulation
    if (activeSim != null) {
        AlertDialog(
            onDismissRequest = {
                if (!isJoining) selectedSimulation = null
            },
            containerColor = PureSurface,
            title = {
                Text(
                    text = activeSim.title,
                    style = MaterialTheme.typography.titleLarge
                )
            },
            text = {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "${activeSim.questionCount} Soal · ${activeSim.durationMinutes} Menit · Tanpa Token",
                        style = MaterialTheme.typography.bodySmall
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "Ruang simulasi ini menggabungkan soal latihan tanpa memerlukan token ruangan.",
                        style = MaterialTheme.typography.bodyMedium.copy(color = MutedStone)
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Ulangi dari awal",
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontWeight = FontWeight.Medium
                                )
                            )
                            Text(
                                text = "Reset jawaban simulasi sebelumnya",
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                        Switch(
                            checked = resetSimulationOnJoin,
                            onCheckedChange = { resetSimulationOnJoin = it },
                            enabled = !isJoining,
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = PureWhite,
                                checkedTrackColor = BotanicalForestGreen
                            )
                        )
                    }

                    if (!errorMessage.isNullOrBlank()) {
                        Spacer(modifier = Modifier.height(12.dp))
                        InlineErrorBanner(message = errorMessage)
                    }
                }
            },
            confirmButton = {
                NaturalPrimaryButton(
                    text = "Mulai Simulasi",
                    onClick = {
                        onJoinSimulation(activeSim.id, resetSimulationOnJoin)
                    },
                    isLoading = isJoining,
                    modifier = Modifier.testTag("start_simulation_button")
                )
            },
            dismissButton = {
                TextButton(
                    onClick = { selectedSimulation = null },
                    enabled = !isJoining
                ) {
                    Text(
                        text = "Batal",
                        style = MaterialTheme.typography.labelLarge.copy(color = CharcoalInk)
                    )
                }
            }
        )
    }

    if (showJadwalPreviewDialog && jadwalPayload is JadwalPayload.Image) {
        Dialog(
            onDismissRequest = { showJadwalPreviewDialog = false },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                shape = InputShape,
                color = PureSurface,
                border = BorderStroke(1.dp, HairlineBorder)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Jadwal Ujian",
                            style = MaterialTheme.typography.titleMedium
                        )
                        IconButton(onClick = { showJadwalPreviewDialog = false }) {
                            Icon(
                                imageVector = Icons.Outlined.Close,
                                contentDescription = "Tutup pratinjau jadwal",
                                tint = CharcoalInk
                            )
                        }
                    }
                    HorizontalDivider(color = HairlineBorder, thickness = 1.dp)
                    Spacer(modifier = Modifier.height(12.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 540.dp)
                            .verticalScroll(rememberScrollState())
                    ) {
                        SubcomposeAsyncImage(
                            model = jadwalPayload.imageUrl,
                            contentDescription = "Pratinjau penuh jadwal ujian",
                            contentScale = ContentScale.FillWidth,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(InputShape)
                        )
                    }
                }
            }
        }
    }

    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutDialog = false },
            containerColor = PureSurface,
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
                        onConfirmLogout()
                    },
                    modifier = Modifier.testTag("confirm_logout_button")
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
}

@Composable
private fun RoomSelectionRow(
    title: String,
    metadata: String,
    isSimulation: Boolean,
    onClick: () -> Unit,
    testTag: String
) {
    Surface(
        shape = CardShape,
        color = PureSurface,
        border = BorderStroke(1.dp, HairlineBorder),
        shadowElevation = 0.dp,
        tonalElevation = 0.dp,
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 60.dp)
            .testTag(testTag)
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(
                        color = if (isSimulation) BotanicalForestGreenTint else WarmOffWhite,
                        shape = InputShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (isSimulation) Icons.Outlined.Quiz else Icons.Outlined.Lock,
                    contentDescription = if (isSimulation) "Ruang simulasi" else "Ruang ujian",
                    tint = if (isSimulation) BotanicalForestGreen else MutedStone,
                    modifier = Modifier.size(20.dp)
                )
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.SemiBold,
                        color = CharcoalInk
                    ),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = metadata,
                    style = MaterialTheme.typography.bodySmall.copy(color = MutedStone),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Icon(
                imageVector = Icons.AutoMirrored.Outlined.KeyboardArrowRight,
                contentDescription = "Buka ruang ujian",
                tint = MutedStone,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}
