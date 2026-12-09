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
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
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
import androidx.compose.material.icons.rounded.Schedule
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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.ContextCompat
import com.brakenus.maunkayipesya.data.PhotoStorageManager
import com.brakenus.maunkayipesya.data.UserProfile
import com.brakenus.maunkayipesya.data.rememberSavedItemPhoto
import com.brakenus.maunkayipesya.model.ClaimStatus
import com.brakenus.maunkayipesya.model.ItemClaim
import com.brakenus.maunkayipesya.model.ItemStatus
import com.brakenus.maunkayipesya.model.LostItem
import com.brakenus.maunkayipesya.ui.claims.ClaimStatusBadge
import com.brakenus.maunkayipesya.ui.components.OwnerBadge
import com.brakenus.maunkayipesya.ui.components.StatusBadge
import com.brakenus.maunkayipesya.ui.components.categoryIcon
import com.brakenus.maunkayipesya.ui.theme.LatoFontFamily
import com.brakenus.maunkayipesya.ui.theme.MaunBackground
import com.brakenus.maunkayipesya.ui.theme.MaunError
import com.brakenus.maunkayipesya.ui.theme.MaunErrorContainer
import com.brakenus.maunkayipesya.ui.theme.MaunOnErrorContainer
import com.brakenus.maunkayipesya.ui.theme.MaunOnSecondaryContainer
import com.brakenus.maunkayipesya.ui.theme.MaunOnTertiaryContainer
import com.brakenus.maunkayipesya.ui.theme.MaunOutlineVariant
import com.brakenus.maunkayipesya.ui.theme.MaunPrimary
import com.brakenus.maunkayipesya.ui.theme.MaunPrimaryContainer
import com.brakenus.maunkayipesya.ui.theme.MaunRoseSoft
import com.brakenus.maunkayipesya.ui.theme.MaunSecondary
import com.brakenus.maunkayipesya.ui.theme.MaunSecondaryContainer
import com.brakenus.maunkayipesya.ui.theme.MaunSurface
import com.brakenus.maunkayipesya.ui.theme.MaunSurfaceContainer
import com.brakenus.maunkayipesya.ui.theme.MaunSurfaceLow
import com.brakenus.maunkayipesya.ui.theme.MaunTertiaryContainer
import com.brakenus.maunkayipesya.ui.theme.MaunTextDark
import com.brakenus.maunkayipesya.ui.theme.MaunTextMuted
import com.brakenus.maunkayipesya.ui.theme.SoraFontFamily
import com.brakenus.maunkayipesya.ui.theme.SplineMonoFontFamily
import com.brakenus.maunkayipesya.ui.theme.StatusAmber
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

private val DetailCardShape = RoundedCornerShape(12.dp)
private val HeroPhotoShape = RoundedCornerShape(16.dp)
private val PillShape = RoundedCornerShape(999.dp)
private val HeaderBottomShape = RoundedCornerShape(bottomStart = 22.dp, bottomEnd = 22.dp)
private val BottomBarTopShape = RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp)

