package com.brakenus.maunkayipesya.ui.auth

import androidx.annotation.DrawableRes
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.brakenus.maunkayipesya.R
import com.brakenus.maunkayipesya.ui.theme.LatoFontFamily
import com.brakenus.maunkayipesya.ui.theme.MaunBackground
import com.brakenus.maunkayipesya.ui.theme.MaunKayipEsyaTheme
import com.brakenus.maunkayipesya.ui.theme.MaunOnSecondaryContainer
import com.brakenus.maunkayipesya.ui.theme.MaunOutlineVariant
import com.brakenus.maunkayipesya.ui.theme.MaunPrimary
import com.brakenus.maunkayipesya.ui.theme.MaunPrimaryContainer
import com.brakenus.maunkayipesya.ui.theme.MaunRoseSoft
import com.brakenus.maunkayipesya.ui.theme.MaunSecondaryContainer
import com.brakenus.maunkayipesya.ui.theme.MaunSurface
import com.brakenus.maunkayipesya.ui.theme.MaunSurfaceContainer
import com.brakenus.maunkayipesya.ui.theme.MaunTextDark
import com.brakenus.maunkayipesya.ui.theme.MaunTextMuted
import com.brakenus.maunkayipesya.ui.theme.SoraFontFamily
import kotlinx.coroutines.launch

private data class OnboardingStep(
    @param:DrawableRes val illustrationRes: Int,
    val illustrationDescription: String,
    val badgeText: String,
    val badgeBg: Color,
    val badgeTextColor: Color,
    val title: String,
    val description: String
)

private val onboardingSteps = listOf(
    OnboardingStep(
        illustrationRes = R.drawable.onboarding_search,
        illustrationDescription = "MAUN Kampüs Kayıp Eşya",
        badgeText = "1 / 3 • Hızlı Arama",
        badgeBg = MaunRoseSoft,
        badgeTextColor = MaunPrimary,
        title = "Kayıp Eşyalarını\nKolayca Bul",
        description = "Muş Alparslan Üniversitesi kampüsünde kaybolan veya bulunan eşyaları bina ve kategori bazında saniyeler içinde filtrele."
    ),
    OnboardingStep(
        illustrationRes = R.drawable.onboarding_verify,
        illustrationDescription = "Güvenli Sahiplik Doğrulaması",
        badgeText = "2 / 3 • Gizlilik Öncelikli",
        badgeBg = MaunSecondaryContainer,
        badgeTextColor = MaunOnSecondaryContainer,
        title = "Güvenli Sahiplik\nDoğrulaması",
        description = "Telefon numaranı herkese açık paylaşmadan, gizli doğrulama sorusuyla eşyanın gerçek sahibini güvenle eşleştir."
    ),
    OnboardingStep(
        illustrationRes = R.drawable.onboarding_map,
        illustrationDescription = "Kampüs Haritası ve Danışma Takibi",
        badgeText = "3 / 3 • Hazırsın!",
        badgeBg = MaunRoseSoft,
        badgeTextColor = MaunPrimary,
        title = "Kampüs Haritası &\nDanışma Takibi",
        description = "Fakülte danışmalarına bırakılan eşyaları kampüs haritasında görüntüle, birkaç adımda yeni ilan oluştur."
    )
)

/**
 * Compact Campus UI — 3 adımlı kaydırılabilir ve tıklanabilir karşılama akışı.
 */
