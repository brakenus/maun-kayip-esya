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
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Apartment
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Security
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
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.brakenus.maunkayipesya.data.PhotoStorageManager
import com.brakenus.maunkayipesya.data.rememberSavedItemPhoto
import com.brakenus.maunkayipesya.model.ItemStatus
import com.brakenus.maunkayipesya.model.LocationScope
import com.brakenus.maunkayipesya.model.LostItem
import com.brakenus.maunkayipesya.model.MaunPresets
import com.brakenus.maunkayipesya.ui.components.StatusBadge
import com.brakenus.maunkayipesya.ui.components.categoryIcon
import com.brakenus.maunkayipesya.ui.theme.MaunBackground
import com.brakenus.maunkayipesya.ui.theme.MaunBorder
import com.brakenus.maunkayipesya.ui.theme.MaunCrimson
import com.brakenus.maunkayipesya.ui.theme.MaunCrimsonDark
import com.brakenus.maunkayipesya.ui.theme.MaunRoseSoft
import com.brakenus.maunkayipesya.ui.theme.MaunTextDark
import com.brakenus.maunkayipesya.ui.theme.MaunTextMuted
import com.brakenus.maunkayipesya.ui.theme.StatusSecurityBg
import com.brakenus.maunkayipesya.ui.theme.StatusSecurityText
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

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

    val previewBitmap = rememberSavedItemPhoto(photoPath)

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

    Scaffold(
        containerColor = MaunBackground,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Yeni İlan Oluştur",
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                },
                navigationIcon = {
                    IconButton(
                        onClick = {
                            if (step > 1) {
                                step -= 1
                                errorMessage = null
                            } else {
                                onBack()
                            }
                        }
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Geri",
                            tint = Color.White
                        )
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
        ) {
            StepIndicatorBar(currentStep = step)

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                when (step) {
                    1 -> {
                        SectionLabel("İlan Türü")
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            StatusOptionButton(
                                label = "Kayıp",
                                icon = Icons.Rounded.Search,
                                selected = selectedStatus == ItemStatus.LOST,
                                onClick = { selectedStatusName = ItemStatus.LOST.name },
                                modifier = Modifier.weight(1f)
                            )
                            StatusOptionButton(
                                label = "Bulundu",
                                icon = Icons.Rounded.Check,
                                selected = selectedStatus == ItemStatus.FOUND,
                                onClick = { selectedStatusName = ItemStatus.FOUND.name },
                                modifier = Modifier.weight(1f)
                            )
                            StatusOptionButton(
                                label = "Danışmada",
                                icon = Icons.Rounded.Security,
                                selected = selectedStatus == ItemStatus.AT_SECURITY,
                                onClick = { selectedStatusName = ItemStatus.AT_SECURITY.name },
                                modifier = Modifier.weight(1f)
                            )
                        }

                        SectionLabel("Eşya Fotoğrafı (Kamera / Galeri)")
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            border = BorderStroke(
                                1.dp,
                                if (cameraPermissionDenied) MaunCrimson else MaunBorder
                            )
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                if (isProcessingPhoto) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(140.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Column(
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            CircularProgressIndicator(
                                                color = MaunCrimson,
                                                modifier = Modifier.size(30.dp)
                                            )
                                            Text(
                                                text = "Fotoğraf hazırlanıyor...",
                                                fontSize = 12.sp,
                                                color = MaunTextMuted
                                            )
                                        }
                                    }
                                } else if (previewBitmap != null) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(172.dp)
                                            .clip(RoundedCornerShape(12.dp))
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
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = StatusSecurityBg,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(
                                            text = "✓ Fotoğraf hazır — İlanı yayınladığınızda bulut depolamaya yüklenecek.",
                                            color = StatusSecurityText,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                                        )
                                    }
                                } else {
                                    Text(
                                        text = "Kayıp veya bulunan eşyanın fotoğrafını kamerayla çekerek eşleşme hızını artırabilirsiniz.",
                                        fontSize = 12.sp,
                                        color = MaunTextMuted,
                                        lineHeight = 17.sp
                                    )
                                }

                                if (photoNotice != null) {
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = MaunRoseSoft,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(10.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.Info,
                                                contentDescription = null,
                                                tint = MaunCrimson,
                                                modifier = Modifier.size(18.dp)
                                            )
                                            Text(
                                                text = photoNotice!!,
                                                color = MaunCrimsonDark,
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Medium,
                                                lineHeight = 16.sp
                                            )
                                        }
                                    }
                                }

                                if (cameraPermissionDenied) {
                                    Button(
                                        onClick = launchGalleryPicker,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(44.dp),
                                        shape = RoundedCornerShape(12.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = MaunCrimson)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.PhotoLibrary,
                                            contentDescription = null,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = "Galeriden Fotoğraf Seç",
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                    OutlinedButton(
                                        onClick = onCameraClick,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(40.dp),
                                        shape = RoundedCornerShape(12.dp),
                                        border = BorderStroke(1.dp, MaunBorder)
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
                                            fontSize = 12.sp,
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
                                                .height(44.dp),
                                            shape = RoundedCornerShape(12.dp),
                                            colors = ButtonDefaults.buttonColors(containerColor = MaunCrimson)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.CameraAlt,
                                                contentDescription = null,
                                                modifier = Modifier.size(17.dp)
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(
                                                text = if (photoPath.isBlank()) "Kamerayla Çek" else "Yeniden Çek",
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Bold,
                                                maxLines = 1
                                            )
                                        }
                                        OutlinedButton(
                                            onClick = launchGalleryPicker,
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(44.dp),
                                            shape = RoundedCornerShape(12.dp),
                                            border = BorderStroke(1.dp, MaunCrimson)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.PhotoLibrary,
                                                contentDescription = null,
                                                tint = MaunCrimson,
                                                modifier = Modifier.size(17.dp)
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(
                                                text = "Galeriden Seç",
                                                color = MaunCrimson,
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                maxLines = 1
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        SectionLabel("Eşya Başlığı *")
                        OutlinedTextField(
                            value = title,
                            onValueChange = {
                                title = it
                                errorMessage = null
                            },
                            placeholder = { Text("Örn: Siyah Deri Cüzdan") },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = Color.White,
                                unfocusedContainerColor = Color.White
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )

                        SectionLabel("Kategori")
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            MaunPresets.categories.forEach { category ->
                                CategoryTile(
                                    label = category,
                                    icon = categoryIcon(category),
                                    selected = selectedCategory == category,
                                    onClick = { selectedCategory = category }
                                )
                            }
                        }

                        SectionLabel("Konum")
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            LocationToggleCard(
                                label = "Kampüs İçi",
                                icon = Icons.Rounded.Apartment,
                                selected = locationScope == LocationScope.ON_CAMPUS,
                                onClick = { locationScopeName = LocationScope.ON_CAMPUS.name },
                                modifier = Modifier.weight(1f)
                            )
                            LocationToggleCard(
                                label = "Kampüs Dışı",
                                icon = Icons.Rounded.LocationOn,
                                selected = locationScope == LocationScope.OFF_CAMPUS,
                                onClick = { locationScopeName = LocationScope.OFF_CAMPUS.name },
                                modifier = Modifier.weight(1f)
                            )
                        }

                        if (locationScope == LocationScope.ON_CAMPUS) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                MaunPresets.campusLocations.forEach { building ->
                                    val isPicked = locationDetail == building
                                    Surface(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(18.dp))
                                            .clickable {
                                                locationDetail = building
                                                errorMessage = null
                                            },
                                        shape = RoundedCornerShape(18.dp),
                                        color = if (isPicked) MaunRoseSoft else Color.White,
                                        border = BorderStroke(
                                            1.dp,
                                            if (isPicked) MaunCrimson else MaunBorder
                                        )
                                    ) {
                                        Text(
                                            text = building,
                                            fontSize = 12.sp,
                                            color = if (isPicked) MaunCrimson else MaunTextDark,
                                            fontWeight = if (isPicked) FontWeight.SemiBold else FontWeight.Normal,
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                        )
                                    }
                                }
                            }
                        }

                        SectionLabel("Bina / Konum Detayı *")
                        OutlinedTextField(
                            value = locationDetail,
                            onValueChange = {
                                locationDetail = it
                                errorMessage = null
                            },
                            placeholder = {
                                Text(
                                    if (locationScope == LocationScope.ON_CAMPUS) {
                                        "Örn: Merkezi Kütüphane, 2. Kat"
                                    } else {
                                        "Örn: Kampüs Yolu Dolmuş Durağı"
                                    }
                                )
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = Color.White,
                                unfocusedContainerColor = Color.White
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )

                        SectionLabel("Kısa Açıklama (Opsiyonel)")
                        OutlinedTextField(
                            value = description,
                            onValueChange = { description = it },
                            placeholder = { Text("Eşya hakkında kısa bilgi ekleyin...") },
                            minLines = 2,
                            maxLines = 4,
                            shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = Color.White,
                                unfocusedContainerColor = Color.White
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    2 -> {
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
                                        text = "Güvenli Sahiplik Doğrulaması",
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaunTextDark
                                    )
                                }

                                Text(
                                    text = "Telefon numaranızı herkese açık paylaşmadan eşyanın gerçek sahibini doğrulamak için bir soru belirleyin. Gelen yanıtlar yalnızca size iletilir ve onay/red kararını siz verirsiniz.",
                                    fontSize = 13.sp,
                                    color = MaunTextMuted,
                                    lineHeight = 19.sp
                                )

                                if (selectedStatus == ItemStatus.AT_SECURITY) {
                                    OutlinedTextField(
                                        value = securityUnit,
                                        onValueChange = { securityUnit = it },
                                        label = { Text("Teslim Edilen Güvenlik / Danışma Birimi") },
                                        placeholder = { Text("Örn: Merkezi Kütüphane Danışma") },
                                        singleLine = true,
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }

                                OutlinedTextField(
                                    value = verificationQuestion,
                                    onValueChange = {
                                        verificationQuestion = it
                                        errorMessage = null
                                    },
                                    label = { Text("Doğrulama Sorusu *") },
                                    placeholder = { Text("Örn: Cüzdanın içindeki kartın rengi veya ayırt edici işareti nedir?") },
                                    minLines = 2,
                                    maxLines = 3,
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                    }

                    3 -> {
                        Text(
                            text = "İlan Önizlemesi",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaunTextDark
                        )
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                if (previewBitmap != null) {
                                    Image(
                                        bitmap = previewBitmap,
                                        contentDescription = "İlan Fotoğrafı",
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(160.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                    )
                                } else {
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = MaunRoseSoft,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(
                                            text = "Bu ilana fotoğraf eklenmedi. İsterseniz 1. adıma dönüp kamera veya galeriden fotoğraf ekleyebilirsiniz.",
                                            color = MaunCrimsonDark,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Medium,
                                            modifier = Modifier.padding(10.dp)
                                        )
                                    }
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = title.trim(),
                                        fontSize = 18.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaunTextDark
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
                                HorizontalDivider(color = MaunBorder)
                                SummaryRow("Doğrulama Sorusu", verificationQuestion.trim())
                                SummaryRow("Doğrulama Yöntemi", "Gelen yanıtı ilan sahibi inceleyip onaylar")
                            }
                        }
                    }
                }

                if (errorMessage != null) {
                    Text(
                        text = errorMessage!!,
                        color = MaunCrimson,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (step > 1) {
                        OutlinedButton(
                            onClick = {
                                step -= 1
                                errorMessage = null
                            },
                            modifier = Modifier
                                .weight(1f)
                                .height(52.dp),
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, MaunCrimson)
                        ) {
                            Text("Geri", color = MaunCrimson, fontWeight = FontWeight.SemiBold)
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
                            .weight(if (step > 1) 1.6f else 1f)
                            .height(52.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = MaunCrimson)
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
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold
                            )
                        } else {
                            Text(
                                text = if (step < 3) "Devam Et" else "İlanı Yayınla",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Icon(
                                imageVector = if (step < 3) Icons.AutoMirrored.Rounded.ArrowForward else Icons.Rounded.Check,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun StepIndicatorBar(currentStep: Int) {
    Surface(
        color = Color.White,
        shadowElevation = 2.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            StepDot(number = 1, label = "Bilgiler", active = currentStep >= 1, done = currentStep > 1)
            HorizontalDivider(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 8.dp),
                color = if (currentStep > 1) MaunCrimson else MaunBorder
            )
            StepDot(number = 2, label = "Doğrulama", active = currentStep >= 2, done = currentStep > 2)
            HorizontalDivider(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 8.dp),
                color = if (currentStep > 2) MaunCrimson else MaunBorder
            )
            StepDot(number = 3, label = "Yayınla", active = currentStep >= 3, done = false)
        }
    }
}

@Composable
private fun StepDot(number: Int, label: String, active: Boolean, done: Boolean) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(24.dp)
                .clip(CircleShape)
                .background(if (active) MaunCrimson else Color(0xFFE5E7EB)),
            contentAlignment = Alignment.Center
        ) {
            if (done) {
                Icon(
                    imageVector = Icons.Rounded.Check,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(14.dp)
                )
            } else {
                Text(
                    text = number.toString(),
                    color = if (active) Color.White else MaunTextMuted,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = label,
            fontSize = 12.sp,
            fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
            color = if (active) MaunTextDark else MaunTextMuted
        )
    }
}