@OptIn(ExperimentalLayoutApi::class)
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
    val scrollState = rememberScrollState()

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

    val canSubmitClaim = item.status != ItemStatus.DELIVERED &&
        !isOwner &&
        (myLatestClaim == null || myLatestClaim.status == ClaimStatus.REJECTED)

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

    val requestDetailCamera: () -> Unit = {
        val granted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.CAMERA
        ) == PackageManager.PERMISSION_GRANTED
        if (granted) launchDetailCamera()
        else detailCameraPermLauncher.launch(Manifest.permission.CAMERA)
    }

    val submitClaimAction: () -> Unit = {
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
    }

    if (showFullPhotoDialog && photoBitmap != null) {
        Dialog(
            onDismissRequest = { showFullPhotoDialog = false },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.94f))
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
                        .statusBarsPadding()
                        .padding(16.dp),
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
                Surface(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .navigationBarsPadding()
                        .padding(16.dp),
                    shape = PillShape,
                    color = Color.Black.copy(alpha = 0.65f)
                ) {
                    Text(
                        text = item.title,
                        fontFamily = SoraFontFamily,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)
                    )
                }
            }
        }
    }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            containerColor = MaunSurface,
            shape = RoundedCornerShape(18.dp),
            title = {
                Text(
                    text = "İlanı Sil",
                    fontFamily = SoraFontFamily,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaunTextDark
                )
            },
            text = {
                Text(
                    text = "Bu ilanı ve bağlı sahiplik taleplerini kalıcı olarak silmek istediğine emin misin?",
                    fontFamily = LatoFontFamily,
                    fontSize = 14.sp,
                    lineHeight = 20.sp,
                    color = MaunTextMuted
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showDeleteDialog = false
                        onDelete(item.id)
                    },
                    shape = PillShape,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaunError,
                        contentColor = Color.White
                    )
                ) {
                    Text(
                        text = "İlanı Sil",
                        fontFamily = LatoFontFamily,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) {
                    Text(
                        text = "Vazgeç",
                        fontFamily = LatoFontFamily,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaunTextMuted
                    )
                }
            }
        )
    }

    val hasStickyBottomBar = canSubmitClaim || isOwner

    Scaffold(
        containerColor = MaunBackground,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = HeaderBottomShape,
                color = MaunPrimaryContainer,
                shadowElevation = 0.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .clickable(onClick = onBack),
                        shape = CircleShape,
                        color = MaunPrimary
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = "Geri",
                                tint = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    Text(
                        text = "İlan Detayı",
                        fontFamily = SoraFontFamily,
                        fontSize = 18.sp,
                        lineHeight = 24.sp,
                        letterSpacing = (-0.2).sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )

                    StatusBadge(status = item.status)

                    Surface(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .clickable {
                                val shareText =
                                    "MAUN Kayıp Eşya • ${item.status.label}: ${item.title} (${item.locationDetail})"
                                val intent = Intent(Intent.ACTION_SEND).apply {
                                    type = "text/plain"
                                    putExtra(Intent.EXTRA_TEXT, shareText)
                                }
                                runCatching {
                                    context.startActivity(
                                        Intent.createChooser(intent, "İlanı Paylaş")
                                    )
                                }
                            },
                        shape = CircleShape,
                        color = MaunPrimary
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.Share,
                                contentDescription = "Paylaş",
                                tint = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        },
        bottomBar = {
            if (hasStickyBottomBar) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .imePadding(),
                    shape = BottomBarTopShape,
                    color = MaunSurface,
                    border = BorderStroke(1.dp, MaunOutlineVariant),
                    shadowElevation = 4.dp
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .navigationBarsPadding()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        when {
                            canSubmitClaim -> {
                                if (claimError != null) {
                                    Text(
                                        text = claimError!!,
                                        color = MaunError,
                                        fontFamily = LatoFontFamily,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Button(
                                    enabled = !isSubmittingClaim && !item.pendingSync,
                                    onClick = submitClaimAction,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp),
                                    shape = PillShape,
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = MaunPrimaryContainer,
                                        contentColor = Color.White
                                    )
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
                                            fontFamily = LatoFontFamily,
                                            fontSize = 14.sp,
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
                                            fontFamily = LatoFontFamily,
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }

                            isOwner && item.status != ItemStatus.DELIVERED -> {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    OutlinedButton(
                                        onClick = { showDeleteDialog = true },
                                        modifier = Modifier
                                            .weight(0.85f)
                                            .height(46.dp),
                                        shape = PillShape,
                                        border = BorderStroke(1.dp, MaunError),
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.DeleteOutline,
                                            contentDescription = null,
                                            tint = MaunError,
                                            modifier = Modifier.size(17.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = "İlanı Sil",
                                            color = MaunError,
                                            fontFamily = LatoFontFamily,
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1
                                        )
                                    }

                                    Button(
                                        onClick = { onMarkDelivered(item.id) },
                                        modifier = Modifier
                                            .weight(1.45f)
                                            .height(46.dp),
                                        shape = PillShape,
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = MaunSecondary,
                                            contentColor = Color.White
                                        ),
                                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.CheckCircle,
                                            contentDescription = null,
                                            modifier = Modifier.size(17.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = "Teslim Edildi İşaretle",
                                            fontFamily = LatoFontFamily,
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }

                            isOwner -> {
                                OutlinedButton(
                                    onClick = { showDeleteDialog = true },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(46.dp),
                                    shape = PillShape,
                                    border = BorderStroke(1.dp, MaunError)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.DeleteOutline,
                                        contentDescription = null,
                                        tint = MaunError,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "İlanı Sil",
                                        color = MaunError,
                                        fontFamily = LatoFontFamily,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(scrollState)
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // 1. Photo Hero Card or Owner Dashed Upload Card
            if (photoBitmap != null) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(224.dp)
                        .clip(HeroPhotoShape)
                        .clickable { showFullPhotoDialog = true },
                    shape = HeroPhotoShape,
                    color = MaunSurfaceLow,
                    border = BorderStroke(1.dp, MaunOutlineVariant),
                    shadowElevation = 0.dp
                ) {
                    Box(modifier = Modifier.fillMaxSize()) {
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
                                            Color.Black.copy(alpha = 0.22f),
                                            Color.Transparent,
                                            Color.Black.copy(alpha = 0.56f)
                                        )
                                    )
                                )
                        )

                        if (isOwner) {
                            OwnerBadge(
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(12.dp)
                            )
                        }

                        Surface(
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .padding(12.dp),
                            shape = PillShape,
                            color = Color.Black.copy(alpha = 0.6f)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.ZoomIn,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = "Büyütmek için dokun",
                                    color = Color.White,
                                    fontFamily = LatoFontFamily,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        Surface(
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .padding(12.dp),
                            shape = PillShape,
                            color = MaunSurface.copy(alpha = 0.94f)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = categoryIcon(item.category),
                                    contentDescription = null,
                                    tint = MaunPrimaryContainer,
                                    modifier = Modifier.size(13.dp)
                                )
                                Text(
                                    text = item.category,
                                    color = MaunTextDark,
                                    fontFamily = LatoFontFamily,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }

                // Owner photo replacement controls when a photo already exists
                if (isOwner && !item.pendingSync) {
                    OwnerPhotoActionBar(
                        hasExistingPhoto = true,
                        isUploadingPhoto = isUploadingPhoto,
                        photoUploadNotice = photoUploadNotice,
                        onCameraClick = requestDetailCamera,
                        onGalleryClick = launchDetailGallery
                    )
                }
            } else if (isOwner && !item.pendingSync) {
                // Clean dashed upload card for owner when no photo is attached yet
                DashedPhotoUploadCard(
                    category = item.category,
                    isUploadingPhoto = isUploadingPhoto,
                    photoUploadNotice = photoUploadNotice,
                    onCameraClick = requestDetailCamera,
                    onGalleryClick = launchDetailGallery
                )
            } else {
                // Non-owner or pendingSync placeholder hero card
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(156.dp),
                    shape = HeroPhotoShape,
                    color = MaunSurfaceLow,
                    border = BorderStroke(1.dp, MaunOutlineVariant),
                    shadowElevation = 0.dp
                ) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        Column(
                            modifier = Modifier.align(Alignment.Center),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Surface(
                                modifier = Modifier.size(64.dp),
                                shape = CircleShape,
                                color = MaunRoseSoft,
                                border = BorderStroke(1.dp, MaunOutlineVariant)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = categoryIcon(item.category),
                                        contentDescription = item.category,
                                        tint = MaunPrimaryContainer,
                                        modifier = Modifier.size(32.dp)
                                    )
                                }
                            }
                            Text(
                                text = item.category,
                                fontFamily = LatoFontFamily,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaunTextMuted
                            )
                        }
                        if (isOwner) {
                            OwnerBadge(
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(12.dp)
                            )
                        }
                    }
                }
            }

            // 2. Compact Metadata Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = DetailCardShape,
                colors = CardDefaults.cardColors(containerColor = MaunSurface),
                border = BorderStroke(1.dp, MaunOutlineVariant),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = item.title,
                        fontFamily = SoraFontFamily,
                        fontSize = 18.sp,
                        lineHeight = 24.sp,
                        letterSpacing = (-0.2).sp,
                        fontWeight = FontWeight.Bold,
                        color = MaunTextDark
                    )

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        StatusBadge(status = item.status)
                        if (isOwner) {
                            OwnerBadge()
                        }
                        Surface(
                            shape = PillShape,
                            color = MaunSurfaceLow,
                            border = BorderStroke(1.dp, MaunOutlineVariant)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = categoryIcon(item.category),
                                    contentDescription = null,
                                    tint = MaunPrimaryContainer,
                                    modifier = Modifier.size(12.dp)
                                )
                                Text(
                                    text = item.category,
                                    fontFamily = LatoFontFamily,
                                    fontSize = 11.sp,
                                    lineHeight = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaunTextDark
                                )
                            }
                        }
                    }

                    HorizontalDivider(color = MaunOutlineVariant)

                    MetadataRow(
                        icon = Icons.Rounded.LocationOn,
                        label = "${item.locationScope.label} • ${item.locationDetail}",
                        isMono = false
                    )
                    MetadataRow(
                        icon = Icons.Rounded.CalendarToday,
                        label = item.createdAt,
                        isMono = true
                    )
                    MetadataRow(
                        icon = Icons.Rounded.Person,
                        label = if (isOwner) {
                            "İlan Sahibi: Siz (${item.ownerName.ifBlank { currentUser.fullName }})"
                        } else {
                            "İlan Sahibi: ${item.ownerName.ifBlank { "MAUN Kullanıcısı" }}"
                        },
                        isMono = false
                    )

                    if (item.securityUnit.isNotBlank()) {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(10.dp),
                            color = MaunTertiaryContainer,
                            border = BorderStroke(1.dp, StatusAmber.copy(alpha = 0.35f))
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Surface(
                                    modifier = Modifier.size(34.dp),
                                    shape = RoundedCornerShape(8.dp),
                                    color = MaunSurface.copy(alpha = 0.7f)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Rounded.Security,
                                            contentDescription = null,
                                            tint = MaunOnTertiaryContainer,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(
                                        text = "Güvenlik / Danışma Biriminde",
                                        fontFamily = SoraFontFamily,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 13.sp,
                                        color = MaunOnTertiaryContainer
                                    )
                                    Text(
                                        text = item.securityUnit,
                                        fontFamily = LatoFontFamily,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaunTextDark
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 3. Pending Sync Banner (Offline queued item)
            if (item.pendingSync) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = DetailCardShape,
                    color = MaunTertiaryContainer,
                    border = BorderStroke(1.dp, StatusAmber.copy(alpha = 0.35f))
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CloudUpload,
                            contentDescription = null,
                            tint = MaunOnTertiaryContainer,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = "Bu ilan çevrimdışı kaydedildi. İnternet bağlantısı kurulduğunda fotoğrafıyla birlikte bulut veritabanına aktarılacak.",
                            fontFamily = LatoFontFamily,
                            fontSize = 12.sp,
                            color = MaunOnTertiaryContainer,
                            fontWeight = FontWeight.Bold,
                            lineHeight = 17.sp
                        )
                    }
                }
            }

            // 4. Description Card
            if (item.description.isNotBlank()) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = DetailCardShape,
                    colors = CardDefaults.cardColors(containerColor = MaunSurface),
                    border = BorderStroke(1.dp, MaunOutlineVariant),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "Açıklama",
                            fontFamily = SoraFontFamily,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaunTextDark
                        )
                        Text(
                            text = item.description,
                            fontFamily = LatoFontFamily,
                            fontSize = 14.sp,
                            color = MaunTextDark,
                            lineHeight = 20.sp
                        )
                    }
                }
            }

            // 5. Security Verification Question Card (Emerald Accent)
            if (item.verificationQuestion.isNotBlank()) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = DetailCardShape,
                    color = MaunSecondaryContainer.copy(alpha = 0.25f),
                    border = BorderStroke(1.dp, MaunSecondary.copy(alpha = 0.35f))
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Surface(
                                modifier = Modifier.size(28.dp),
                                shape = CircleShape,
                                color = MaunSecondaryContainer
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Rounded.VerifiedUser,
                                        contentDescription = null,
                                        tint = MaunSecondary,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                            Text(
                                text = if (isOwner) "Doğrulama Sorunuz" else "Güvenlik Doğrulama Sorusu",
                                fontFamily = SoraFontFamily,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = MaunOnSecondaryContainer
                            )
                        }
                        Text(
                            text = item.verificationQuestion,
                            fontFamily = LatoFontFamily,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaunTextDark,
                            lineHeight = 20.sp
                        )
                    }
                }
            }

            // 6. Status / Claim / Owner Management Section
            when {
                item.status == ItemStatus.DELIVERED -> {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = DetailCardShape,
                        color = MaunSecondaryContainer,
                        border = BorderStroke(1.dp, MaunSecondary.copy(alpha = 0.35f))
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = null,
                                tint = MaunOnSecondaryContainer,
                                modifier = Modifier.size(28.dp)
                            )
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = "Eşya Teslim Edildi",
                                    fontFamily = SoraFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    color = MaunOnSecondaryContainer,
                                    fontSize = 15.sp
                                )
                                Text(
                                    text = "Sahiplik doğrulaması onaylandı ve ilan kapatıldı.",
                                    fontFamily = LatoFontFamily,
                                    fontSize = 13.sp,
                                    color = MaunOnSecondaryContainer.copy(alpha = 0.9f)
                                )
                            }
                        }
                    }
                }

                isOwner -> {
                    OwnerClaimManagementCard(
                        claims = claimsForItem,
                        onApproveClaim = onApproveClaim,
                        onRejectClaim = onRejectClaim
                    )
                }

                myLatestClaim != null && myLatestClaim.status != ClaimStatus.REJECTED -> {
                    ClaimStatusSummaryCard(claim = myLatestClaim)
                }

                else -> {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = DetailCardShape,
                        colors = CardDefaults.cardColors(containerColor = MaunSurface),
                        border = BorderStroke(1.dp, MaunOutlineVariant),
                        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = "Sahiplik Talebi Gönder",
                                fontFamily = SoraFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                color = MaunTextDark
                            )

                            if (myLatestClaim?.status == ClaimStatus.REJECTED) {
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = MaunErrorContainer,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = "Önceki talebin ilan sahibi tarafından reddedildi. Bilgilerini gözden geçirip yeni talep gönderebilirsin.",
                                        color = MaunOnErrorContainer,
                                        fontFamily = LatoFontFamily,
                                        fontSize = 12.sp,
                                        lineHeight = 16.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(10.dp)
                                    )
                                }
                            }

                            Text(
                                text = "Yanıtın yalnızca ilan sahibine iletilir; kişisel iletişim bilgilerin herkese açık paylaşılmaz.",
                                fontFamily = LatoFontFamily,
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
                                label = {
                                    Text(
                                        text = "Doğrulama Yanıtın *",
                                        fontFamily = LatoFontFamily,
                                        fontSize = 12.sp
                                    )
                                },
                                placeholder = {
                                    Text(
                                        text = "Soruya ait yanıtını yaz",
                                        fontFamily = LatoFontFamily,
                                        fontSize = 13.sp,
                                        color = MaunTextMuted
                                    )
                                },
                                textStyle = TextStyle(
                                    fontFamily = LatoFontFamily,
                                    fontSize = 14.sp,
                                    color = MaunTextDark
                                ),
                                singleLine = true,
                                shape = DetailCardShape,
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedContainerColor = MaunSurfaceLow,
                                    unfocusedContainerColor = MaunSurfaceLow,
                                    focusedBorderColor = MaunPrimaryContainer,
                                    unfocusedBorderColor = MaunOutlineVariant,
                                    focusedLabelColor = MaunPrimaryContainer,
                                    unfocusedLabelColor = MaunTextMuted
                                ),
                                modifier = Modifier.fillMaxWidth()
                            )

                            OutlinedTextField(
                                value = contactNote,
                                onValueChange = { contactNote = it },
                                label = {
                                    Text(
                                        text = "Teslim / Buluşma Notu (Opsiyonel)",
                                        fontFamily = LatoFontFamily,
                                        fontSize = 12.sp
                                    )
                                },
                                placeholder = {
                                    Text(
                                        text = "Örn: Kütüphane giriş danışmasından alabilirim",
                                        fontFamily = LatoFontFamily,
                                        fontSize = 13.sp,
                                        color = MaunTextMuted
                                    )
                                },
                                textStyle = TextStyle(
                                    fontFamily = LatoFontFamily,
                                    fontSize = 14.sp,
                                    color = MaunTextDark
                                ),
                                maxLines = 3,
                                shape = DetailCardShape,
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedContainerColor = MaunSurfaceLow,
                                    unfocusedContainerColor = MaunSurfaceLow,
                                    focusedBorderColor = MaunPrimaryContainer,
                                    unfocusedBorderColor = MaunOutlineVariant,
                                    focusedLabelColor = MaunPrimaryContainer,
                                    unfocusedLabelColor = MaunTextMuted
                                ),
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            }

            if (!hasStickyBottomBar) {
                Spacer(
                    modifier = Modifier
                        .navigationBarsPadding()
                        .height(12.dp)
                )
            } else {
                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }
}

