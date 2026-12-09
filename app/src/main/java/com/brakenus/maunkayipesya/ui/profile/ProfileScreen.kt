package com.brakenus.maunkayipesya.ui.profile

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.FactCheck
import androidx.compose.material.icons.automirrored.rounded.HelpOutline
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.automirrored.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.NotificationsNone
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.brakenus.maunkayipesya.data.UserProfile
import com.brakenus.maunkayipesya.ui.theme.LatoFontFamily
import com.brakenus.maunkayipesya.ui.theme.MaunBackground
import com.brakenus.maunkayipesya.ui.theme.MaunError
import com.brakenus.maunkayipesya.ui.theme.MaunOnSecondaryContainer
import com.brakenus.maunkayipesya.ui.theme.MaunOutline
import com.brakenus.maunkayipesya.ui.theme.MaunOutlineVariant
import com.brakenus.maunkayipesya.ui.theme.MaunPrimary
import com.brakenus.maunkayipesya.ui.theme.MaunPrimaryContainer
import com.brakenus.maunkayipesya.ui.theme.MaunSecondaryContainer
import com.brakenus.maunkayipesya.ui.theme.MaunSurface
import com.brakenus.maunkayipesya.ui.theme.MaunSurfaceContainerHigh
import com.brakenus.maunkayipesya.ui.theme.MaunSurfaceLow
import com.brakenus.maunkayipesya.ui.theme.MaunTextDark
import com.brakenus.maunkayipesya.ui.theme.MaunTextMuted
import com.brakenus.maunkayipesya.ui.theme.SoraFontFamily
import com.brakenus.maunkayipesya.ui.theme.SplineMonoFontFamily
import java.util.Locale

private val GroupCardShape = RoundedCornerShape(12.dp)
private val IconBoxShape = RoundedCornerShape(10.dp)
private val PillShape = RoundedCornerShape(999.dp)

