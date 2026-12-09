package com.brakenus.maunkayipesya.ui.profile

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.brakenus.maunkayipesya.data.UserProfile
import com.brakenus.maunkayipesya.ui.theme.MaunBackground
import com.brakenus.maunkayipesya.ui.theme.MaunBorder
import com.brakenus.maunkayipesya.ui.theme.MaunCrimson
import com.brakenus.maunkayipesya.ui.theme.MaunCrimsonDark
import com.brakenus.maunkayipesya.ui.theme.MaunRoseSoft
import com.brakenus.maunkayipesya.ui.theme.MaunTextDark
import com.brakenus.maunkayipesya.ui.theme.MaunTextMuted

@Composable
fun ProfileScreen(
    user: UserProfile,
    myItemsCount: Int,
    pendingClaimsCount: Int,
    onOpenMyListings: () -> Unit,
    onOpenClaims: () -> Unit,
    onLogout: () -> Unit,
    modifier: Modifier = Modifier
) {
    var notificationsEnabled by rememberSaveable { mutableStateOf(true) }
    var dialogTitle by rememberSaveable { mutableStateOf<String?>(null) }
    var dialogMessage by rememberSaveable { mutableStateOf<String?>(null) }
    var showLogoutConfirm by rememberSaveable { mutableStateOf(false) }

    if (dialogTitle != null && dialogMessage != null) {
        AlertDialog(
            onDismissRequest = {
                dialogTitle = null
                dialogMessage = null
            },
            title = { Text(dialogTitle!!, fontWeight = FontWeight.Bold) },
            text = { Text(dialogMessage!!) },
            confirmButton = {
                TextButton(
                    onClick = {
                        dialogTitle = null
                        dialogMessage = null
                    }
                ) {
                    Text("Tamam", color = MaunCrimson, fontWeight = FontWeight.Bold)
                }
            }
        )
    }

    if (showLogoutConfirm) {
        AlertDialog(
            onDismissRequest = { showLogoutConfirm = false },
            title = { Text("Çıkış Yap", fontWeight = FontWeight.Bold) },
            text = { Text("Hesabınızdan çıkış yapmak istediğinize emin misiniz?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showLogoutConfirm = false
                        onLogout()
                    }
                ) {
                    Text("Çıkış Yap", color = MaunCrimson, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showLogoutConfirm = false }) {
                    Text("Vazgeç")
                }
            }
        )
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaunBackground)
            .verticalScroll(rememberScrollState())
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    brush = Brush.verticalGradient(listOf(MaunCrimsonDark, MaunCrimson)),
                    shape = RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp)
                )
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 14.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Profil",
                        color = Color.White,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )
                    IconButton(
                        onClick = {
                            dialogTitle = "Hesap Bilgileri"
                            dialogMessage = "Ad Soyad: ${user.fullName}\nRol: ${user.role}\nE-posta: ${user.email}"
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Settings,
                            contentDescription = "Ayarlar",
                            tint = Color.White
                        )
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                Surface(
                    modifier = Modifier.size(82.dp),
                    shape = CircleShape,
                    color = Color.White,
                    shadowElevation = 4.dp
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.Person,
                            contentDescription = "Kullanıcı Avatarı",
                            tint = MaunCrimson,
                            modifier = Modifier.size(46.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = user.fullName,
                    color = Color.White,
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = user.role,
                    color = Color.White.copy(alpha = 0.88f),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium
                )
                Text(
                    text = user.email,
                    color = Color.White.copy(alpha = 0.72f),
                    fontSize = 12.sp
                )
                Spacer(modifier = Modifier.height(8.dp))
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column {
                ProfileMenuRow(
                    icon = Icons.AutoMirrored.Rounded.ReceiptLong,
                    title = "İlanlarım ($myItemsCount)",
                    onClick = onOpenMyListings
                )
                HorizontalDivider(color = MaunBorder, modifier = Modifier.padding(horizontal = 16.dp))

                ProfileMenuRow(
                    icon = Icons.AutoMirrored.Rounded.FactCheck,
                    title = if (pendingClaimsCount > 0) {
                        "Sahiplik Talepleri ($pendingClaimsCount Bekleyen)"
                    } else {
                        "Sahiplik Talepleri"
                    },
                    badgeCount = pendingClaimsCount,
                    onClick = onOpenClaims
                )
                HorizontalDivider(color = MaunBorder, modifier = Modifier.padding(horizontal = 16.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .background(MaunRoseSoft, RoundedCornerShape(10.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.NotificationsNone,
                            contentDescription = null,
                            tint = MaunCrimson,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = "Bildirim Ayarları",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Medium,
                        color = MaunTextDark,
                        modifier = Modifier.weight(1f)
                    )
                    Switch(
                        checked = notificationsEnabled,
                        onCheckedChange = { notificationsEnabled = it },
                        colors = SwitchDefaults.colors(checkedTrackColor = MaunCrimson)
                    )
                }

                HorizontalDivider(color = MaunBorder, modifier = Modifier.padding(horizontal = 16.dp))

                ProfileMenuRow(
                    icon = Icons.Rounded.VerifiedUser,
                    title = "Doğrulama Bilgilerim",
                    onClick = {
                        dialogTitle = "Güvenli Doğrulama Sistemi"
                        dialogMessage = "MAUN Kayıp Eşya uygulamasında telefon numaranız herkese açık paylaşılmaz. Sahiplik doğrulaması, ilanı açanın belirlediği gizli soru-cevap mekanizmasıyla yapılır."
                    }
                )
                HorizontalDivider(color = MaunBorder, modifier = Modifier.padding(horizontal = 16.dp))

                ProfileMenuRow(
                    icon = Icons.AutoMirrored.Rounded.HelpOutline,
                    title = "Yardım ve Destek",
                    onClick = {
                        dialogTitle = "Yardım ve Destek"
                        dialogMessage = "Kampüs içinde bulduğunuz değerli eşyaları en yakın fakülte danışmasına veya Merkezi Kütüphane güvenlik noktasına teslim edip 'Danışmada' olarak ilan açabilirsiniz."
                    }
                )
                HorizontalDivider(color = MaunBorder, modifier = Modifier.padding(horizontal = 16.dp))

                ProfileMenuRow(
                    icon = Icons.Rounded.Info,
                    title = "Hakkında",
                    onClick = {
                        dialogTitle = "MAUN Kayıp Eşya • v0.3.0"
                        dialogMessage = "Muş Alparslan Üniversitesi kampüsü için geliştirilen merkezi kayıp ve bulunan eşya takip mobil uygulaması. Kamera destekli fotoğraflı ilan, sahiplik talebi onayı ve çevrimdışı çalışma özelliklerini içerir."
                    }
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedButton(
            onClick = { showLogoutConfirm = true },
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .height(50.dp),
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.dp, MaunCrimson)
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.Logout,
                contentDescription = null,
                tint = MaunCrimson,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "Çıkış Yap",
                color = MaunCrimson,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp
            )
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
private fun ProfileMenuRow(
    icon: ImageVector,
    title: String,
    badgeCount: Int = 0,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .background(MaunRoseSoft, RoundedCornerShape(10.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaunCrimson,
                modifier = Modifier.size(20.dp)
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text = title,
            fontSize = 15.sp,
            fontWeight = FontWeight.Medium,
            color = MaunTextDark,
            modifier = Modifier.weight(1f)
        )
        if (badgeCount > 0) {
            Surface(
                shape = CircleShape,
                color = MaunCrimson,
                modifier = Modifier.padding(end = 6.dp)
            ) {
                Text(
                    text = badgeCount.toString(),
                    color = Color.White,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                )
            }
        }
        Icon(
            imageVector = Icons.Rounded.ChevronRight,
            contentDescription = null,
            tint = MaunTextMuted
        )
    }
}