@Composable
private fun MetadataRow(
    icon: ImageVector,
    label: String,
    isMono: Boolean
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Surface(
            modifier = Modifier.size(30.dp),
            shape = RoundedCornerShape(8.dp),
            color = MaunSurfaceLow
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaunPrimaryContainer,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
        Text(
            text = label,
            fontFamily = if (isMono) SplineMonoFontFamily else LatoFontFamily,
            fontSize = if (isMono) 12.sp else 13.sp,
            lineHeight = 18.sp,
            fontWeight = if (isMono) FontWeight.Medium else FontWeight.Bold,
            color = MaunTextDark
        )
    }
}

@Composable
private fun DashedPhotoUploadCard(
    category: String,
    isUploadingPhoto: Boolean,
    photoUploadNotice: String?,
    onCameraClick: () -> Unit,
    onGalleryClick: () -> Unit
) {
    val dashColor = MaunOutlineVariant
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(HeroPhotoShape)
            .background(MaunSurface)
            .drawBehind {
                val strokeWidth = 1.5.dp.toPx()
                val radius = 16.dp.toPx()
                drawRoundRect(
                    color = dashColor,
                    cornerRadius = CornerRadius(radius, radius),
                    style = Stroke(
                        width = strokeWidth,
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(16f, 12f), 0f)
                    )
                )
            }
            .padding(16.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Surface(
                modifier = Modifier.size(52.dp),
                shape = CircleShape,
                color = MaunSurfaceLow,
                border = BorderStroke(1.dp, MaunOutlineVariant)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = categoryIcon(category),
                        contentDescription = category,
                        tint = MaunPrimaryContainer,
                        modifier = Modifier.size(26.dp)
                    )
                }
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = "İlan Fotoğrafı Ekle",
                    fontFamily = SoraFontFamily,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaunTextDark
                )
                Text(
                    text = "Fotoğraflı ilanlar kampüste çok daha hızlı eşleşir.",
                    fontFamily = LatoFontFamily,
                    fontSize = 12.sp,
                    color = MaunTextMuted,
                    textAlign = TextAlign.Center
                )
            }

            PhotoUploadButtonsRow(
                hasExistingPhoto = false,
                isUploadingPhoto = isUploadingPhoto,
                onCameraClick = onCameraClick,
                onGalleryClick = onGalleryClick
            )

            if (photoUploadNotice != null) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaunErrorContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = photoUploadNotice,
                        color = MaunOnErrorContainer,
                        fontFamily = LatoFontFamily,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun OwnerPhotoActionBar(
    hasExistingPhoto: Boolean,
    isUploadingPhoto: Boolean,
    photoUploadNotice: String?,
    onCameraClick: () -> Unit,
    onGalleryClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = DetailCardShape,
        colors = CardDefaults.cardColors(containerColor = MaunSurface),
        border = BorderStroke(1.dp, MaunOutlineVariant),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            PhotoUploadButtonsRow(
                hasExistingPhoto = hasExistingPhoto,
                isUploadingPhoto = isUploadingPhoto,
                onCameraClick = onCameraClick,
                onGalleryClick = onGalleryClick
            )
            if (photoUploadNotice != null) {
                Text(
                    text = photoUploadNotice,
                    color = MaunError,
                    fontFamily = LatoFontFamily,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun PhotoUploadButtonsRow(
    hasExistingPhoto: Boolean,
    isUploadingPhoto: Boolean,
    onCameraClick: () -> Unit,
    onGalleryClick: () -> Unit
) {
    if (isUploadingPhoto) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 6.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            CircularProgressIndicator(
                color = MaunPrimaryContainer,
                strokeWidth = 2.dp,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "Fotoğraf Supabase Storage'a yükleniyor...",
                fontFamily = LatoFontFamily,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = MaunTextDark
            )
        }
    } else {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                onClick = onCameraClick,
                modifier = Modifier
                    .weight(1f)
                    .height(40.dp),
                shape = PillShape,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaunPrimaryContainer,
                    contentColor = Color.White
                ),
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.CameraAlt,
                    contentDescription = null,
                    modifier = Modifier.size(15.dp)
                )
                Spacer(modifier = Modifier.width(5.dp))
                Text(
                    text = if (hasExistingPhoto) "Fotoğrafı Yenile" else "Kamerayla Ekle",
                    fontFamily = LatoFontFamily,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            OutlinedButton(
                onClick = onGalleryClick,
                modifier = Modifier
                    .weight(1f)
                    .height(40.dp),
                shape = PillShape,
                border = BorderStroke(1.dp, MaunPrimaryContainer),
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.PhotoLibrary,
                    contentDescription = null,
                    tint = MaunPrimaryContainer,
                    modifier = Modifier.size(15.dp)
                )
                Spacer(modifier = Modifier.width(5.dp))
                Text(
                    text = "Galeriden Ekle",
                    color = MaunPrimaryContainer,
                    fontFamily = LatoFontFamily,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun OwnerClaimManagementCard(
    claims: List<ItemClaim>,
    onApproveClaim: (ItemClaim) -> Unit,
    onRejectClaim: (ItemClaim) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = DetailCardShape,
        colors = CardDefaults.cardColors(containerColor = MaunSurface),
        border = BorderStroke(1.dp, MaunOutlineVariant),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Gelen Sahiplik Talepleri",
                    fontFamily = SoraFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = MaunTextDark
                )
                Surface(
                    shape = PillShape,
                    color = MaunSurfaceContainer,
                    border = BorderStroke(1.dp, MaunOutlineVariant)
                ) {
                    Text(
                        text = "${claims.size}",
                        fontFamily = SplineMonoFontFamily,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        color = MaunPrimary,
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 2.dp)
                    )
                }
            }

            if (claims.isEmpty()) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaunSurfaceLow,
                    border = BorderStroke(1.dp, MaunOutlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Bu ilan için henüz gelen bir sahiplik talebi yok. Bir öğrenci talep gönderdiğinde burada onaylayabilir veya reddedebilirsin.",
                        fontFamily = LatoFontFamily,
                        fontSize = 13.sp,
                        color = MaunTextMuted,
                        modifier = Modifier.padding(12.dp),
                        lineHeight = 18.sp
                    )
                }
            } else {
                claims.forEach { claim ->
                    Surface(
                        shape = DetailCardShape,
                        color = MaunSurfaceLow,
                        border = BorderStroke(1.dp, MaunOutlineVariant),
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
                                    fontFamily = LatoFontFamily,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaunTextDark,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier
                                        .weight(1f)
                                        .padding(end = 8.dp)
                                )
                                ClaimStatusBadge(status = claim.status)
                            }

                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = MaunSurface,
                                border = BorderStroke(1.dp, MaunOutlineVariant),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(10.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = "Verilen Yanıt: \"${claim.answerText}\"",
                                        fontFamily = LatoFontFamily,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaunTextDark
                                    )
                                    if (claim.contactNote.isNotBlank()) {
                                        Text(
                                            text = "Not: ${claim.contactNote}",
                                            fontFamily = LatoFontFamily,
                                            fontSize = 12.sp,
                                            color = MaunTextMuted
                                        )
                                    }
                                }
                            }

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Schedule,
                                    contentDescription = null,
                                    tint = MaunTextMuted,
                                    modifier = Modifier.size(12.dp)
                                )
                                Text(
                                    text = claim.createdAt,
                                    fontFamily = SplineMonoFontFamily,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Medium,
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
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(40.dp),
                                        shape = PillShape,
                                        border = BorderStroke(1.dp, MaunError),
                                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Close,
                                            contentDescription = null,
                                            tint = MaunError,
                                            modifier = Modifier.size(15.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = "Reddet",
                                            color = MaunError,
                                            fontFamily = LatoFontFamily,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1
                                        )
                                    }
                                    Button(
                                        onClick = { onApproveClaim(claim) },
                                        modifier = Modifier
                                            .weight(1.4f)
                                            .height(40.dp),
                                        shape = PillShape,
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = MaunSecondary,
                                            contentColor = Color.White
                                        ),
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.CheckCircle,
                                            contentDescription = null,
                                            modifier = Modifier.size(15.dp)
                                        )
                                        Spacer(modifier = Modifier.width(5.dp))
                                        Text(
                                            text = "Onayla & Teslim Et",
                                            fontFamily = LatoFontFamily,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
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
}

