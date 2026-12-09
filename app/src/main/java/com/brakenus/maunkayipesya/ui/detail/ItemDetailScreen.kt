package com.brakenus.maunkayipesya.ui.detail

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CloudUpload
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.HourglassTop
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material.icons.rounded.ZoomIn
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import kotlinx.coroutines.launch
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
import androidx.core.content.ContextCompat
import com.brakenus.maunkayipesya.data.PhotoStorageManager
import com.brakenus.maunkayipesya.data.UserProfile
import com.brakenus.maunkayipesya.data.rememberSavedItemPhoto
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import com.brakenus.maunkayipesya.model.ClaimStatus
import com.brakenus.maunkayipesya.model.ItemClaim
import com.brakenus.maunkayipesya.model.ItemStatus
import com.brakenus.maunkayipesya.model.LostItem
import com.brakenus.maunkayipesya.ui.claims.ClaimStatusBadge
import com.brakenus.maunkayipesya.ui.components.StatusBadge
import com.brakenus.maunkayipesya.ui.components.categoryIcon
import com.brakenus.maunkayipesya.ui.theme.MaunBackground
import com.brakenus.maunkayipesya.ui.theme.MaunBorder
import com.brakenus.maunkayipesya.ui.theme.MaunCrimson
import com.brakenus.maunkayipesya.ui.theme.MaunCrimsonDark
import com.brakenus.maunkayipesya.ui.theme.MaunRoseSoft
import com.brakenus.maunkayipesya.ui.theme.MaunTextDark
import com.brakenus.maunkayipesya.ui.theme.MaunTextMuted
import com.brakenus.maunkayipesya.ui.theme.StatusFoundBg
import com.brakenus.maunkayipesya.ui.theme.StatusFoundText
import com.brakenus.maunkayipesya.ui.theme.StatusSecurityBg
import com.brakenus.maunkayipesya.ui.theme.StatusSecurityText

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ItemDetailScreen(
    item: LostItem,
    currentUser: UserProfile,
    claimsForItem: List<ItemClaim>,
    onBack: () -> Unit,
    onAttachPhoto: suspend (localPhotoPath: String) -> String?,
    onSubmitClaim: suspend (answer: String, contactNote: String) -> String?,
    onApproveClaim: (ItemClaim) -> Unit,
    onRejectClaim: (ItemClaim) -> Unit,
    onMarkDelivered: (String) -> Unit,
    onDelete: (String) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val isOwner = (item.ownerId.isNotBlank() && item.ownerId == currentUser.uid) ||
        item.ownerEmail.equals(currentUser.email, ignoreCase = true)
    val myLatestClaim = claimsForItem.firstOrNull {
        (it.claimantId.isNotBlank() && it.claimantId == currentUser.uid) ||
            it.claimantEmail.equals(currentUser.email, ignoreCase = true)
    }

    var userAnswer by rememberSaveable(item.id) { mutableStateOf("") }
    var contactNote by rememberSaveable(item.id) { mutableStateOf("") }
    var claimError by rememberSaveable(item.id) { mutableStateOf<String?>(null) }
    var isSubmittingClaim by rememberSaveable(item.id) { mutableStateOf(false) }
    var isUploadingPhoto by rememberSaveable(item.id) { mutableStateOf(false) }
    var photoUploadNotice by rememberSaveable(item.id) { mutableStateOf<String?>(null) }
    var pendingDetailCameraPath by rememberSaveable(item.id) { mutableStateOf("") }
    var showDeleteDialog by rememberSaveable { mutableStateOf(false) }
    var showFullPhotoDialog by rememberSaveable { mutableStateOf(false) }

    val photoBitmap = rememberSavedItemPhoto(item.photoPath, item.photoUrl)

    val uploadImportedPath: (String) -> Unit = { localPath ->
        scope.launch {
            isUploadingPhoto = true
            photoUploadNotice = null
            val err = onAttachPhoto(localPath)
            isUploadingPhoto = false
            if (err != null) {
                PhotoStorageManager.deletePhotoFile(context, localPath)
                photoUploadNotice = err
            } else {
                photoUploadNotice = null
            }
        }
    }

    val detailTakePictureLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { captured ->
        val saved = PhotoStorageManager.consumePendingCameraPath(context)
        val tempPath = pendingDetailCameraPath.ifBlank { saved }
        pendingDetailCameraPath = ""
        if (captured && tempPath.isNotBlank()) {
            isUploadingPhoto = true
            scope.launch {
                val imported = withContext(Dispatchers.IO) {
                    PhotoStorageManager.importFromTempFile(context, tempPath)
                }
                imported.fold(
                    onSuccess = { uploadImportedPath(it) },
                    onFailure = { err ->
                        isUploadingPhoto = false
                        photoUploadNotice = "Fotoğraf işlenemedi: ${err.message ?: "hata"}"
                    }
                )
            }
        } else if (tempPath.isNotBlank()) {
            runCatching { File(tempPath).delete() }
        }
    }

    val handleDetailGalleryUri: (Uri?) -> Unit = { uri ->
        if (uri != null) {
            isUploadingPhoto = true
            scope.launch {
                val imported = withContext(Dispatchers.IO) {
                    PhotoStorageManager.importAndOptimizePhoto(context, uri)
                }
                imported.fold(
                    onSuccess = { uploadImportedPath(it) },
                    onFailure = { err ->
                        isUploadingPhoto = false
                        photoUploadNotice = "Fotoğraf okunamadı: ${err.message ?: "hata"}"
                    }
                )
            }
        }
    }

    val detailPhotoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
        onResult = handleDetailGalleryUri
    )

    val detailLegacyGalleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent(),
        onResult = handleDetailGalleryUri
    )

    val launchDetailGallery: () -> Unit = {
        runCatching {
            detailPhotoPickerLauncher.launch(
                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
            )
        }.onFailure {
            runCatching { detailLegacyGalleryLauncher.launch("image/*") }
                .onFailure { photoUploadNotice = "Galeri açılamadı." }
        }
    }

    val launchDetailCamera: () -> Unit = {
        if (!context.packageManager.hasSystemFeature(PackageManager.FEATURE_CAMERA_ANY)) {
            photoUploadNotice = "Cihazda kamera bulunamadı. Galeriden seçebilirsiniz."
        } else {
            PhotoStorageManager.createTempCameraFile(context).fold(
                onSuccess = { (file, uri) ->
                    pendingDetailCameraPath = file.absolutePath
                    runCatching { detailTakePictureLauncher.launch(uri) }.onFailure {
                        pendingDetailCameraPath = ""
                        PhotoStorageManager.clearPendingCameraPath(context)
                        runCatching { file.delete() }
                        photoUploadNotice = "Kamera açılamadı. Galeriden fotoğraf seçebilirsiniz."
                    }
                },
                onFailure = { photoUploadNotice = "Kamera dosyası oluşturulamadı." }
            )
        }
    }

    val detailCameraPermLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            launchDetailCamera()
        } else {
            photoUploadNotice = "Kamera izni reddedildi. Galeriden fotoğraf ekleyebilirsiniz."
        }
    }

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
            text = { Text("Bu ilanı ve bağlı sahiplik taleplerini kalıcı olarak silmek istediğinize emin misiniz?") },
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
                            runCatching {
                                context.startActivity(Intent.createChooser(intent, "İlanı Paylaş"))
                            }
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Share,
                            contentDescription = "Paylaş",
                            tint = Color.White
                        )
                    }
                    if (isOwner) {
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
            // Görsel Hero Kartı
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

            // İlan sahibi için doğrudan fotoğraf ekleme / güncelleme çubuğu
            if (isOwner && !item.pendingSync) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, MaunBorder)
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (isUploadingPhoto) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                CircularProgressIndicator(
                                    color = MaunCrimson,
                                    strokeWidth = 2.dp,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Fotoğraf Supabase Storage'a yükleniyor...",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaunTextDark
                                )
                            }
                        } else {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Button(
                                    onClick = {
                                        val granted = ContextCompat.checkSelfPermission(
                                            context,
                                            Manifest.permission.CAMERA
                                        ) == PackageManager.PERMISSION_GRANTED
                                        if (granted) launchDetailCamera()
                                        else detailCameraPermLauncher.launch(Manifest.permission.CAMERA)
                                    },
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(40.dp),
                                    shape = RoundedCornerShape(10.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = MaunCrimson)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.CameraAlt,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = if (photoBitmap == null) "Kamerayla Ekle" else "Fotoğrafı Yenile",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1
                                    )
                                }
                                OutlinedButton(
                                    onClick = launchDetailGallery,
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(40.dp),
                                    shape = RoundedCornerShape(10.dp),
                                    border = BorderStroke(1.dp, MaunCrimson)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.PhotoLibrary,
                                        contentDescription = null,
                                        tint = MaunCrimson,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "Galeriden Ekle",
                                        color = MaunCrimson,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                        if (photoUploadNotice != null) {
                            Text(
                                text = photoUploadNotice!!,
                                color = MaunCrimson,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }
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
                        imageVector = Icons.Rounded.Person,
                        contentDescription = null,
                        tint = MaunCrimson,
                        modifier = Modifier.size(17.dp)
                    )
                    Spacer(modifier = Modifier.width(7.dp))
                    Text(
                        text = if (isOwner) {
                            "İlan Sahibi: Siz (${item.ownerName.ifBlank { currentUser.fullName }})"
                        } else {
                            "İlan Sahibi: ${item.ownerName.ifBlank { "MAUN Kullanıcısı" }}"
                        },
                        fontSize = 13.sp,
                        color = MaunTextDark,
                        fontWeight = FontWeight.Medium
                    )
                }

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

            if (item.pendingSync) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFFEF3C7))
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CloudUpload,
                            contentDescription = null,
                            tint = Color(0xFFB45309)
                        )
                        Text(
                            text = "Bu ilan çevrimdışı kaydedildi. İnternet bağlantısı kurulduğunda fotoğrafıyla birlikte bulut veritabanına aktarılacak.",
                            fontSize = 12.sp,
                            color = Color(0xFF92400E),
                            fontWeight = FontWeight.Medium,
                            lineHeight = 17.sp
                        )
                    }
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

            when {
                item.status == ItemStatus.DELIVERED -> {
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
                                    text = "Sahiplik doğrulaması onaylandı ve ilan kapatıldı.",
                                    fontSize = 13.sp,
                                    color = MaunTextDark
                                )
                            }
                        }
                    }
                }

                isOwner -> {
                    OwnerClaimManagementCard(
                        item = item,
                        claims = claimsForItem,
                        onApproveClaim = onApproveClaim,
                        onRejectClaim = onRejectClaim,
                        onMarkDelivered = { onMarkDelivered(item.id) }
                    )
                }

                myLatestClaim != null && myLatestClaim.status != ClaimStatus.REJECTED -> {
                    ClaimStatusSummaryCard(claim = myLatestClaim)
                }

                else -> {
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
                                    text = "Sahiplik Doğrulama Talebi",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp,
                                    color = MaunTextDark
                                )
                            }

                            if (myLatestClaim?.status == ClaimStatus.REJECTED) {
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = MaunRoseSoft,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = "Önceki talebiniz ilan sahibi tarafından reddedildi. Bilgilerinizi gözden geçirip yeni talep gönderebilirsiniz.",
                                        color = MaunCrimsonDark,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Medium,
                                        modifier = Modifier.padding(10.dp)
                                    )
                                }
                            }

                            Text(
                                text = item.verificationQuestion,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = MaunTextDark,
                                lineHeight = 20.sp
                            )

                            Text(
                                text = "Yanıtınız yalnızca ilan sahibine iletilir; kişisel telefon numaranız herkese açık paylaşılmaz.",
                                fontSize = 12.sp,
                                color = MaunTextMuted,
                                lineHeight = 17.sp
                            )

                            OutlinedTextField(
                                value = userAnswer,
                                onValueChange = {
                                    userAnswer = it
                                    claimError = null
                                },
                                label = { Text("Doğrulama Yanıtınız *") },
                                placeholder = { Text("Soruya ait yanıtınızı yazın") },
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedContainerColor = Color(0xFFFAFAFA),
                                    unfocusedContainerColor = Color(0xFFFAFAFA)
                                ),
                                modifier = Modifier.fillMaxWidth()
                            )

                            OutlinedTextField(
                                value = contactNote,
                                onValueChange = { contactNote = it },
                                label = { Text("Teslim / Buluşma Notu (Opsiyonel)") },
                                placeholder = { Text("Örn: Kütüphane giriş danışmasından alabilirim") },
                                maxLines = 3,
                                shape = RoundedCornerShape(12.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedContainerColor = Color(0xFFFAFAFA),
                                    unfocusedContainerColor = Color(0xFFFAFAFA)
                                ),
                                modifier = Modifier.fillMaxWidth()
                            )

                            if (claimError != null) {
                                Text(
                                    text = claimError!!,
                                    color = MaunCrimson,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }

                            Button(
                                enabled = !isSubmittingClaim && !item.pendingSync,
                                onClick = {
                                    val cleanAnswer = userAnswer.trim()
                                    if (cleanAnswer.isEmpty()) {
                                        claimError = "Lütfen doğrulama sorusunun yanıtını yazın."
                                    } else {
                                        isSubmittingClaim = true
                                        claimError = null
                                        scope.launch {
                                            val err = onSubmitClaim(cleanAnswer, contactNote.trim())
                                            isSubmittingClaim = false
                                            if (err != null) {
                                                claimError = err
                                            } else {
                                                userAnswer = ""
                                                contactNote = ""
                                                claimError = null
                                            }
                                        }
                                    }
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = MaunCrimson)
                            ) {
                                if (isSubmittingClaim) {
                                    CircularProgressIndicator(
                                        color = Color.White,
                                        strokeWidth = 2.dp,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "Gönderiliyor...",
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                } else {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.Send,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "Sahiplik Talebi Gönder",
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun OwnerClaimManagementCard(
    item: LostItem,
    claims: List<ItemClaim>,
    onApproveClaim: (ItemClaim) -> Unit,
    onRejectClaim: (ItemClaim) -> Unit,
    onMarkDelivered: () -> Unit
) {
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
                    tint = MaunCrimson
                )
                Text(
                    text = "İlan Yönetimi ve Gelen Talepler (${claims.size})",
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = MaunTextDark
                )
            }

            Text(
                text = "Doğrulama Sorunuz: ${item.verificationQuestion}",
                fontSize = 13.sp,
                color = MaunTextMuted
            )

            if (claims.isEmpty()) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaunBackground,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Bu ilan için henüz gelen bir sahiplik talebi yok. Bir öğrenci talep gönderdiğinde burada onaylayabilir veya reddedebilirsiniz.",
                        fontSize = 13.sp,
                        color = MaunTextMuted,
                        modifier = Modifier.padding(12.dp),
                        lineHeight = 18.sp
                    )
                }
            } else {
                claims.forEach { claim ->
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaunBackground,
                        border = BorderStroke(1.dp, MaunBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "${claim.claimantName} (${claim.claimantRole})",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaunTextDark
                                )
                                ClaimStatusBadge(status = claim.status)
                            }
                            Text(
                                text = "Verilen Yanıt: \"${claim.answerText}\"",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = MaunTextDark
                            )
                            if (claim.contactNote.isNotBlank()) {
                                Text(
                                    text = "Not: ${claim.contactNote}",
                                    fontSize = 12.sp,
                                    color = MaunTextMuted
                                )
                            }

                            if (claim.status == ClaimStatus.PENDING) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    OutlinedButton(
                                        onClick = { onRejectClaim(claim) },
                                        modifier = Modifier.weight(1f),
                                        shape = RoundedCornerShape(10.dp),
                                        border = BorderStroke(1.dp, MaunCrimson)
                                    ) {
                                        Text("Reddet", color = MaunCrimson, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                    }
                                    Button(
                                        onClick = { onApproveClaim(claim) },
                                        modifier = Modifier.weight(1.3f),
                                        shape = RoundedCornerShape(10.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = StatusSecurityText)
                                    ) {
                                        Text("Onayla & Teslim Et", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            HorizontalDivider(color = MaunBorder)

            OutlinedButton(
                onClick = onMarkDelivered,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(44.dp),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, StatusSecurityText)
            ) {
                Icon(
                    imageVector = Icons.Rounded.CheckCircle,
                    contentDescription = null,
                    tint = StatusSecurityText,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Eşyayı Teslim Edildi Olarak İşaretle",
                    color = StatusSecurityText,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun ClaimStatusSummaryCard(claim: ItemClaim) {
    val isApproved = claim.status == ClaimStatus.APPROVED
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isApproved) StatusSecurityBg else StatusFoundBg
        )
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(
                imageVector = if (isApproved) Icons.Rounded.CheckCircle else Icons.Rounded.HourglassTop,
                contentDescription = null,
                tint = if (isApproved) StatusSecurityText else StatusFoundText,
                modifier = Modifier.size(28.dp)
            )
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = if (isApproved) "Sahiplik Talebiniz Onaylandı" else "Sahiplik Talebiniz İnceleniyor",
                    fontWeight = FontWeight.Bold,
                    color = if (isApproved) StatusSecurityText else StatusFoundText,
                    fontSize = 15.sp
                )
                Text(
                    text = if (isApproved) {
                        "İlan sahibi doğrulama yanıtınızı onayladı. Eşyayı belirtilen konum veya danışma biriminden teslim alabilirsiniz."
                    } else {
                        "Gönderdiğiniz yanıt (\"${claim.answerText}\") ilan sahibine iletildi. Onaylandığında durumunuz Profil → Sahiplik Talepleri bölümünde güncellenir."
                    },
                    fontSize = 13.sp,
                    color = MaunTextDark,
                    lineHeight = 18.sp
                )
            }
        }
    }
}
