package com.brakenus.maunkayipesya.ui.create

import android.Manifest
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
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.Apartment
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Handshake
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.PhotoCamera
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.PinDrop
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.core.content.ContextCompat
import com.brakenus.maunkayipesya.data.PhotoStorageManager
import com.brakenus.maunkayipesya.data.rememberSavedItemPhoto
import com.brakenus.maunkayipesya.model.ItemStatus
import com.brakenus.maunkayipesya.model.LocationScope
import com.brakenus.maunkayipesya.model.LostItem
import com.brakenus.maunkayipesya.model.MaunPresets
import com.brakenus.maunkayipesya.ui.components.StatusBadge
import com.brakenus.maunkayipesya.ui.components.categoryIcon
import com.brakenus.maunkayipesya.ui.theme.LatoFontFamily
import com.brakenus.maunkayipesya.ui.theme.MaunBackground
import com.brakenus.maunkayipesya.ui.theme.MaunErrorContainer
import com.brakenus.maunkayipesya.ui.theme.MaunOnErrorContainer
import com.brakenus.maunkayipesya.ui.theme.MaunOnSecondaryContainer
import com.brakenus.maunkayipesya.ui.theme.MaunOutline
import com.brakenus.maunkayipesya.ui.theme.MaunOutlineVariant
import com.brakenus.maunkayipesya.ui.theme.MaunPrimary
import com.brakenus.maunkayipesya.ui.theme.MaunPrimaryContainer
import com.brakenus.maunkayipesya.ui.theme.MaunRoseSoft
import com.brakenus.maunkayipesya.ui.theme.MaunSecondary
import com.brakenus.maunkayipesya.ui.theme.MaunSecondaryContainer
import com.brakenus.maunkayipesya.ui.theme.MaunSurface
import com.brakenus.maunkayipesya.ui.theme.MaunSurfaceContainer
import com.brakenus.maunkayipesya.ui.theme.MaunSurfaceLow
import com.brakenus.maunkayipesya.ui.theme.MaunTextDark
import com.brakenus.maunkayipesya.ui.theme.MaunTextMuted
import com.brakenus.maunkayipesya.ui.theme.SoraFontFamily
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