@Composable
fun ProfileScreen(
    user: UserProfile,
    myItemsCount: Int,
    pendingClaimsCount: Int,
    onOpenMyListings: () -> Unit,
    onOpenClaims: () -> Unit,
    onToggleNotifications: (Boolean) -> Unit,
    onLogout: () -> Unit,
    modifier: Modifier = Modifier,
    activeItemsCount: Int = myItemsCount,
    deliveredItemsCount: Int = 0
) {
    var dialogTitle by rememberSaveable { mutableStateOf<String?>(null) }
    var dialogMessage by rememberSaveable { mutableStateOf<String?>(null) }
    var showLogoutConfirm by rememberSaveable { mutableStateOf(false) }

    if (dialogTitle != null && dialogMessage != null) {
        AlertDialog(
            onDismissRequest = {
                dialogTitle = null
                dialogMessage = null
            },
            containerColor = MaunSurface,
            shape = RoundedCornerShape(16.dp),
            title = {
                Text(
                    text = dialogTitle!!,
                    fontFamily = SoraFontFamily,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaunTextDark
                )
            },
            text = {
                Text(
                    text = dialogMessage!!,
                    fontFamily = LatoFontFamily,
                    fontSize = 14.sp,
                    lineHeight = 20.sp,
                    color = MaunTextMuted
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        dialogTitle = null
                        dialogMessage = null
                    }
                ) {
                    Text(
                        text = "Tamam",
                        fontFamily = LatoFontFamily,
                        color = MaunPrimaryContainer,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        )
    }

    if (showLogoutConfirm) {
        AlertDialog(
            onDismissRequest = { showLogoutConfirm = false },
            containerColor = MaunSurface,
            shape = RoundedCornerShape(16.dp),
            title = {
                Text(
                    text = "Çıkış Yap",
                    fontFamily = SoraFontFamily,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaunTextDark
                )
            },
            text = {
                Text(
                    text = "Hesabınızdan çıkış yapmak istediğinize emin misiniz?",
                    fontFamily = LatoFontFamily,
                    fontSize = 14.sp,
                    lineHeight = 20.sp,
                    color = MaunTextMuted
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showLogoutConfirm = false
                        onLogout()
                    }
                ) {
                    Text(
                        text = "Çıkış Yap",
                        fontFamily = LatoFontFamily,
                        color = MaunError,
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { showLogoutConfirm = false }) {
                    Text(
                        text = "Vazgeç",
                        fontFamily = LatoFontFamily,
                        color = MaunTextMuted,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        )
    }

    val initials = computeUserInitials(user.fullName)

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaunBackground)
            .verticalScroll(rememberScrollState())
    ) {
        // Compact Profile Header
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(bottomStart = 22.dp, bottomEnd = 22.dp),
            color = MaunPrimaryContainer
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp)
                    .padding(top = 14.dp, bottom = 20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Profil",
                        fontFamily = SoraFontFamily,
                        fontSize = 24.sp,
                        lineHeight = 30.sp,
                        letterSpacing = (-0.3).sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Surface(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .clickable {
                                dialogTitle = "Hesap Bilgileri"
                                dialogMessage = "Ad Soyad: ${user.fullName}\nRol: ${user.role}\nE-posta: ${user.email}"
                            },
                        shape = CircleShape,
                        color = MaunPrimary
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.Settings,
                                contentDescription = "Ayarlar",
                                tint = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }

                // Horizontal Avatar + User Info Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Surface(
                        modifier = Modifier.size(64.dp),
                        shape = CircleShape,
                        color = MaunPrimary,
                        border = BorderStroke(2.dp, Color.White)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            if (initials.isNotEmpty()) {
                                Text(
                                    text = initials,
                                    fontFamily = SoraFontFamily,
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Rounded.Person,
                                    contentDescription = "Kullanıcı Avatarı",
                                    tint = Color.White,
                                    modifier = Modifier.size(34.dp)
                                )
                            }
                        }
                    }

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = user.fullName,
                            fontFamily = SoraFontFamily,
                            fontSize = 18.sp,
                            lineHeight = 24.sp,
                            letterSpacing = (-0.2).sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = user.role,
                            fontFamily = LatoFontFamily,
                            fontSize = 12.sp,
                            lineHeight = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White.copy(alpha = 0.90f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = user.email,
                            fontFamily = SplineMonoFontFamily,
                            fontSize = 11.sp,
                            lineHeight = 14.sp,
                            fontWeight = FontWeight.Medium,
                            color = Color.White.copy(alpha = 0.80f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                // Compact 3-Stat Mini Strip
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = GroupCardShape,
                    color = MaunPrimary
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(IntrinsicSize.Min)
                            .padding(vertical = 10.dp, horizontal = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        ProfileStatCell(
                            count = activeItemsCount,
                            label = "Aktif İlan",
                            modifier = Modifier.weight(1f)
                        )
                        Box(
                            modifier = Modifier
                                .width(1.dp)
                                .fillMaxHeight(0.75f)
                                .background(MaunPrimaryContainer)
                        )
                        ProfileStatCell(
                            count = pendingClaimsCount,
                            label = "Talep",
                            modifier = Modifier.weight(1f)
                        )
                        Box(
                            modifier = Modifier
                                .width(1.dp)
                                .fillMaxHeight(0.75f)
                                .background(MaunPrimaryContainer)
                        )
                        ProfileStatCell(
                            count = deliveredItemsCount,
                            label = "Kavuşan",
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Grouped Menu 1: Activity & Notifications
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = GroupCardShape,
                colors = CardDefaults.cardColors(containerColor = MaunSurface),
                border = BorderStroke(1.dp, MaunOutlineVariant),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
            ) {
                Column {
                    ProfileMenuRow(
                        icon = Icons.AutoMirrored.Rounded.ReceiptLong,
                        iconBg = MaunSurfaceLow,
                        iconTint = MaunPrimaryContainer,
                        title = "İlanlarım ($myItemsCount)",
                        onClick = onOpenMyListings
                    )
                    HorizontalDivider(color = MaunOutlineVariant)

                    ProfileMenuRow(
                        icon = Icons.AutoMirrored.Rounded.FactCheck,
                        iconBg = MaunSurfaceLow,
                        iconTint = MaunPrimaryContainer,
                        title = "Sahiplik Talepleri",
                        badgeCount = pendingClaimsCount,
                        onClick = onOpenClaims
                    )
                    HorizontalDivider(color = MaunOutlineVariant)

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(IconBoxShape)
                                .background(MaunSurfaceLow),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.NotificationsNone,
                                contentDescription = null,
                                tint = MaunPrimaryContainer,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = "Bildirim Ayarları",
                            fontFamily = LatoFontFamily,
                            fontSize = 14.sp,
                            lineHeight = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaunTextDark,
                            modifier = Modifier.weight(1f)
                        )
                        Switch(
                            checked = user.notificationsEnabled,
                            onCheckedChange = onToggleNotifications,
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.White,
                                checkedTrackColor = MaunPrimaryContainer,
                                uncheckedThumbColor = Color.White,
                                uncheckedTrackColor = MaunSurfaceContainerHigh,
                                uncheckedBorderColor = MaunOutline
                            )
                        )
                    }
                }
            }

            // Grouped Menu 2: Verification & Support
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = GroupCardShape,
                colors = CardDefaults.cardColors(containerColor = MaunSurface),
                border = BorderStroke(1.dp, MaunOutlineVariant),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
            ) {
                Column {
                    ProfileMenuRow(
                        icon = Icons.Rounded.VerifiedUser,
                        iconBg = MaunSecondaryContainer,
                        iconTint = MaunOnSecondaryContainer,
                        title = "Doğrulama Bilgilerim",
                        onClick = {
                            dialogTitle = "Güvenli Doğrulama Sistemi"
                            dialogMessage = "MAUN Kayıp Eşya uygulamasında telefon numaranız herkese açık paylaşılmaz ve doğrulama cevabı veritabanında tutulmaz. Gelen yanıtları yalnızca ilan sahibi görerek onaylar veya reddeder."
                        }
                    )
                    HorizontalDivider(color = MaunOutlineVariant)

                    ProfileMenuRow(
                        icon = Icons.AutoMirrored.Rounded.HelpOutline,
                        iconBg = MaunSurfaceLow,
                        iconTint = MaunTextMuted,
                        title = "Yardım ve Destek",
                        onClick = {
                            dialogTitle = "Yardım ve Destek"
                            dialogMessage = "Kampüs içinde bulduğunuz değerli eşyaları en yakın fakülte danışmasına veya Merkezi Kütüphane güvenlik noktasına teslim edip 'Danışmada' olarak ilan açabilirsiniz."
                        }
                    )
                    HorizontalDivider(color = MaunOutlineVariant)

                    ProfileMenuRow(
                        icon = Icons.Rounded.Info,
                        iconBg = MaunSurfaceLow,
                        iconTint = MaunTextMuted,
                        title = "Hakkında",
                        onClick = {
                            dialogTitle = "MAUN Kayıp Eşya • v0.5.0"
                            dialogMessage = "Muş Alparslan Üniversitesi kampüsü için Supabase (Auth, PostgreSQL, Storage) ve Firebase Cloud Messaging (FCM) altyapısıyla geliştirilen merkezi kayıp ve bulunan eşya takip uygulaması."
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(2.dp))

            // Full-pill Outlined Red Sign Out Action
            OutlinedButton(
                onClick = { showLogoutConfirm = true },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                shape = PillShape,
                border = BorderStroke(1.dp, MaunOutlineVariant),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = MaunSurface,
                    contentColor = MaunError
                )
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.Logout,
                    contentDescription = null,
                    tint = MaunError,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Çıkış Yap",
                    fontFamily = LatoFontFamily,
                    color = MaunError,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
            }

            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

@Composable
private fun ProfileStatCell(
    count: Int,
    label: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Text(
            text = count.toString(),
            fontFamily = SoraFontFamily,
            fontSize = 15.sp,
            lineHeight = 20.sp,
            fontWeight = FontWeight.SemiBold,
            color = Color.White
        )
        Text(
            text = label,
            fontFamily = LatoFontFamily,
            fontSize = 11.sp,
            lineHeight = 14.sp,
            letterSpacing = 0.2.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White.copy(alpha = 0.88f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun ProfileMenuRow(
    icon: ImageVector,
    iconBg: Color,
    iconTint: Color,
    title: String,
    badgeCount: Int = 0,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(IconBoxShape)
                .background(iconBg),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(20.dp)
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text = title,
            fontFamily = LatoFontFamily,
            fontSize = 14.sp,
            lineHeight = 18.sp,
            fontWeight = FontWeight.Bold,
            color = MaunTextDark,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
        if (badgeCount > 0) {
            Surface(
                shape = PillShape,
                color = MaunPrimaryContainer,
                modifier = Modifier.padding(end = 6.dp)
            ) {
                Text(
                    text = badgeCount.toString(),
                    fontFamily = SplineMonoFontFamily,
                    color = Color.White,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                )
            }
        }
        Icon(
            imageVector = Icons.Rounded.ChevronRight,
            contentDescription = null,
            tint = MaunTextMuted,
            modifier = Modifier.size(20.dp)
        )
    }
}

private fun computeUserInitials(fullName: String): String {
    val parts = fullName.trim().split(Regex("\\s+")).filter { it.isNotBlank() }
    val trLocale = Locale.forLanguageTag("tr-TR")
    return when {
        parts.isEmpty() -> ""
        parts.size == 1 -> parts[0].take(2).uppercase(trLocale)
        else -> "${parts.first().first()}${parts.last().first()}".uppercase(trLocale)
    }
}