@Composable
fun WelcomeScreen(
    onStartRegister: () -> Unit,
    onGoToLogin: () -> Unit
) {
    val pagerState = rememberPagerState(pageCount = { onboardingSteps.size })
    val scope = rememberCoroutineScope()
    val isLastPage = pagerState.currentPage == onboardingSteps.lastIndex

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaunBackground)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        // Üst Marka Şeridi + Atla Hapı
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    modifier = Modifier.size(36.dp),
                    shape = RoundedCornerShape(12.dp),
                    color = MaunSurface,
                    border = BorderStroke(1.dp, MaunOutlineVariant)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.maun_app_logo),
                        contentDescription = "MAUN Kayıp Eşya Logosu",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }

                Text(
                    text = "MAUN Kayıp Eşya",
                    fontFamily = SoraFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 15.sp,
                    lineHeight = 20.sp,
                    letterSpacing = (-0.1).sp,
                    color = MaunPrimaryContainer
                )
            }

            Surface(
                shape = CircleShape,
                color = MaunSurfaceContainer,
                modifier = Modifier
                    .clip(CircleShape)
                    .clickable(role = Role.Button, onClick = onGoToLogin)
            ) {
                Text(
                    text = "Atla",
                    fontFamily = LatoFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    lineHeight = 16.sp,
                    letterSpacing = 0.1.sp,
                    color = MaunTextMuted,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                )
            }
        }

        // 3 Adımlı Görsel & Metin Sahnesi
        HorizontalPager(
            state = pagerState,
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        ) { pageIndex ->
            val step = onboardingSteps[pageIndex]
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(vertical = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(1.5f),
                    shape = RoundedCornerShape(22.dp),
                    color = MaunSurface,
                    border = BorderStroke(1.dp, MaunOutlineVariant)
                ) {
                    Image(
                        painter = painterResource(id = step.illustrationRes),
                        contentDescription = step.illustrationDescription,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }

                Spacer(modifier = Modifier.height(20.dp))

                Column(
                    modifier = Modifier.widthIn(max = 320.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        shape = CircleShape,
                        color = step.badgeBg
                    ) {
                        Text(
                            text = step.badgeText,
                            fontFamily = LatoFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp,
                            lineHeight = 14.sp,
                            letterSpacing = 0.2.sp,
                            color = step.badgeTextColor,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                        )
                    }

                    Text(
                        text = step.title,
                        fontFamily = SoraFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 26.sp,
                        lineHeight = 32.sp,
                        letterSpacing = (-0.4).sp,
                        color = MaunTextDark,
                        textAlign = TextAlign.Center
                    )

                    Text(
                        text = step.description,
                        fontFamily = LatoFontFamily,
                        fontWeight = FontWeight.Normal,
                        fontSize = 14.sp,
                        lineHeight = 20.sp,
                        color = MaunTextMuted,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }

        // Animasyonlu Adım Göstergesi ve Her Zaman Aktif Ana Aksiyon
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                repeat(onboardingSteps.size) { index ->
                    val active = pagerState.currentPage == index
                    val dotWidth by animateDpAsState(
                        targetValue = if (active) 24.dp else 8.dp,
                        animationSpec = tween(durationMillis = 150),
                        label = "onboardingDotWidth"
                    )
                    val dotColor by animateColorAsState(
                        targetValue = if (active) MaunPrimaryContainer else MaunOutlineVariant,
                        animationSpec = tween(durationMillis = 150),
                        label = "onboardingDotColor"
                    )
                    Box(
                        modifier = Modifier
                            .width(dotWidth)
                            .height(8.dp)
                            .clip(CircleShape)
                            .background(dotColor)
                            .semantics { contentDescription = "Adım ${index + 1}" }
                            .clickable(role = Role.Tab) {
                                scope.launch {
                                    pagerState.animateScrollToPage(index)
                                }
                            }
                    )
                }
            }

            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Button(
                    onClick = {
                        if (isLastPage) {
                            onStartRegister()
                        } else {
                            scope.launch {
                                pagerState.animateScrollToPage(pagerState.currentPage + 1)
                            }
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    shape = CircleShape,
                    contentPadding = PaddingValues(horizontal = 24.dp, vertical = 12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaunPrimaryContainer,
                        contentColor = Color.White
                    ),
                    elevation = ButtonDefaults.buttonElevation(
                        defaultElevation = 0.dp,
                        pressedElevation = 0.dp
                    )
                ) {
                    Text(
                        text = if (isLastPage) "Başla" else "Devam Et",
                        fontFamily = LatoFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        lineHeight = 18.sp,
                        letterSpacing = 0.1.sp
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = "Hesabın var mı? ",
                        fontFamily = LatoFontFamily,
                        fontWeight = FontWeight.Normal,
                        fontSize = 14.sp,
                        lineHeight = 20.sp,
                        color = MaunTextMuted
                    )
                    Text(
                        text = "Giriş Yap",
                        fontFamily = LatoFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        lineHeight = 20.sp,
                        color = MaunPrimaryContainer,
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .clickable(role = Role.Button, onClick = onGoToLogin)
                            .padding(horizontal = 4.dp, vertical = 4.dp)
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun WelcomeScreenPreview() {
    MaunKayipEsyaTheme {
        WelcomeScreen(
            onStartRegister = {},
            onGoToLogin = {}
        )
    }
}
