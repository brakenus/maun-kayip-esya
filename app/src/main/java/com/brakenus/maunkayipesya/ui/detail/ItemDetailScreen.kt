package com.brakenus.maunkayipesya.ui.detail

import android.content.Intent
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material.icons.rounded.ZoomIn
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.brakenus.maunkayipesya.data.rememberSavedItemPhoto
import com.brakenus.maunkayipesya.model.ItemStatus
import com.brakenus.maunkayipesya.model.LostItem
import com.brakenus.maunkayipesya.ui.components.StatusBadge
import com.brakenus.maunkayipesya.ui.components.categoryIcon
import com.brakenus.maunkayipesya.ui.theme.MaunBackground
import com.brakenus.maunkayipesya.ui.theme.MaunCrimson
import com.brakenus.maunkayipesya.ui.theme.MaunCrimsonDark
import com.brakenus.maunkayipesya.ui.theme.MaunTextDark
import com.brakenus.maunkayipesya.ui.theme.MaunTextMuted
import com.brakenus.maunkayipesya.ui.theme.StatusSecurityBg
import com.brakenus.maunkayipesya.ui.theme.StatusSecurityText
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ItemDetailScreen(
    item: LostItem,
    canManageItem: Boolean,
    onBack: () -> Unit,
    onMarkDelivered: (String) -> Unit,
    onDelete: (String) -> Unit
) {
    val context = LocalContext.current
    var userAnswer by remember(item.id) { mutableStateOf("") }
    var verificationState by remember(item.id) { mutableStateOf<Boolean?>(null) }
    var showDeleteDialog by remember { mutableStateOf(false) }
    var showFullPhotoDialog by remember { mutableStateOf(false) }
    val photoBitmap = rememberSavedItemPhoto(item.photoPath)

    if (showFullPhotoDialog && photoBitmap != null) {
        Dialog(
            onDismissRequest = { showFullPhotoDialog = false },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.92f))
                    .clickable { showFullPhotoDialog = false },
                contentAlignment = Alignment.Center
            ) {
                Image(
                    bitmap = photoBitmap,
                    contentDescription = item.title,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                )
                Surface(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(20.dp),
                    shape = CircleShape,
                    color = Color.White.copy(alpha = 0.2f)
                ) {
                    IconButton(onClick = { showFullPhotoDialog = false }) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Kapat",
                            tint = Color.White
                        )
                    }
                }
            }
        }
    }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("İlanı Sil", fontWeight = FontWeight.Bold) },
            text = { Text("Bu ilanı kalıcı olarak silmek istediğinize emin misiniz?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteDialog = false
                        onDelete(item.id)
                    }
                ) {
                    Text("Sil", color = MaunCrimson, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) {
                    Text("Vazgeç")
                }
            }
        )
    }

    Scaffold(
        containerColor = MaunBackground,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "İlan Detayı",
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Geri",
                            tint = Color.White
                        )
                    }
                },
                actions = {
                    IconButton(
                        onClick = {
                            val shareText = "MAUN Kayıp Eşya • ${item.status.label}: ${item.title} (${item.locationDetail})"
                            val intent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_TEXT, shareText)
                            }
                            context.startActivity(Intent.createChooser(intent, "İlanı Paylaş"))
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Share,
                            contentDescription = "Paylaş",
                            tint = Color.White
                        )
                    }
                    if (canManageItem) {
                        IconButton(onClick = { showDeleteDialog = true }) {
                            Icon(
                                imageVector = Icons.Rounded.DeleteOutline,
                                contentDescription = "Sil",
                                tint = Color.White
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaunCrimson)
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Görsel Hero Kartı (Kamera/Galeri fotoğrafı varsa gerçek fotoğraf, yoksa kurumsal ikon)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(if (photoBitmap != null) 216.dp else 176.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(
                        Brush.linearGradient(
                            colors = listOf(Color(0xFF23171B), MaunCrimsonDark, Color(0xFF3E1019))
                        )
                    )
                    .then(
                        if (photoBitmap != null) {
                            Modifier.clickable { showFullPhotoDialog = true }
                        } else {
                            Modifier
                        }
                    )
            ) {
                if (photoBitmap != null) {
                    Image(
                        bitmap = photoBitmap,
                        contentDescription = item.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        Color.Black.copy(alpha = 0.28f),
                                        Color.Transparent,
                                        Color.Black.copy(alpha = 0.56f)
                                    )
                                )
                            )
                    )
                    Surface(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(12.dp),
                        shape = RoundedCornerShape(10.dp),
                        color = Color.Black.copy(alpha = 0.55f)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.ZoomIn,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = "Büyütmek için dokunun",
                                color = Color.White,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                } else {
                    Surface(
                        modifier = Modifier
                            .size(84.dp)
                            .align(Alignment.Center),
                        shape = CircleShape,
                        color = Color.White.copy(alpha = 0.14f)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = categoryIcon(item.category),
                                contentDescription = item.category,
                                tint = Color.White,
                                modifier = Modifier.size(44.dp)
                            )
                        }
                    }
                }

                StatusBadge(
                    status = item.status,
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(14.dp)
                )

                Text(
                    text = item.category,
                    color = Color.White.copy(alpha = 0.9f),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(14.dp)
                )
            }

            // İlan Bilgileri
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = item.title,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaunTextDark
                )
                Text(
                    text = item.category,
                    fontSize = 13.sp,
                    color = MaunTextMuted,
                    fontWeight = FontWeight.Medium
                )

                Spacer(modifier = Modifier.height(2.dp))

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.CalendarToday,
                        contentDescription = null,
                        tint = MaunCrimson,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = item.createdAt,
                        fontSize = 13.sp,
                        color = MaunTextDark
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.LocationOn,
                        contentDescription = null,
                        tint = MaunCrimson,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "${item.locationScope.label} – ${item.locationDetail}",
                        fontSize = 13.sp,
                        color = MaunTextDark,
                        fontWeight = FontWeight.Medium
                    )
                }

                if (item.description.isNotBlank()) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = item.description,
                        fontSize = 14.sp,
                        color = MaunTextDark,
                        lineHeight = 20.sp
                    )
                }
            }

            if (item.securityUnit.isNotBlank()) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = StatusSecurityBg)
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Security,
                            contentDescription = null,
                            tint = StatusSecurityText
                        )
                        Column {
                            Text(
                                text = "Güvenlik / Danışma Biriminde",
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = StatusSecurityText
                            )
                            Text(
                                text = item.securityUnit,
                                fontSize = 13.sp,
                                color = MaunTextDark
                            )
                        }
                    }
                }
            }

            if (item.status == ItemStatus.DELIVERED) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = StatusSecurityBg)
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = null,
                            tint = StatusSecurityText,
                            modifier = Modifier.size(28.dp)
                        )
                        Column {
                            Text(
                                text = "Eşya Teslim Edildi",
                                fontWeight = FontWeight.Bold,
                                color = StatusSecurityText,
                                fontSize = 15.sp
                            )
                            Text(
                                text = "Sahiplik doğrulaması tamamlandı ve ilan kapatıldı.",
                                fontSize = 13.sp,
                                color = MaunTextDark
                            )
                        }
                    }
                }
            } else {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.VerifiedUser,
                                contentDescription = null,
                                tint = StatusSecurityText
                            )
                            Text(
                                text = "Sahiplik Doğrulama Sorusu",
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp,
                                color = MaunTextDark
                            )
                        }

                        Text(
                            text = item.verificationQuestion,
                            fontSize = 14.sp,
                            color = MaunTextDark,
                            lineHeight = 20.sp
                        )

                        OutlinedTextField(
                            value = userAnswer,
                            onValueChange = {
                                userAnswer = it
                                verificationState = null
                            },
                            placeholder = { Text("Yanıtınız") },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = Color(0xFFFAFAFA),
                                unfocusedContainerColor = Color(0xFFFAFAFA)
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )

                        Button(
                            onClick = {
                                val trLocale = Locale.forLanguageTag("tr-TR")
                                val expected = item.verificationAnswer.trim().lowercase(trLocale)
                                val actual = userAnswer.trim().lowercase(trLocale)
                                verificationState = expected.isNotEmpty() && actual == expected
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = MaunCrimson)
                        ) {
                            Text(
                                text = "Sahipliği Doğrula",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        when (verificationState) {
                            true -> {
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = StatusSecurityBg,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier.padding(12.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Text(
                                            text = "Doğrulama başarılı! Eşya eşleşmesi onaylandı.",
                                            color = StatusSecurityText,
                                            fontWeight = FontWeight.SemiBold,
                                            fontSize = 13.sp
                                        )
                                        Button(
                                            onClick = { onMarkDelivered(item.id) },
                                            modifier = Modifier.fillMaxWidth(),
                                            shape = RoundedCornerShape(10.dp),
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = StatusSecurityText
                                            )
                                        ) {
                                            Text("Teslim Edildi Olarak İşaretle")
                                        }
                                    }
                                }
                            }

                            false -> {
                                Text(
                                    text = "Yanıt eşleşmedi. Lütfen tekrar kontrol edin.",
                                    color = MaunCrimson,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Medium
                                )
                            }

                            null -> Unit
                        }
                    }
                }
            }
        }
    }
}
