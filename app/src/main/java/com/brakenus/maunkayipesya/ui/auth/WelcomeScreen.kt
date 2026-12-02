package com.brakenus.maunkayipesya.ui.auth

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.brakenus.maunkayipesya.R
import com.brakenus.maunkayipesya.ui.theme.MaunBackground
import com.brakenus.maunkayipesya.ui.theme.MaunCrimson
import com.brakenus.maunkayipesya.ui.theme.MaunCrimsonDark
import com.brakenus.maunkayipesya.ui.theme.MaunRoseSoft
import com.brakenus.maunkayipesya.ui.theme.MaunTextDark
import com.brakenus.maunkayipesya.ui.theme.MaunTextMuted
import com.brakenus.maunkayipesya.ui.theme.StatusFoundBg
import com.brakenus.maunkayipesya.ui.theme.StatusFoundText
import com.brakenus.maunkayipesya.ui.theme.StatusSecurityBg
import com.brakenus.maunkayipesya.ui.theme.StatusSecurityText

private data class OnboardingPage(
    val title: String,
    val description: String,
    val badgeText: String,
    val icon: ImageVector? = null,
    val iconBg: Color = MaunRoseSoft,
    val iconTint: Color = MaunCrimson
)

private val onboardingPages = listOf(
    OnboardingPage(
        title = "Kayıp Eşyalarını\nKolayca Bul",
        description = "Muş Alparslan Üniversitesi kampüsünde kaybolan veya bulunan eşyaları bina ve kategori bazında saniyeler içinde filtrele.",
        badgeText = "1 / 3 • Hızlı Arama"
    ),
    OnboardingPage(
        title = "Güvenli Sahiplik\nDoğrulaması",
        description = "Telefon numaranı herkese açık paylaşmadan, gizli doğrulama sorusuyla eşyanın gerçek sahibini güvenle eşleştir.",
        badgeText = "2 / 3 • Gizlilik Öncelikli",
        icon = Icons.Rounded.VerifiedUser,
        iconBg = StatusSecurityBg,
        iconTint = StatusSecurityText
    ),
    OnboardingPage(
        title = "Kampüs Haritası &\nDanışma Takibi",
        description = "Fakülte danışmalarına bırakılan eşyaları kampüs haritasında görüntüle, birkaç adımda yeni ilan oluştur.",
        badgeText = "3 / 3 • Hazırsın!",
        icon = Icons.Rounded.Map,
        iconBg = StatusFoundBg,
        iconTint = StatusFoundText
    )
)

/**
 * 3 sayfalık kaydırmalı bilgilendirme ekranı.
 * "Başla" butonu yalnızca 3. sayfaya kaydırıldığında aktif olur.
 */
@Composable
fun WelcomeScreen(
    onStartRegister: () -> Unit,
    onGoToLogin: () -> Unit
) {
    val pagerState = rememberPagerState(pageCount = { onboardingPages.size })
    val isLastPage = pagerState.currentPage == onboardingPages.lastIndex

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaunBackground)
            .statusBarsPadding()
            .padding(horizontal = 24.dp, vertical = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        // Üst marka şeridi
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Image(
                    painter = painterResource(id = R.drawable.maun_app_logo),
                    contentDescription = "MAUN Logo",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(34.dp)
                        .clip(RoundedCornerShape(9.dp))
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "MAUN Kayıp Eşya",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaunCrimsonDark
                )
            }

            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaunRoseSoft
            ) {
                Text(
                    text = onboardingPages[pagerState.currentPage].badgeText,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaunCrimson,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                )
            }
        }

        // 3 Sayfalık Kaydırılabilir Bilgilendirme Alanı
        HorizontalPager(
            state = pagerState,
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        ) { pageIndex ->
            val page = onboardingPages[pageIndex]
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                if (pageIndex == 0) {
                    // İlk sayfada resmi MAUN Kayıp Eşya logosu
                    Box(
                        modifier = Modifier.size(196.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Surface(
                            modifier = Modifier.size(176.dp),
                            shape = CircleShape,
                            color = MaunRoseSoft.copy(alpha = 0.7f)
                        ) {}
                        Surface(
                            modifier = Modifier.size(134.dp),
                            shape = RoundedCornerShape(32.dp),
                            color = Color.White,
                            shadowElevation = 10.dp
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.maun_app_logo),
                                contentDescription = "MAUN Kayıp Eşya Logosu",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(4.dp)
                                    .clip(RoundedCornerShape(28.dp))
                            )
                        }
                    }
                } else {
                    Box(
                        modifier = Modifier.size(196.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Surface(
                            modifier = Modifier.size(176.dp),
                            shape = CircleShape,
                            color = page.iconBg.copy(alpha = 0.7f)
                        ) {}
                        Box(
                            modifier = Modifier
                                .size(124.dp)
                                .clip(RoundedCornerShape(32.dp))
                                .background(
                                    Brush.linearGradient(
                                        colors = listOf(MaunCrimsonDark, MaunCrimson)
                                    )
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = page.icon!!,
                                contentDescription = page.title,
                                tint = Color.White,
                                modifier = Modifier.size(60.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(28.dp))

                Text(
                    text = page.title,
                    fontSize = 27.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaunTextDark,
                    textAlign = TextAlign.Center,
                    lineHeight = 33.sp
                )

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = page.description,
                    fontSize = 14.sp,
                    color = MaunTextMuted,
                    textAlign = TextAlign.Center,
                    lineHeight = 21.sp,
                    modifier = Modifier.padding(horizontal = 6.dp)
                )
            }
        }

        // Alt Gösterge ve Buton Alanı
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Animasyonlu 3 nokta göstergesi
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                repeat(onboardingPages.size) { index ->
                    val active = pagerState.currentPage == index
                    val dotWidth by animateDpAsState(
                        targetValue = if (active) 26.dp else 8.dp,
                        label = "dotWidth"
                    )
                    val dotColor by animateColorAsState(
                        targetValue = if (active) MaunCrimson else Color(0xFFD1D5DB),
                        label = "dotColor"
                    )
                    Box(
                        modifier = Modifier
                            .width(dotWidth)
                            .height(8.dp)
                            .clip(CircleShape)
                            .background(dotColor)
                    )
                }
            }

            if (!isLastPage) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = "Başlamak için bilgilendirme kartlarını sola kaydırın",
                        fontSize = 12.sp,
                        color = MaunTextMuted,
                        fontWeight = FontWeight.Medium
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                        contentDescription = null,
                        tint = MaunCrimson,
                        modifier = Modifier.size(14.dp)
                    )
                }
            } else {
                Spacer(modifier = Modifier.height(16.dp))
            }

            Button(
                onClick = onStartRegister,
                enabled = isLastPage,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaunCrimson,
                    contentColor = Color.White,
                    disabledContainerColor = Color(0xFFE5E7EB),
                    disabledContentColor = Color(0xFF9CA3AF)
                )
            ) {
                Text(
                    text = if (isLastPage) "Başla" else "Başla (${pagerState.currentPage + 1}/3)",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "Hesabın var mı? ",
                    fontSize = 14.sp,
                    color = MaunTextMuted
                )
                Text(
                    text = "Giriş Yap",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaunCrimson,
                    modifier = Modifier
                        .clickable(onClick = onGoToLogin)
                        .padding(vertical = 4.dp)
                )
            }
        }
    }
}