@Composable
private fun StatusOptionButton(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(12.dp),
        color = if (selected) MaunCrimson else Color.White,
        border = if (selected) null else BorderStroke(1.dp, MaunBorder)
    ) {
        Row(
            modifier = Modifier.padding(vertical = 11.dp, horizontal = 6.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (selected) Color.White else MaunTextDark,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = label,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                color = if (selected) Color.White else MaunTextDark,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun CategoryTile(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .width(82.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(12.dp),
        color = if (selected) MaunRoseSoft else Color.White,
        border = BorderStroke(1.dp, if (selected) MaunCrimson else MaunBorder)
    ) {
        Column(
            modifier = Modifier.padding(vertical = 10.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (selected) MaunCrimson else MaunTextMuted,
                modifier = Modifier.size(22.dp)
            )
            Text(
                text = label,
                fontSize = 11.sp,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                color = if (selected) MaunCrimson else MaunTextDark,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun LocationToggleCard(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(12.dp),
        color = if (selected) MaunRoseSoft else Color.White,
        border = BorderStroke(1.2.dp, if (selected) MaunCrimson else MaunBorder)
    ) {
        Row(
            modifier = Modifier.padding(vertical = 12.dp, horizontal = 10.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (selected) MaunCrimson else MaunTextMuted,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = label,
                fontSize = 13.sp,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                color = if (selected) MaunCrimson else MaunTextDark
            )
        }
    }
}

@Composable
private fun SectionLabel(text: String) {
    Text(
        text = text,
        fontSize = 13.sp,
        fontWeight = FontWeight.Bold,
        color = MaunTextDark
    )
}

@Composable
private fun SummaryRow(label: String, value: String) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(text = label, fontSize = 11.sp, color = MaunTextMuted, fontWeight = FontWeight.Medium)
        Text(text = value, fontSize = 14.sp, color = MaunTextDark, fontWeight = FontWeight.Medium)
    }
}