private val InputShape = RoundedCornerShape(12.dp)
private val CardShape = RoundedCornerShape(12.dp)
private val UploadCardShape = RoundedCornerShape(16.dp)
private val PillShape = RoundedCornerShape(999.dp)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateItemScreen(
    initialStatus: ItemStatus = ItemStatus.LOST,
    isSaving: Boolean = false,
    onBack: () -> Unit,
    onSave: (LostItem) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var step by rememberSaveable { mutableIntStateOf(1) }
    var title by rememberSaveable { mutableStateOf("") }
    var description by rememberSaveable { mutableStateOf("") }
    var selectedStatusName by rememberSaveable(initialStatus.name) { mutableStateOf(initialStatus.name) }
    val selectedStatus = ItemStatus.entries.firstOrNull { it.name == selectedStatusName } ?: ItemStatus.LOST
    var selectedCategory by rememberSaveable { mutableStateOf(MaunPresets.categories.first()) }
    var locationScopeName by rememberSaveable { mutableStateOf(LocationScope.ON_CAMPUS.name) }
    val locationScope = LocationScope.entries.firstOrNull { it.name == locationScopeName } ?: LocationScope.ON_CAMPUS
    var locationDetail by rememberSaveable { mutableStateOf("") }
    var securityUnit by rememberSaveable { mutableStateOf("") }
    var verificationQuestion by rememberSaveable { mutableStateOf("") }
    var photoPath by rememberSaveable { mutableStateOf("") }
    var pendingCameraTempPath by rememberSaveable { mutableStateOf("") }
    var cameraPermissionDenied by rememberSaveable { mutableStateOf(false) }
    var photoNotice by rememberSaveable { mutableStateOf<String?>(null) }
    var isProcessingPhoto by rememberSaveable { mutableStateOf(false) }
    var errorMessage by rememberSaveable { mutableStateOf<String?>(null) }

    var showPhotoDialog by rememberSaveable { mutableStateOf(false) }
    var showCategorySheet by rememberSaveable { mutableStateOf(false) }
    var showLocationSheet by rememberSaveable { mutableStateOf(false) }
    var customCategoryText by rememberSaveable { mutableStateOf("") }
    var customLocationText by rememberSaveable { mutableStateOf("") }

    val previewBitmap = rememberSavedItemPhoto(photoPath)
    val isFoundMode = selectedStatus == ItemStatus.FOUND
    val showCustodyCards = selectedStatus == ItemStatus.FOUND || selectedStatus == ItemStatus.AT_SECURITY

    val takePictureLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { captured ->
        val savedPending = PhotoStorageManager.consumePendingCameraPath(context)
        val tempPath = pendingCameraTempPath.ifBlank { savedPending }
        pendingCameraTempPath = ""
        if (captured && tempPath.isNotBlank()) {
            isProcessingPhoto = true
            photoNotice = null
            scope.launch {
                val previousPath = photoPath
                val imported = withContext(Dispatchers.IO) {
                    PhotoStorageManager.importFromTempFile(context, tempPath)
                }
                isProcessingPhoto = false
                imported.fold(
                    onSuccess = { savedRelativePath ->
                        if (previousPath.isNotBlank() && previousPath != savedRelativePath) {
                            PhotoStorageManager.deletePhotoFile(context, previousPath)
                        }
                        photoPath = savedRelativePath
                        cameraPermissionDenied = false
                        photoNotice = null
                    },
                    onFailure = { err ->
                        photoNotice = "Çekilen fotoğraf işlenemedi (${err.message ?: "format hatası"}). Galeriden seçim yapabilirsiniz."
                    }
                )
            }
        } else if (tempPath.isNotBlank()) {
            runCatching { File(tempPath).delete() }
        }
    }

    val handlePickedGalleryUri: (Uri?) -> Unit = { uri ->
        if (uri != null) {
            isProcessingPhoto = true
            photoNotice = null
            scope.launch {
                val previousPath = photoPath
                val imported = withContext(Dispatchers.IO) {
                    PhotoStorageManager.importAndOptimizePhoto(context, uri)
                }
                isProcessingPhoto = false
                imported.fold(
                    onSuccess = { savedRelativePath ->
                        if (previousPath.isNotBlank() && previousPath != savedRelativePath) {
                            PhotoStorageManager.deletePhotoFile(context, previousPath)
                        }
                        photoPath = savedRelativePath
                        photoNotice = null
                    },
                    onFailure = { err ->
                        photoNotice = "Seçilen fotoğraf yüklenemedi (${err.message ?: "okuma hatası"}). Lütfen başka bir görsel deneyin."
                    }
                )
            }
        }
    }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
        onResult = handlePickedGalleryUri
    )

    val legacyGalleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent(),
        onResult = handlePickedGalleryUri
    )

    val launchGalleryPicker: () -> Unit = {
        runCatching {
            photoPickerLauncher.launch(
                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
            )
        }.onFailure {
            runCatching {
                legacyGalleryLauncher.launch("image/*")
            }.onFailure {
                photoNotice = "Bu cihazda galeri seçici açılamadı."
            }
        }
    }

    val launchCameraCapture: () -> Unit = {
        val hasCamera = context.packageManager.hasSystemFeature(PackageManager.FEATURE_CAMERA_ANY)
        if (!hasCamera) {
            cameraPermissionDenied = true
            photoNotice = "Bu cihazda kamera donanımı bulunamadı. Galeriden fotoğraf seçebilirsiniz."
        } else {
            PhotoStorageManager.createTempCameraFile(context).fold(
                onSuccess = { (file, uri) ->
                    pendingCameraTempPath = file.absolutePath
                    runCatching {
                        takePictureLauncher.launch(uri)
                    }.onFailure {
                        pendingCameraTempPath = ""
                        PhotoStorageManager.clearPendingCameraPath(context)
                        runCatching { file.delete() }
                        cameraPermissionDenied = true
                        photoNotice = "Kamera uygulaması başlatılamadı. Galeriden fotoğraf seçebilirsiniz."
                    }
                },
                onFailure = { err ->
                    photoNotice = "Kamera dosyası hazırlanamadı (${err.message ?: "depolama hatası"}). Galeriden seçim yapabilirsiniz."
                }
            )
        }
    }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            cameraPermissionDenied = false
            photoNotice = null
            launchCameraCapture()
        } else {
            cameraPermissionDenied = true
            photoNotice = "Kamera izni reddedildi. Eşya fotoğrafını galerinizden seçerek güvenle ekleyebilirsiniz."
        }
    }

    val onCameraClick: () -> Unit = {
        val granted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.CAMERA
        ) == PackageManager.PERMISSION_GRANTED
        if (granted) {
            launchCameraCapture()
        } else {
            cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    if (showPhotoDialog) {
        PhotoSourceChoiceDialog(
            onDismiss = { showPhotoDialog = false },
            onSelectCamera = {
                showPhotoDialog = false
                onCameraClick()
            },
            onSelectGallery = {
                showPhotoDialog = false
                launchGalleryPicker()
            }
        )
    }

    if (showCategorySheet) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { showCategorySheet = false },
            sheetState = sheetState,
            containerColor = MaunSurface,
            shape = RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp)
        ) {
            CategoryPickerSheetContent(
                selectedCategory = selectedCategory,
                customCategoryText = customCategoryText,
                onCustomCategoryChange = { customCategoryText = it },
                onSelectCategory = { picked ->
                    selectedCategory = picked
                    customCategoryText = ""
                    showCategorySheet = false
                },
                onClose = { showCategorySheet = false }
            )
        }
    }

    if (showLocationSheet) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { showLocationSheet = false },
            sheetState = sheetState,
            containerColor = MaunSurface,
            shape = RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp)
        ) {
            LocationPickerSheetContent(
                selectedLocation = locationDetail,
                customLocationText = customLocationText,
                onCustomLocationChange = { customLocationText = it },
                onSelectLocation = { picked ->
                    locationDetail = picked
                    errorMessage = null
                    customLocationText = ""
                    showLocationSheet = false
                },
                onClose = { showLocationSheet = false }
            )
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaunBackground)
            .imePadding()
    ) {
        CreateFlowHeader(
            title = if (isFoundMode) "Bulundu İlanı" else "Yeni İlan Oluştur",
            currentStep = step,
            onBackClick = {
                if (step > 1) {
                    step -= 1
                    errorMessage = null
                } else {
                    onBack()
                }
            }
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            when (step) {
                1 -> {
                    // 1. Segmented Listing Type Selector
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        FieldLabel("İlan Türü")
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = PillShape,
                            color = MaunSurfaceContainer,
                            border = BorderStroke(1.dp, MaunOutlineVariant)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(4.dp),
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                SegmentedPillItem(
                                    label = "Kayıp",
                                    icon = Icons.Rounded.Search,
                                    selected = selectedStatus == ItemStatus.LOST,
                                    activeColor = MaunPrimaryContainer,
                                    onClick = { selectedStatusName = ItemStatus.LOST.name },
                                    modifier = Modifier.weight(1f)
                                )
                                SegmentedPillItem(
                                    label = "Bulundu",
                                    icon = Icons.Rounded.CheckCircle,
                                    selected = selectedStatus == ItemStatus.FOUND,
                                    activeColor = MaunSecondary,
                                    onClick = { selectedStatusName = ItemStatus.FOUND.name },
                                    modifier = Modifier.weight(1f)
                                )
                                SegmentedPillItem(
                                    label = "Danışmada",
                                    icon = Icons.Rounded.Shield,
                                    selected = selectedStatus == ItemStatus.AT_SECURITY,
                                    activeColor = MaunPrimaryContainer,
                                    onClick = { selectedStatusName = ItemStatus.AT_SECURITY.name },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }

                    // 2. Single Visual Photo Upload Card + Preview + Permission Fallback
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        FieldLabel(if (isFoundMode) "Bulunan Eşya Fotoğrafı" else "Eşya Fotoğrafı")

                        if (isProcessingPhoto) {
                            DashedPhotoSurface(
                                isFoundMode = isFoundMode,
                                onClick = {}
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(84.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        CircularProgressIndicator(
                                            color = if (isFoundMode) MaunSecondary else MaunPrimaryContainer,
                                            strokeWidth = 2.5.dp,
                                            modifier = Modifier.size(22.dp)
                                        )
                                        Text(
                                            text = "Fotoğraf hazırlanıyor...",
                                            fontFamily = LatoFontFamily,
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = MaunTextMuted
                                        )
                                    }
                                }
                            }
                        } else if (previewBitmap != null) {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = UploadCardShape,
                                colors = CardDefaults.cardColors(containerColor = MaunSurface),
                                border = BorderStroke(1.dp, MaunOutlineVariant),
                                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                            ) {
                                Column(
                                    modifier = Modifier.padding(10.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(172.dp)
                                            .clip(CardShape)
                                    ) {
                                        Image(
                                            bitmap = previewBitmap,
                                            contentDescription = "Eşya Fotoğrafı Önizleme",
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier.fillMaxSize()
                                        )
                                        Surface(
                                            modifier = Modifier
                                                .align(Alignment.TopEnd)
                                                .padding(8.dp),
                                            shape = CircleShape,
                                            color = Color.Black.copy(alpha = 0.62f)
                                        ) {
                                            IconButton(
                                                onClick = {
                                                    PhotoStorageManager.deletePhotoFile(context, photoPath)
                                                    photoPath = ""
                                                },
                                                modifier = Modifier.size(32.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Rounded.Close,
                                                    contentDescription = "Fotoğrafı Kaldır",
                                                    tint = Color.White,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                            }
                                        }
                                    }

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Surface(
                                            shape = PillShape,
                                            color = MaunSecondaryContainer
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Rounded.CheckCircle,
                                                    contentDescription = null,
                                                    tint = MaunOnSecondaryContainer,
                                                    modifier = Modifier.size(14.dp)
                                                )
                                                Text(
                                                    text = "Görsel Hazır",
                                                    fontFamily = LatoFontFamily,
                                                    fontSize = 12.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = MaunOnSecondaryContainer
                                                )
                                            }
                                        }

                                        Surface(
                                            modifier = Modifier
                                                .clip(PillShape)
                                                .clickable { showPhotoDialog = true },
                                            shape = PillShape,
                                            color = MaunSurfaceContainer
                                        ) {
                                            Text(
                                                text = "Yeniden Seç / Değiştir",
                                                fontFamily = LatoFontFamily,
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = MaunPrimaryContainer,
                                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        } else {
                            DashedPhotoSurface(
                                isFoundMode = isFoundMode,
                                onClick = { showPhotoDialog = true }
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .weight(1f)
                                            .padding(end = 12.dp),
                                        verticalArrangement = Arrangement.spacedBy(2.dp)
                                    ) {
                                        Text(
                                            text = "Görsel Yükle",
                                            fontFamily = SoraFontFamily,
                                            fontSize = 15.sp,
                                            lineHeight = 20.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = MaunTextDark
                                        )
                                        Text(
                                            text = if (isFoundMode) {
                                                "Bulunan eşyanın fotoğrafı sahibini 3x hızlı bulur"
                                            } else {
                                                "Fotoğraf eşleşmeyi 3x hızlandırır"
                                            },
                                            fontFamily = LatoFontFamily,
                                            fontSize = 12.sp,
                                            lineHeight = 16.sp,
                                            color = MaunTextMuted
                                        )
                                    }

                                    Box(
                                        modifier = Modifier
                                            .size(44.dp)
                                            .clip(CardShape)
                                            .background(
                                                if (isFoundMode) MaunSecondary else MaunPrimaryContainer
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.AddPhotoAlternate,
                                            contentDescription = "Görsel Yükle",
                                            tint = Color.White,
                                            modifier = Modifier.size(22.dp)
                                        )
                                    }
                                }
                            }
                        }

                        // Inline notice & direct Gallery fallback when camera permission is denied
                        if (photoNotice != null || cameraPermissionDenied) {
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = CardShape,
                                color = MaunErrorContainer,
                                border = BorderStroke(1.dp, MaunPrimaryContainer.copy(alpha = 0.35f))
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.Top,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Info,
                                            contentDescription = null,
                                            tint = MaunOnErrorContainer,
                                            modifier = Modifier
                                                .padding(top = 1.dp)
                                                .size(18.dp)
                                        )
                                        Text(
                                            text = photoNotice
                                                ?: "Kamera izni reddedildi. Eşya fotoğrafını galerinizden seçerek güvenle ekleyebilirsiniz.",
                                            fontFamily = LatoFontFamily,
                                            fontSize = 12.sp,
                                            lineHeight = 17.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = MaunOnErrorContainer
                                        )
                                    }

                                    if (cameraPermissionDenied) {
                                        Button(
                                            onClick = launchGalleryPicker,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(44.dp),
                                            shape = PillShape,
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = MaunPrimaryContainer,
                                                contentColor = Color.White
                                            )
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.PhotoLibrary,
                                                contentDescription = null,
                                                modifier = Modifier.size(18.dp)
                                            )
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Text(
                                                text = "Galeriden Fotoğraf Seç",
                                                fontFamily = LatoFontFamily,
                                                fontSize = 13.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }

                                        OutlinedButton(
                                            onClick = onCameraClick,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(40.dp),
                                            shape = PillShape,
                                            colors = ButtonDefaults.outlinedButtonColors(
                                                containerColor = MaunSurface,
                                                contentColor = MaunTextDark
                                            ),
                                            border = BorderStroke(1.dp, MaunOutlineVariant)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.CameraAlt,
                                                contentDescription = null,
                                                tint = MaunTextDark,
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(
                                                text = "Kamera İznini Tekrar Dene",
                                                fontFamily = LatoFontFamily,
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = MaunTextDark
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // 3. Item Title
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        FieldLabel(if (isFoundMode) "Bulunan Eşya Başlığı *" else "Eşya Başlığı *")
                        CompactOutlinedField(
                            value = title,
                            onValueChange = {
                                title = it
                                errorMessage = null
                            },
                            placeholder = if (isFoundMode) {
                                "Örn: Beyaz Kablosuz Kulaklık"
                            } else {
                                "Örn: Siyah Deri Cüzdan"
                            },
                            singleLine = true
                        )
                    }

                    // 4. Category Selector Card (Opens Bottom Sheet)
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        FieldLabel("Kategori *")
                        SelectorTriggerCard(
                            icon = categoryIcon(selectedCategory),
                            iconContainerColor = if (isFoundMode) {
                                MaunSecondaryContainer.copy(alpha = 0.6f)
                            } else {
                                MaunRoseSoft
                            },
                            iconTint = if (isFoundMode) MaunOnSecondaryContainer else MaunPrimary,
                            label = selectedCategory,
                            actionText = "Seç",
                            onClick = { showCategorySheet = true }
                        )
                    }

                    // 5. Location Scope Pill Toggle + Campus Point Selector Card
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        FieldLabel(if (isFoundMode) "Bulunduğu Konum *" else "Konum *")
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = PillShape,
                            color = MaunSurfaceContainer,
                            border = BorderStroke(1.dp, MaunOutlineVariant)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(4.dp),
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                SegmentedPillItem(
                                    label = "Kampüs İçi",
                                    icon = Icons.Rounded.Apartment,
                                    selected = locationScope == LocationScope.ON_CAMPUS,
                                    activeColor = MaunPrimaryContainer,
                                    onClick = { locationScopeName = LocationScope.ON_CAMPUS.name },
                                    modifier = Modifier.weight(1f)
                                )
                                SegmentedPillItem(
                                    label = "Kampüs Dışı",
                                    icon = Icons.Rounded.LocationOn,
                                    selected = locationScope == LocationScope.OFF_CAMPUS,
                                    activeColor = MaunPrimaryContainer,
                                    onClick = { locationScopeName = LocationScope.OFF_CAMPUS.name },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }

                        if (locationScope == LocationScope.ON_CAMPUS) {
                            SelectorTriggerCard(
                                icon = Icons.Rounded.PinDrop,
                                iconContainerColor = MaunSecondaryContainer.copy(alpha = 0.6f),
                                iconTint = MaunOnSecondaryContainer,
                                label = locationDetail.ifBlank { "Kampüs noktası seçin" },
                                isPlaceholder = locationDetail.isBlank(),
                                actionText = if (locationDetail.isBlank()) "Seç" else "Değiştir",
                                onClick = { showLocationSheet = true }
                            )
                        }
                    }

                    // 6. Found Item Custody Cards ("Eşya Şu An Nerede?")
                    if (showCustodyCards) {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            FieldLabel("Eşya Şu An Nerede?")
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                CustodyChoiceCard(
                                    label = "Yanımda",
                                    icon = Icons.Rounded.Handshake,
                                    selected = selectedStatus == ItemStatus.FOUND,
                                    onClick = { selectedStatusName = ItemStatus.FOUND.name },
                                    modifier = Modifier.weight(1f)
                                )
                                CustodyChoiceCard(
                                    label = "Danışmaya Bıraktım",
                                    icon = Icons.Rounded.VerifiedUser,
                                    selected = selectedStatus == ItemStatus.AT_SECURITY,
                                    onClick = { selectedStatusName = ItemStatus.AT_SECURITY.name },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }

                    // 7. Building / Location Detail
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        FieldLabel("Bina / Konum Detayı *")
                        CompactOutlinedField(
                            value = locationDetail,
                            onValueChange = {
                                locationDetail = it
                                errorMessage = null
                            },
                            placeholder = when {
                                locationScope == LocationScope.OFF_CAMPUS -> "Örn: Kampüs Yolu Dolmuş Durağı"
                                isFoundMode -> "Örn: Yemekhane 1. Kat, Pencere Kenarı"
                                else -> "Örn: Merkezi Kütüphane, 2. Kat"
                            },
                            singleLine = true
                        )
                    }

                    // 8. Short Description (Optional)
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        FieldLabel("Kısa Açıklama (Opsiyonel)")
                        CompactOutlinedField(
                            value = description,
                            onValueChange = { description = it },
                            placeholder = "Eşya hakkında ayırt edici kısa bilgi ekleyin...",
                            singleLine = false,
                            minLines = 2,
                            maxLines = 4
                        )
                    }
                }

                2 -> {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = CardShape,
                        colors = CardDefaults.cardColors(containerColor = MaunSurface),
                        border = BorderStroke(1.dp, MaunOutlineVariant),
                        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(MaunSecondaryContainer),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.VerifiedUser,
                                        contentDescription = null,
                                        tint = MaunOnSecondaryContainer,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Güvenli Sahiplik Doğrulaması",
                                        fontFamily = SoraFontFamily,
                                        fontSize = 15.sp,
                                        lineHeight = 20.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaunTextDark
                                    )
                                    Text(
                                        text = "Gizli yanıt yalnızca size iletilir",
                                        fontFamily = LatoFontFamily,
                                        fontSize = 12.sp,
                                        color = MaunSecondary,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }

                            Text(
                                text = "Telefon numaranızı herkese açık paylaşmadan eşyanın gerçek sahibini doğrulamak için bir soru belirleyin. Gelen yanıtlar yalnızca size iletilir ve onay/red kararını siz verirsiniz.",
                                fontFamily = LatoFontFamily,
                                fontSize = 13.sp,
                                color = MaunTextMuted,
                                lineHeight = 19.sp
                            )

                            if (selectedStatus == ItemStatus.AT_SECURITY) {
                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    FieldLabel("Teslim Edilen Güvenlik / Danışma Birimi")
                                    CompactOutlinedField(
                                        value = securityUnit,
                                        onValueChange = { securityUnit = it },
                                        placeholder = "Örn: Merkezi Kütüphane Danışma",
                                        singleLine = true
                                    )
                                }
                            }

                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                FieldLabel("Doğrulama Sorusu *")
                                CompactOutlinedField(
                                    value = verificationQuestion,
                                    onValueChange = {
                                        verificationQuestion = it
                                        errorMessage = null
                                    },
                                    placeholder = "Örn: Cüzdanın içindeki kartın rengi veya ayırt edici işareti nedir?",
                                    singleLine = false,
                                    minLines = 2,
                                    maxLines = 4
                                )
                            }
                        }
                    }
                }

                3 -> {
                    Text(
                        text = "İlan Önizlemesi",
                        fontFamily = SoraFontFamily,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaunTextDark
                    )

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = CardShape,
                        colors = CardDefaults.cardColors(containerColor = MaunSurface),
                        border = BorderStroke(1.dp, MaunOutlineVariant),
                        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            if (previewBitmap != null) {
                                Image(
                                    bitmap = previewBitmap,
                                    contentDescription = "İlan Fotoğrafı",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(168.dp)
                                        .clip(CardShape)
                                )
                            } else {
                                Surface(
                                    shape = CardShape,
                                    color = MaunSurfaceLow,
                                    border = BorderStroke(1.dp, MaunOutlineVariant),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Info,
                                            contentDescription = null,
                                            tint = MaunPrimaryContainer,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Text(
                                            text = "Bu ilana fotoğraf eklenmedi. İsterseniz 1. adıma dönüp kamera veya galeriden fotoğraf ekleyebilirsiniz.",
                                            fontFamily = LatoFontFamily,
                                            color = MaunTextMuted,
                                            fontSize = 12.sp,
                                            lineHeight = 16.sp
                                        )
                                    }
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = title.trim(),
                                    fontFamily = SoraFontFamily,
                                    fontSize = 17.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaunTextDark,
                                    modifier = Modifier
                                        .weight(1f)
                                        .padding(end = 8.dp)
                                )
                                StatusBadge(status = selectedStatus)
                            }

                            SummaryRow("Kategori", selectedCategory)
                            SummaryRow("Konum", "${locationScope.label} • ${locationDetail.trim()}")
                            if (selectedStatus == ItemStatus.AT_SECURITY && securityUnit.isNotBlank()) {
                                SummaryRow("Danışma Birimi", securityUnit.trim())
                            }
                            if (description.isNotBlank()) {
                                SummaryRow("Açıklama", description.trim())
                            }

                            HorizontalDivider(color = MaunOutlineVariant)

                            SummaryRow("Doğrulama Sorusu", verificationQuestion.trim())

                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = MaunSecondaryContainer.copy(alpha = 0.55f),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.VerifiedUser,
                                        contentDescription = null,
                                        tint = MaunOnSecondaryContainer,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = "Gelen yanıtı ilan sahibi inceleyip onaylar",
                                        fontFamily = LatoFontFamily,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaunOnSecondaryContainer
                                    )
                                }
                            }
                        }
                    }
                }
            }

            if (errorMessage != null) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = CardShape,
                    color = MaunErrorContainer,
                    border = BorderStroke(1.dp, MaunPrimaryContainer.copy(alpha = 0.35f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Info,
                            contentDescription = null,
                            tint = MaunOnErrorContainer,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = errorMessage!!,
                            fontFamily = LatoFontFamily,
                            color = MaunOnErrorContainer,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
        }

        // Sticky Bottom Action Bar (Thumb Zone)
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp),
            color = MaunSurface,
            border = BorderStroke(1.dp, MaunOutlineVariant),
            shadowElevation = 6.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (step > 1) {
                    OutlinedButton(
                        onClick = {
                            step -= 1
                            errorMessage = null
                        },
                        enabled = !isSaving,
                        modifier = Modifier.height(50.dp),
                        shape = PillShape,
                        border = BorderStroke(1.dp, MaunOutlineVariant),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = MaunSurface,
                            contentColor = MaunTextDark
                        ),
                        contentPadding = PaddingValues(horizontal = 18.dp)
                    ) {
                        Text(
                            text = "Geri",
                            fontFamily = LatoFontFamily,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Button(
                    enabled = !isSaving && !isProcessingPhoto,
                    onClick = {
                        when (step) {
                            1 -> {
                                when {
                                    title.trim().isEmpty() ->
                                        errorMessage = "Lütfen eşya başlığını girin."
                                    locationDetail.trim().isEmpty() ->
                                        errorMessage = "Lütfen bina veya konum detayını girin."
                                    else -> {
                                        errorMessage = null
                                        step = 2
                                    }
                                }
                            }

                            2 -> {
                                if (verificationQuestion.trim().isEmpty()) {
                                    errorMessage = "Lütfen bir doğrulama sorusu yazın."
                                } else {
                                    errorMessage = null
                                    step = 3
                                }
                            }

                            3 -> {
                                val formatter = SimpleDateFormat(
                                    "dd.MM.yyyy, HH:mm",
                                    Locale.forLanguageTag("tr-TR")
                                )
                                val newItem = LostItem(
                                    id = UUID.randomUUID().toString(),
                                    title = title.trim(),
                                    description = description.trim(),
                                    category = selectedCategory,
                                    locationScope = locationScope,
                                    locationDetail = locationDetail.trim(),
                                    status = selectedStatus,
                                    verificationQuestion = verificationQuestion.trim(),
                                    securityUnit = if (selectedStatus == ItemStatus.AT_SECURITY) {
                                        securityUnit.trim()
                                    } else {
                                        ""
                                    },
                                    createdAt = formatter.format(Date()),
                                    photoPath = photoPath
                                )
                                onSave(newItem)
                            }
                        }
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp),
                    shape = PillShape,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaunPrimaryContainer,
                        contentColor = Color.White
                    )
                ) {
                    if (isSaving && step == 3) {
                        CircularProgressIndicator(
                            color = Color.White,
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Yayınlanıyor...",
                            fontFamily = LatoFontFamily,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                    } else {
                        val ctaLabel = when (step) {
                            1 -> "Doğrulamaya Devam Et"
                            2 -> "Önizlemeye Geç"
                            else -> "İlanı Yayınla"
                        }
                        Text(
                            text = ctaLabel,
                            fontFamily = LatoFontFamily,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(
                            imageVector = if (step < 3) {
                                Icons.AutoMirrored.Rounded.ArrowForward
                            } else {
                                Icons.Rounded.Check
                            },
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CreateFlowHeader(
    title: String,
    currentStep: Int,
    onBackClick: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(bottomStart = 22.dp, bottomEnd = 22.dp),
        color = MaunPrimaryContainer
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Surface(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .clickable(onClick = onBackClick),
                        shape = CircleShape,
                        color = MaunPrimary
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = "Geri dön",
                                tint = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    Text(
                        text = title,
                        fontFamily = SoraFontFamily,
                        fontSize = 18.sp,
                        lineHeight = 24.sp,
                        letterSpacing = (-0.2).sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Surface(
                    shape = PillShape,
                    color = MaunRoseSoft
                ) {
                    Text(
                        text = "Adım $currentStep / 3",
                        fontFamily = LatoFontFamily,
                        fontSize = 11.sp,
                        lineHeight = 14.sp,
                        letterSpacing = 0.2.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaunPrimary,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            // Compact 3-Segment Stepper
            val stepLabels = listOf("1. Bilgiler", "2. Doğrulama", "3. Yayınla")
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                stepLabels.forEachIndexed { index, label ->
                    val stepNumber = index + 1
                    val isActiveOrDone = currentStep >= stepNumber
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(PillShape)
                                .background(if (isActiveOrDone) Color.White else MaunPrimary)
                        )
                        Text(
                            text = label,
                            fontFamily = LatoFontFamily,
                            fontSize = 11.sp,
                            lineHeight = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isActiveOrDone) Color.White else Color.White.copy(alpha = 0.78f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SegmentedPillItem(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    activeColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .clip(PillShape)
            .clickable(onClick = onClick),
        shape = PillShape,
        color = if (selected) activeColor else Color.Transparent,
        shadowElevation = if (selected) 1.dp else 0.dp
    ) {
        Row(
            modifier = Modifier.padding(vertical = 9.dp, horizontal = 6.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (selected) Color.White else MaunTextMuted,
                modifier = Modifier.size(15.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = label,
                fontFamily = LatoFontFamily,
                fontSize = 12.sp,
                lineHeight = 16.sp,
                fontWeight = FontWeight.Bold,
                color = if (selected) Color.White else MaunTextMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun DashedPhotoSurface(
    isFoundMode: Boolean,
    onClick: () -> Unit,
    content: @Composable () -> Unit
) {
    val bgColor = if (isFoundMode) {
        MaunSecondaryContainer.copy(alpha = 0.25f)
    } else {
        MaunSurfaceLow
    }
    val strokeColor = if (isFoundMode) {
        MaunSecondary.copy(alpha = 0.55f)
    } else {
        MaunOutline.copy(alpha = 0.75f)
    }
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(UploadCardShape)
            .background(bgColor)
            .drawBehind {
                val strokeWidthPx = 1.5.dp.toPx()
                val cornerPx = 16.dp.toPx()
                drawRoundRect(
                    color = strokeColor,
                    style = Stroke(
                        width = strokeWidthPx,
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(14f, 10f), 0f)
                    ),
                    cornerRadius = CornerRadius(cornerPx, cornerPx)
                )
            }
            .clickable(onClick = onClick)
    ) {
        content()
    }
}

@Composable
private fun SelectorTriggerCard(
    icon: ImageVector,
    iconContainerColor: Color,
    iconTint: Color,
    label: String,
    actionText: String,
    onClick: () -> Unit,
    isPlaceholder: Boolean = false
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(CardShape)
            .clickable(onClick = onClick),
        shape = CardShape,
        color = MaunSurface,
        border = BorderStroke(1.dp, MaunOutlineVariant)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(iconContainerColor),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = iconTint,
                        modifier = Modifier.size(19.dp)
                    )
                }
                Text(
                    text = label,
                    fontFamily = SoraFontFamily,
                    fontSize = 15.sp,
                    lineHeight = 20.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = if (isPlaceholder) MaunTextMuted else MaunTextDark,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Surface(
                shape = PillShape,
                color = MaunSurfaceContainer
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = actionText,
                        fontFamily = LatoFontFamily,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaunPrimaryContainer
                    )
                    Icon(
                        imageVector = Icons.Rounded.ExpandMore,
                        contentDescription = null,
                        tint = MaunPrimaryContainer,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun CustodyChoiceCard(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .clip(CardShape)
            .clickable(onClick = onClick),
        shape = CardShape,
        color = if (selected) MaunSecondaryContainer.copy(alpha = 0.42f) else MaunSurface,
        border = BorderStroke(
            width = 1.dp,
            color = if (selected) MaunSecondary.copy(alpha = 0.55f) else MaunOutlineVariant
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 13.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (selected) MaunOnSecondaryContainer else MaunTextMuted,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = label,
                fontFamily = LatoFontFamily,
                fontSize = 12.sp,
                lineHeight = 16.sp,
                fontWeight = FontWeight.Bold,
                color = if (selected) MaunOnSecondaryContainer else MaunTextDark,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun PhotoSourceChoiceDialog(
    onDismiss: () -> Unit,
    onSelectCamera: () -> Unit,
    onSelectGallery: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
            color = MaunSurface,
            border = BorderStroke(1.dp, MaunOutlineVariant),
            shadowElevation = 8.dp
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Fotoğraf Kaynağı",
                        fontFamily = SoraFontFamily,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaunTextDark
                    )
                    Surface(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .clickable(onClick = onDismiss),
                        shape = CircleShape,
                        color = MaunSurfaceContainer
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Kapat",
                                tint = MaunTextDark,
                                modifier = Modifier.size(17.dp)
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    PhotoChoiceTile(
                        label = "Kamera",
                        icon = Icons.Rounded.PhotoCamera,
                        iconBg = MaunPrimaryContainer,
                        onClick = onSelectCamera,
                        modifier = Modifier.weight(1f)
                    )
                    PhotoChoiceTile(
                        label = "Galeri",
                        icon = Icons.Rounded.PhotoLibrary,
                        iconBg = MaunSecondary,
                        onClick = onSelectGallery,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun PhotoChoiceTile(
    label: String,
    icon: ImageVector,
    iconBg: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .clip(UploadCardShape)
            .clickable(onClick = onClick),
        shape = UploadCardShape,
        color = MaunSurfaceLow,
        border = BorderStroke(1.dp, MaunOutlineVariant)
    ) {
        Column(
            modifier = Modifier.padding(vertical = 18.dp, horizontal = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(CircleShape)
                    .background(iconBg),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = Color.White,
                    modifier = Modifier.size(22.dp)
                )
            }
            Text(
                text = label,
                fontFamily = LatoFontFamily,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = MaunTextDark
            )
        }
    }
}

@Composable
private fun CategoryPickerSheetContent(
    selectedCategory: String,
    customCategoryText: String,
    onCustomCategoryChange: (String) -> Unit,
    onSelectCategory: (String) -> Unit,
    onClose: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .navigationBarsPadding()
            .padding(horizontal = 16.dp)
            .padding(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Kategori Seçin",
                fontFamily = SoraFontFamily,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = MaunTextDark
            )
            Surface(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .clickable(onClick = onClose),
                shape = CircleShape,
                color = MaunSurfaceContainer
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Kapat",
                        tint = MaunTextDark,
                        modifier = Modifier.size(17.dp)
                    )
                }
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            MaunPresets.categories.chunked(2).forEach { rowItems ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    rowItems.forEach { category ->
                        val isSelected = selectedCategory == category
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .clip(CardShape)
                                .clickable { onSelectCategory(category) },
                            shape = CardShape,
                            color = if (isSelected) MaunRoseSoft else MaunSurfaceLow,
                            border = BorderStroke(
                                1.dp,
                                if (isSelected) MaunPrimaryContainer else MaunOutlineVariant
                            )
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = categoryIcon(category),
                                    contentDescription = null,
                                    tint = if (isSelected) MaunPrimary else MaunTextMuted,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = category,
                                    fontFamily = LatoFontFamily,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSelected) MaunPrimary else MaunTextDark,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                    if (rowItems.size == 1) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }

        HorizontalDivider(color = MaunOutlineVariant)

        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                text = "Veya elle kategori girin",
                fontFamily = LatoFontFamily,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = MaunTextMuted
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = customCategoryText,
                    onValueChange = onCustomCategoryChange,
                    placeholder = {
                        Text(
                            text = "Örn: Anahtarlık, Gözlük...",
                            fontFamily = LatoFontFamily,
                            fontSize = 13.sp,
                            color = MaunTextMuted
                        )
                    },
                    singleLine = true,
                    textStyle = TextStyle(
                        fontFamily = LatoFontFamily,
                        fontSize = 14.sp,
                        color = MaunTextDark
                    ),
                    shape = InputShape,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = MaunSurfaceLow,
                        unfocusedContainerColor = MaunSurfaceLow,
                        focusedBorderColor = MaunPrimaryContainer,
                        unfocusedBorderColor = MaunOutlineVariant
                    ),
                    modifier = Modifier.weight(1f)
                )
                Button(
                    onClick = {
                        val trimmed = customCategoryText.trim()
                        if (trimmed.isNotEmpty()) {
                            onSelectCategory(trimmed)
                        }
                    },
                    enabled = customCategoryText.trim().isNotEmpty(),
                    shape = InputShape,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaunPrimaryContainer,
                        contentColor = Color.White
                    ),
                    modifier = Modifier.height(52.dp)
                ) {
                    Text(
                        text = "Ekle",
                        fontFamily = LatoFontFamily,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
private fun LocationPickerSheetContent(
    selectedLocation: String,
    customLocationText: String,
    onCustomLocationChange: (String) -> Unit,
    onSelectLocation: (String) -> Unit,
    onClose: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 16.dp)
            .padding(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Kampüs Noktası",
                fontFamily = SoraFontFamily,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = MaunTextDark
            )
            Surface(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .clickable(onClick = onClose),
                shape = CircleShape,
                color = MaunSurfaceContainer
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Kapat",
                        tint = MaunTextDark,
                        modifier = Modifier.size(17.dp)
                    )
                }
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f, fill = false)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            MaunPresets.campusLocations.forEach { building ->
                val isSelected = selectedLocation == building
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(CardShape)
                        .clickable { onSelectLocation(building) },
                    shape = CardShape,
                    color = if (isSelected) MaunRoseSoft else MaunSurfaceLow,
                    border = BorderStroke(
                        1.dp,
                        if (isSelected) MaunPrimaryContainer else MaunOutlineVariant
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = building,
                            fontFamily = LatoFontFamily,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isSelected) MaunPrimary else MaunTextDark
                        )
                        if (isSelected) {
                            Icon(
                                imageVector = Icons.Rounded.Check,
                                contentDescription = null,
                                tint = MaunPrimary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }

        HorizontalDivider(color = MaunOutlineVariant)

        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                text = "Veya elle konum / başlık girin",
                fontFamily = LatoFontFamily,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = MaunTextMuted
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = customLocationText,
                    onValueChange = onCustomLocationChange,
                    placeholder = {
                        Text(
                            text = "Örn: Spor Salonu, Rektörlük Önü...",
                            fontFamily = LatoFontFamily,
                            fontSize = 13.sp,
                            color = MaunTextMuted
                        )
                    },
                    singleLine = true,
                    textStyle = TextStyle(
                        fontFamily = LatoFontFamily,
                        fontSize = 14.sp,
                        color = MaunTextDark
                    ),
                    shape = InputShape,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = MaunSurfaceLow,
                        unfocusedContainerColor = MaunSurfaceLow,
                        focusedBorderColor = MaunPrimaryContainer,
                        unfocusedBorderColor = MaunOutlineVariant
                    ),
                    modifier = Modifier.weight(1f)
                )
                Button(
                    onClick = {
                        val trimmed = customLocationText.trim()
                        if (trimmed.isNotEmpty()) {
                            onSelectLocation(trimmed)
                        }
                    },
                    enabled = customLocationText.trim().isNotEmpty(),
                    shape = InputShape,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaunPrimaryContainer,
                        contentColor = Color.White
                    ),
                    modifier = Modifier.height(52.dp)
                ) {
                    Text(
                        text = "Seç",
                        fontFamily = LatoFontFamily,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
private fun CompactOutlinedField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    singleLine: Boolean,
    minLines: Int = 1,
    maxLines: Int = if (singleLine) 1 else 4
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        placeholder = {
            Text(
                text = placeholder,
                fontFamily = LatoFontFamily,
                fontSize = 14.sp,
                color = MaunTextMuted
            )
        },
        textStyle = TextStyle(
            fontFamily = LatoFontFamily,
            fontSize = 14.sp,
            lineHeight = 20.sp,
            color = MaunTextDark
        ),
        singleLine = singleLine,
        minLines = minLines,
        maxLines = maxLines,
        shape = InputShape,
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = MaunSurface,
            unfocusedContainerColor = MaunSurface,
            focusedBorderColor = MaunPrimaryContainer,
            unfocusedBorderColor = MaunOutlineVariant,
            cursorColor = MaunPrimaryContainer
        ),
        modifier = Modifier.fillMaxWidth()
    )
}

@Composable
private fun FieldLabel(text: String) {
    Text(
        text = text,
        fontFamily = LatoFontFamily,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.1.sp,
        fontWeight = FontWeight.Bold,
        color = MaunTextDark
    )
}

@Composable
private fun SummaryRow(label: String, value: String) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
            text = label,
            fontFamily = LatoFontFamily,
            fontSize = 11.sp,
            color = MaunTextMuted,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = value,
            fontFamily = LatoFontFamily,
            fontSize = 14.sp,
            lineHeight = 20.sp,
            color = MaunTextDark,
            fontWeight = FontWeight.Normal
        )
    }
}
