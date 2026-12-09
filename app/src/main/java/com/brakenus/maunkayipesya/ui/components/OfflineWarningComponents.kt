package com.brakenus.maunkayipesya.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.WifiOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.brakenus.maunkayipesya.ui.theme.LatoFontFamily
import com.brakenus.maunkayipesya.ui.theme.MaunBackground
import com.brakenus.maunkayipesya.ui.theme.MaunErrorContainer
import com.brakenus.maunkayipesya.ui.theme.MaunOnErrorContainer
import com.brakenus.maunkayipesya.ui.theme.MaunOnTertiaryContainer
import com.brakenus.maunkayipesya.ui.theme.MaunOutlineVariant
import com.brakenus.maunkayipesya.ui.theme.MaunPrimaryContainer
import com.brakenus.maunkayipesya.ui.theme.MaunSurface
import com.brakenus.maunkayipesya.ui.theme.MaunSurfaceContainer
import com.brakenus.maunkayipesya.ui.theme.MaunTertiaryContainer
import com.brakenus.maunkayipesya.ui.theme.MaunTextDark
import com.brakenus.maunkayipesya.ui.theme.MaunTextMuted
import com.brakenus.maunkayipesya.ui.theme.SoraFontFamily
import com.brakenus.maunkayipesya.ui.theme.SplineMonoFontFamily

private val DialogPillShape = RoundedCornerShape(999.dp)

/**
 * İnternet bağlantısı yokken ekranda görünen ve altında "Tekrar Dene" düğmesi bulunan uyarı penceresi.
 */
@Composable
fun OfflineWarningDialog(
    lastCheckedTime: String,
    retryFeedback: String?,
    onRetry: () -> Unit,
    onContinueOffline: () -> Unit
) {
    Dialog(
        onDismissRequest = onContinueOffline,
        properties = DialogProperties(dismissOnBackPress = true, dismissOnClickOutside = false)
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = MaunSurface),
            border = BorderStroke(1.dp, MaunOutlineVariant),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 22.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Surface(
                    modifier = Modifier.size(56.dp),
                    shape = CircleShape,
                    color = MaunTertiaryContainer,
                    border = BorderStroke(1.dp, MaunOutlineVariant)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.WifiOff,
                            contentDescription = "İnternet Bağlantısı Yok",
                            tint = MaunOnTertiaryContainer,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = "İnternet Bağlantısı Yok",
                    fontFamily = SoraFontFamily,
                    fontSize = 18.sp,
                    lineHeight = 24.sp,
                    letterSpacing = (-0.2).sp,
                    fontWeight = FontWeight.Bold,
                    color = MaunTextDark,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Cihazınızda aktif internet erişimi tespit edilemedi. Kayıtlı ilanları incelemeye, sahiplik talebi oluşturmaya ve fotoğraflı ilan kaydetmeye çevrimdışı devam edebilirsiniz. Canlı kampüs haritası için internet bağlantısı gerekir.",
                    fontFamily = LatoFontFamily,
                    fontSize = 13.sp,
                    lineHeight = 19.sp,
                    color = MaunTextMuted,
                    textAlign = TextAlign.Center
                )

                if (retryFeedback != null) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaunErrorContainer,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = retryFeedback,
                            color = MaunOnErrorContainer,
                            fontFamily = LatoFontFamily,
                            fontSize = 12.sp,
                            lineHeight = 16.sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                        )
                    }
                } else {
                    Spacer(modifier = Modifier.height(10.dp))
                    Surface(
                        shape = DialogPillShape,
                        color = MaunBackground,
                        border = BorderStroke(1.dp, MaunOutlineVariant)
                    ) {
                        Text(
                            text = "Son kontrol: $lastCheckedTime",
                            fontFamily = SplineMonoFontFamily,
                            fontSize = 11.sp,
                            lineHeight = 14.sp,
                            fontWeight = FontWeight.Medium,
                            color = MaunTextMuted,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                Button(
                    onClick = onRetry,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(46.dp),
                    shape = DialogPillShape,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaunPrimaryContainer,
                        contentColor = Color.White
                    ),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Tekrar Dene",
                        fontFamily = LatoFontFamily,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(DialogPillShape)
                        .clickable(onClick = onContinueOffline),
                    shape = DialogPillShape,
                    color = MaunSurfaceContainer,
                    border = BorderStroke(1.dp, MaunOutlineVariant)
                ) {
                    Text(
                        text = "Çevrimdışı Devam Et",
                        color = MaunTextMuted,
                        fontFamily = LatoFontFamily,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(vertical = 11.dp)
                    )
                }
            }
        }
    }
}

/**
 * Kullanıcı çevrimdışı devam etmeyi seçtiğinde üstte görünen ve anlık "Tekrar Dene" düğmesi sunan şerit.
 */
@Composable
fun OfflineStatusBanner(
    onRetryClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = MaunBackground,
        border = BorderStroke(1.dp, MaunOutlineVariant),
        shadowElevation = 0.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 14.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Surface(
                    modifier = Modifier.size(28.dp),
                    shape = CircleShape,
                    color = MaunTertiaryContainer
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.WifiOff,
                            contentDescription = null,
                            tint = MaunOnTertiaryContainer,
                            modifier = Modifier.size(15.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Çevrimdışı Mod • Veriler cihazdan okunuyor",
                    color = MaunTextDark,
                    fontFamily = LatoFontFamily,
                    fontSize = 12.sp,
                    lineHeight = 16.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            Surface(
                modifier = Modifier
                    .clip(DialogPillShape)
                    .clickable(onClick = onRetryClick),
                shape = DialogPillShape,
                color = MaunTertiaryContainer,
                border = BorderStroke(1.dp, MaunOutlineVariant)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = null,
                        tint = MaunOnTertiaryContainer,
                        modifier = Modifier.size(13.dp)
                    )
                    Text(
                        text = "Tekrar Dene",
                        color = MaunOnTertiaryContainer,
                        fontFamily = LatoFontFamily,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}
