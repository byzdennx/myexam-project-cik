package com.myexam.app.ui.screens

import android.content.Intent
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AlternateEmail
import androidx.compose.material.icons.outlined.CameraAlt
import androidx.compose.material.icons.outlined.MusicNote
import androidx.compose.material.icons.outlined.OpenInNew
import androidx.compose.material.icons.outlined.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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
import com.myexam.app.ui.theme.SubtleStoneSurface
import com.myexam.app.ui.theme.WarmOffWhite

@Composable
fun DeveloperScreen(
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    val bannerBitmap: ImageBitmap? = remember {
        runCatching {
            context.assets.open("banner.jpg").use { stream ->
                BitmapFactory.decodeStream(stream)?.asImageBitmap()
            }
        }.getOrNull()
    }

    val avatarBitmap: ImageBitmap? = remember {
        runCatching {
            context.assets.open("avatar.jpg").use { stream ->
                BitmapFactory.decodeStream(stream)?.asImageBitmap()
            }
        }.getOrNull()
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
                    .widthIn(max = 520.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Column {
                    Text(
                        text = stringResource(R.string.developer_title),
                        style = MaterialTheme.typography.headlineSmall
                    )
                    Text(
                        text = "Profil pengembang resmi aplikasi MyExam Student.",
                        style = MaterialTheme.typography.bodySmall
                    )
                }

                // TikTok-Style Profile Card dengan Banner + Overlapping Avatar dari folder assets
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = CardShape,
                    color = PureSurface,
                    border = BorderStroke(1.dp, HairlineBorder),
                    shadowElevation = 0.dp,
                    tonalElevation = 0.dp
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        // Header Banner + Overlapping Avatar
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(200.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(152.dp)
                                    .align(Alignment.TopCenter)
                                    .background(SubtleStoneSurface)
                            ) {
                                if (bannerBitmap != null) {
                                    Image(
                                        bitmap = bannerBitmap,
                                        contentDescription = "Banner profil EpannXD",
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                }
                            }

                            Box(
                                modifier = Modifier
                                    .size(96.dp)
                                    .align(Alignment.BottomCenter)
                                    .clip(CircleShape)
                                    .background(PureSurface)
                                    .border(3.dp, PureSurface, CircleShape)
                                    .padding(3.dp)
                                    .clip(CircleShape)
                                    .border(1.dp, HairlineBorder, CircleShape)
                            ) {
                                if (avatarBitmap != null) {
                                    Image(
                                        bitmap = avatarBitmap,
                                        contentDescription = "Avatar EpannXD",
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        // Konten identitas TikTok-style di bawah avatar
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 20.dp, end = 20.dp, bottom = 20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = stringResource(R.string.developer_alias),
                                    style = MaterialTheme.typography.headlineSmall.copy(
                                        fontWeight = FontWeight.Bold
                                    )
                                )
                                Icon(
                                    imageVector = Icons.Outlined.Verified,
                                    contentDescription = "Pengembang terverifikasi",
                                    tint = BotanicalForestGreen,
                                    modifier = Modifier.size(20.dp)
                                )
                            }

                            Spacer(modifier = Modifier.height(2.dp))

                            Text(
                                text = stringResource(R.string.developer_real_name),
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    color = CharcoalInk,
                                    fontWeight = FontWeight.Medium
                                ),
                                textAlign = TextAlign.Center
                            )

                            Spacer(modifier = Modifier.height(4.dp))

                            Text(
                                text = "@its.epand_ · Android Engineer · MyExam Student",
                                style = MaterialTheme.typography.bodySmall.copy(color = MutedStone),
                                textAlign = TextAlign.Center
                            )

                            Spacer(modifier = Modifier.height(16.dp))
                            HorizontalDivider(color = HairlineBorder, thickness = 1.dp)
                            Spacer(modifier = Modifier.height(14.dp))

                            // Baris statistik ala profil TikTok
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceEvenly
                            ) {
                                DevStatItem(value = "v1.0", label = "Rilis App")
                                VerticalDivider(
                                    modifier = Modifier.height(28.dp),
                                    thickness = 1.dp,
                                    color = HairlineBorder
                                )
                                DevStatItem(value = "Kotlin", label = "Compose M3")
                                VerticalDivider(
                                    modifier = Modifier.height(28.dp),
                                    thickness = 1.dp,
                                    color = HairlineBorder
                                )
                                DevStatItem(value = "Kiosk", label = "Anti-Cheat")
                            }

                            Spacer(modifier = Modifier.height(18.dp))

                            // Tombol TikTok & Instagram ala profil sosial
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Button(
                                    onClick = {
                                        val intent = Intent(
                                            Intent.ACTION_VIEW,
                                            Uri.parse("https://www.tiktok.com/@its.epand_")
                                        )
                                        runCatching { context.startActivity(intent) }
                                    },
                                    shape = ButtonShape,
                                    elevation = ButtonDefaults.buttonElevation(
                                        defaultElevation = 0.dp,
                                        pressedElevation = 0.dp
                                    ),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = BotanicalForestGreen,
                                        contentColor = PureWhite
                                    ),
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 48.dp)
                                        .testTag("developer_tiktok_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.MusicNote,
                                        contentDescription = "TikTok",
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "TikTok",
                                        style = MaterialTheme.typography.labelLarge
                                    )
                                }

                                OutlinedButton(
                                    onClick = {
                                        val intent = Intent(
                                            Intent.ACTION_VIEW,
                                            Uri.parse("https://www.instagram.com/its.epand_")
                                        )
                                        runCatching { context.startActivity(intent) }
                                    },
                                    shape = ButtonShape,
                                    border = BorderStroke(1.dp, HairlineBorder),
                                    colors = ButtonDefaults.outlinedButtonColors(
                                        contentColor = CharcoalInk
                                    ),
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 48.dp)
                                        .testTag("developer_instagram_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.CameraAlt,
                                        contentDescription = "Instagram",
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "Instagram",
                                        style = MaterialTheme.typography.labelLarge
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(14.dp))

                            // Detail akun sosial eksplisit
                            SocialHandleLine(
                                platform = "TikTok",
                                handle = "@its.epand_"
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            SocialHandleLine(
                                platform = "Instagram",
                                handle = "@its.epand_"
                            )
                        }
                    }
                }

                // Ringkasan Proyek
                NaturalPanel(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "Tentang MyExam Student",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Proyek ini dibuat sebagai pengembangan dari aplikasi ujian milik sekolah, yaitu UO SKANSEV, dengan tujuan menghadirkan sistem ujian online yang lebih baik.\nMyExam Students memungkinkan siswa untuk mengikuti ujian secara online melalui fitur login, jadwal ujian, pengerjaan soal, timer otomatis, serta rekap nilai otomatis di dashboard.\nDengan demikian, MyExam Students diharapkan dapat menjadikan pelaksanaan ujian lebih efektif, efisien, dan terorganisir.",
                        style = MaterialTheme.typography.bodyMedium.copy(color = MutedStone)
                    )
                }
            }
        }
    }
}

@Composable
private fun DevStatItem(
    value: String,
    label: String
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            style = MonoTabularBase.copy(
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = CharcoalInk
            )
        )
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall.copy(color = MutedStone)
        )
    }
}

@Composable
private fun SocialHandleLine(
    platform: String,
    handle: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = Icons.Outlined.AlternateEmail,
                contentDescription = platform,
                tint = MutedStone,
                modifier = Modifier.size(15.dp)
            )
            Text(
                text = platform,
                style = MaterialTheme.typography.bodySmall
            )
        }
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = handle,
                style = MonoTabularBase.copy(
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    color = BotanicalForestGreen
                )
            )
            Icon(
                imageVector = Icons.Outlined.OpenInNew,
                contentDescription = "Buka $platform",
                tint = MutedStone,
                modifier = Modifier.size(14.dp)
            )
        }
    }
}