@Composable
private fun ClaimStatusSummaryCard(claim: ItemClaim) {
    val isApproved = claim.status == ClaimStatus.APPROVED
    val containerColor = if (isApproved) MaunSecondaryContainer.copy(alpha = 0.45f) else MaunTertiaryContainer.copy(alpha = 0.55f)
    val accentColor = if (isApproved) MaunOnSecondaryContainer else MaunOnTertiaryContainer
    val borderColor = if (isApproved) MaunSecondary.copy(alpha = 0.35f) else StatusAmber.copy(alpha = 0.35f)

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = DetailCardShape,
        color = containerColor,
        border = BorderStroke(1.dp, borderColor)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = if (isApproved) Icons.Rounded.CheckCircle else Icons.Rounded.HourglassTop,
                        contentDescription = null,
                        tint = accentColor,
                        modifier = Modifier.size(22.dp)
                    )
                    Text(
                        text = if (isApproved) "Talebin Onaylandı" else "Talebin İnceleniyor",
                        fontFamily = SoraFontFamily,
                        fontWeight = FontWeight.Bold,
                        color = accentColor,
                        fontSize = 15.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                ClaimStatusBadge(status = claim.status)
            }

            Text(
                text = if (isApproved) {
                    "İlan sahibi doğrulama yanıtını onayladı. Eşyayı belirtilen konum veya danışma biriminden teslim alabilirsin."
                } else {
                    "Gönderdiğin yanıt (\"${claim.answerText}\") ilan sahibine iletildi. Onaylandığında durumun Profil → Sahiplik Talepleri bölümünde güncellenir."
                },
                fontFamily = LatoFontFamily,
                fontSize = 13.sp,
                color = MaunTextDark,
                lineHeight = 18.sp
            )

            Text(
                text = claim.createdAt,
                fontFamily = SplineMonoFontFamily,
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium,
                color = MaunTextMuted
            )
        }
    }
}
