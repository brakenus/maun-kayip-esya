package com.brakenus.maunkayipesya.ui.map

import android.annotation.SuppressLint
import android.view.ViewGroup
import android.webkit.JavascriptInterface
import android.webkit.WebChromeClient
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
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
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Apartment
import androidx.compose.material.icons.rounded.Engineering
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material.icons.rounded.WifiOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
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
import androidx.compose.ui.viewinterop.AndroidView
import com.brakenus.maunkayipesya.model.ItemStatus
import com.brakenus.maunkayipesya.model.LocationScope
import com.brakenus.maunkayipesya.model.LostItem
import com.brakenus.maunkayipesya.model.MaunPresets
import com.brakenus.maunkayipesya.ui.theme.LatoFontFamily
import com.brakenus.maunkayipesya.ui.theme.MaunBackground
import com.brakenus.maunkayipesya.ui.theme.MaunOnSecondaryContainer
import com.brakenus.maunkayipesya.ui.theme.MaunOnTertiaryContainer
import com.brakenus.maunkayipesya.ui.theme.MaunOutlineVariant
import com.brakenus.maunkayipesya.ui.theme.MaunPrimary
import com.brakenus.maunkayipesya.ui.theme.MaunPrimaryContainer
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
import com.brakenus.maunkayipesya.ui.theme.StatusFoundBg
import com.brakenus.maunkayipesya.ui.theme.StatusFoundText
import com.brakenus.maunkayipesya.ui.theme.StatusLostBg
import com.brakenus.maunkayipesya.ui.theme.StatusLostText
import com.brakenus.maunkayipesya.ui.theme.StatusSecurityBg
import com.brakenus.maunkayipesya.ui.theme.StatusSecurityText
import org.json.JSONArray
import org.json.JSONObject
import java.util.Locale

private val MapCardShape = RoundedCornerShape(12.dp)
private val PillShape = RoundedCornerShape(999.dp)
private val HeaderBottomShape = RoundedCornerShape(bottomStart = 22.dp, bottomEnd = 22.dp)

private data class CampusLocationPin(
    val id: String,
    val name: String,
    val keyword: String,
    val latitude: Double,
    val longitude: Double
)

// Muş Alparslan Üniversitesi (MAUN) Güzeltepe Merkez Külliyesi gerçek koordinatları
private val maunCampusPins = listOf(
    CampusLocationPin("kutuphane", "Merkezi Kütüphane", "Kütüphane", 38.7704, 41.4247),
    CampusLocationPin("yemekhane", "Öğrenci Yemekhanesi", "Yemekhane", 38.7713, 41.4234),
    CampusLocationPin("muhendislik", "Mühendislik-Mimarlık Fak.", "Mühendislik", 38.7717, 41.4263),
    CampusLocationPin("spor", "Spor Salonu & Stadyum", "Spor", 38.7686, 41.4244),
    CampusLocationPin("giris", "Kampüs Yolu / Ana Giriş", "Kampüs Yolu", 38.7695, 41.4215)
)

private fun campusBuildingIcon(name: String): ImageVector = when {
    name.contains("Kütüphane", ignoreCase = true) -> Icons.AutoMirrored.Rounded.MenuBook
    name.contains("Yemekhane", ignoreCase = true) -> Icons.Rounded.Restaurant
    name.contains("Mühendislik", ignoreCase = true) -> Icons.Rounded.Engineering
    name.contains("Spor", ignoreCase = true) -> Icons.Rounded.FitnessCenter
    name.contains("Fakülte", ignoreCase = true) || name.contains("İİBF", ignoreCase = true) ->
        Icons.Rounded.School
    name.contains("Rektörlük", ignoreCase = true) || name.contains("Giriş", ignoreCase = true) ->
        Icons.Rounded.AccountBalance
    else -> Icons.Rounded.Apartment
}

private fun campusFilterKeyword(locationName: String): String = when {
    locationName.contains("Kütüphane", ignoreCase = true) -> "Kütüphane"
    locationName.contains("Yemekhane", ignoreCase = true) -> "Yemekhane"
    locationName.contains("Mühendislik", ignoreCase = true) -> "Mühendislik"
    locationName.contains("Eğitim", ignoreCase = true) -> "Eğitim"
    locationName.contains("Fen-Edebiyat", ignoreCase = true) -> "Fen-Edebiyat"
    locationName.contains("İİBF", ignoreCase = true) -> "İİBF"
    locationName.contains("Spor", ignoreCase = true) -> "Spor"
    locationName.contains("Rektörlük", ignoreCase = true) -> "Rektörlük"
    else -> locationName
}

private fun hasPrimarySecurityDesk(locationName: String): Boolean =
    locationName.contains("Kütüphane", ignoreCase = true) ||
        locationName.contains("İİBF", ignoreCase = true) ||
        locationName.contains("Rektörlük", ignoreCase = true) ||
        locationName.contains("Mühendislik", ignoreCase = true)

private fun matchesLocation(item: LostItem, locationName: String, trLocale: Locale): Boolean {
    val detail = item.locationDetail.lowercase(trLocale)
    val keyword = campusFilterKeyword(locationName).lowercase(trLocale)
    val fullName = locationName.lowercase(trLocale)
    if (detail.contains(keyword) || detail.contains(fullName)) return true
    if (locationName.contains("Rektörlük", ignoreCase = true) &&
        (detail.contains("ana giriş") || detail.contains("kampüs yolu"))
    ) {
        return true
    }
    return false
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun CampusMapScreen(
    items: List<LostItem>,
    isOnline: Boolean,
    onRetryConnection: () -> Unit,
    onLocationFilterClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val trLocale = remember { Locale.forLanguageTag("tr-TR") }
    var selectedPinId by rememberSaveable { mutableStateOf(maunCampusPins.first().id) }
    val selectedPin = remember(selectedPinId) {
        maunCampusPins.firstOrNull { it.id == selectedPinId } ?: maunCampusPins.first()
    }
    var isSatelliteMode by rememberSaveable { mutableStateOf(true) }
    var hasMapLoadError by remember { mutableStateOf(false) }
    var webViewRef by remember { mutableStateOf<WebView?>(null) }

    val activeCampusCount = remember(items) {
        items.count {
            it.status != ItemStatus.DELIVERED && it.locationScope == LocationScope.ON_CAMPUS
        }
    }

    LaunchedEffect(isOnline) {
        if (isOnline && hasMapLoadError) {
            hasMapLoadError = false
            webViewRef?.reload()
        }
    }

    val matchingItems = remember(items, selectedPin) {
        items.filter {
            it.locationDetail.lowercase(trLocale).contains(selectedPin.keyword.lowercase(trLocale))
        }
    }

    val pinsJson = remember(items) {
        val array = JSONArray()
        maunCampusPins.forEach { pin ->
            val pinItems = items.filter {
                it.locationDetail.lowercase(trLocale).contains(pin.keyword.lowercase(trLocale))
            }
            val activeCount = pinItems.count { it.status != ItemStatus.DELIVERED }
            val hasSecurity = pinItems.any { it.status == ItemStatus.AT_SECURITY }
            array.put(
                JSONObject().apply {
                    put("id", pin.id)
                    put("name", pin.name)
                    put("lat", pin.latitude)
                    put("lng", pin.longitude)
                    put("count", activeCount)
                    put("hasSecurity", hasSecurity)
                }
            )
        }
        array.toString()
    }

    val mapHtml = remember(pinsJson) { buildSelfContainedMaunMapHtml(pinsJson) }

    LaunchedEffect(pinsJson, webViewRef) {
        webViewRef?.evaluateJavascript("window.updatePins && window.updatePins($pinsJson);", null)
    }

    DisposableEffect(Unit) {
        onDispose {
            webViewRef?.stopLoading()
            webViewRef?.destroy()
            webViewRef = null
        }
    }

    val isLiveMapAvailable = isOnline && !hasMapLoadError

    Scaffold(
        modifier = modifier,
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
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .padding(end = 10.dp)
                    ) {
                        Text(
                            text = "Kampüs Haritası",
                            fontFamily = SoraFontFamily,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            fontSize = 20.sp,
                            lineHeight = 26.sp,
                            letterSpacing = (-0.3).sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = when {
                                !isLiveMapAvailable -> "$activeCampusCount aktif kampüs ilanı • Bina Rehberi"
                                isSatelliteMode -> "$activeCampusCount aktif kampüs ilanı • Uydu Hibrit"
                                else -> "$activeCampusCount aktif kampüs ilanı • Sokak Haritası"
                            },
                            fontFamily = LatoFontFamily,
                            color = Color.White.copy(alpha = 0.88f),
                            fontSize = 12.sp,
                            lineHeight = 16.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Surface(
                        shape = PillShape,
                        color = if (isLiveMapAvailable) MaunSecondaryContainer else MaunTertiaryContainer
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                imageVector = if (isLiveMapAvailable) Icons.Rounded.Wifi else Icons.Rounded.WifiOff,
                                contentDescription = null,
                                tint = if (isLiveMapAvailable) MaunOnSecondaryContainer else MaunOnTertiaryContainer,
                                modifier = Modifier.size(13.dp)
                            )
                            Text(
                                text = if (isLiveMapAvailable) "Çevrimiçi" else "Çevrimdışı",
                                fontFamily = LatoFontFamily,
                                fontSize = 11.sp,
                                lineHeight = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isLiveMapAvailable) MaunOnSecondaryContainer else MaunOnTertiaryContainer
                            )
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        if (!isLiveMapAvailable) {
            OfflineCampusDirectoryView(
                items = items,
                trLocale = trLocale,
                isOffline = !isOnline,
                onRetryClick = {
                    onRetryConnection()
                    if (isOnline) {
                        hasMapLoadError = false
                        webViewRef?.reload()
                    }
                },
                onLocationFilterClick = onLocationFilterClick,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            )
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .background(MaunBackground)
            ) {
                // Quick Campus Building Chips
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    maunCampusPins.forEach { pin ->
                        val isSelected = pin == selectedPin
                        val pinCount = remember(items, pin) {
                            items.count {
                                it.status != ItemStatus.DELIVERED &&
                                    it.locationDetail.lowercase(trLocale).contains(pin.keyword.lowercase(trLocale))
                            }
                        }
                        Surface(
                            modifier = Modifier
                                .clip(PillShape)
                                .clickable {
                                    selectedPinId = pin.id
                                    webViewRef?.evaluateJavascript(
                                        "window.focusPin('${pin.id}')",
                                        null
                                    )
                                },
                            shape = PillShape,
                            color = if (isSelected) MaunPrimaryContainer else MaunSurface,
                            border = if (isSelected) null else BorderStroke(1.dp, MaunOutlineVariant),
                            shadowElevation = 0.dp
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = pin.name,
                                    fontFamily = LatoFontFamily,
                                    fontSize = 12.sp,
                                    lineHeight = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSelected) Color.White else MaunTextDark,
                                    maxLines = 1
                                )
                                Surface(
                                    shape = PillShape,
                                    color = if (isSelected) MaunPrimary else MaunSurfaceContainer
                                ) {
                                    Text(
                                        text = "$pinCount",
                                        fontFamily = SplineMonoFontFamily,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = if (isSelected) Color.White else MaunPrimaryContainer,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                // 12.dp Bordered Interactive Map Card
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    shape = MapCardShape,
                    color = MaunSurfaceContainer,
                    border = BorderStroke(1.dp, MaunOutlineVariant),
                    shadowElevation = 0.dp
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(MapCardShape)
                    ) {
                        AndroidView(
                            modifier = Modifier.fillMaxSize(),
                            factory = { ctx ->
                                WebView(ctx).apply {
                                    layoutParams = ViewGroup.LayoutParams(
                                        ViewGroup.LayoutParams.MATCH_PARENT,
                                        ViewGroup.LayoutParams.MATCH_PARENT
                                    )
                                    settings.javaScriptEnabled = true
                                    settings.domStorageEnabled = true
                                    settings.cacheMode = WebSettings.LOAD_DEFAULT
                                    settings.mixedContentMode = WebSettings.MIXED_CONTENT_NEVER_ALLOW
                                    settings.loadsImagesAutomatically = true
                                    settings.blockNetworkImage = false
                                    webChromeClient = WebChromeClient()
                                    webViewClient = object : WebViewClient() {
                                        override fun onReceivedError(
                                            view: WebView?,
                                            request: WebResourceRequest?,
                                            error: WebResourceError?
                                        ) {
                                            if (request?.isForMainFrame == true) {
                                                hasMapLoadError = true
                                            }
                                        }
                                    }

                                    addJavascriptInterface(
                                        object {
                                            @JavascriptInterface
                                            fun onPinSelected(pinId: String) {
                                                post {
                                                    val found = maunCampusPins.firstOrNull { it.id == pinId }
                                                    if (found != null) {
                                                        selectedPinId = found.id
                                                    }
                                                }
                                            }
                                        },
                                        "MaunBridge"
                                    )

                                    loadDataWithBaseURL(
                                        "https://server.arcgisonline.com/",
                                        mapHtml,
                                        "text/html",
                                        "UTF-8",
                                        null
                                    )
                                    webViewRef = this
                                }
                            }
                        )

                        // Floating Map Layer / Zoom / Recenter Controls
                        Column(
                            modifier = Modifier
                                .align(Alignment.CenterEnd)
                                .padding(end = 10.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            horizontalAlignment = Alignment.End
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = if (isSatelliteMode) MaunPrimaryContainer else MaunSurface,
                                border = BorderStroke(
                                    1.dp,
                                    if (isSatelliteMode) MaunPrimary else MaunOutlineVariant
                                ),
                                shadowElevation = 2.dp
                            ) {
                                IconButton(
                                    onClick = {
                                        isSatelliteMode = !isSatelliteMode
                                        webViewRef?.evaluateJavascript(
                                            "window.setSatelliteMode($isSatelliteMode)",
                                            null
                                        )
                                    },
                                    modifier = Modifier.size(40.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Layers,
                                        contentDescription = "Uydu / Harita Değiştir",
                                        tint = if (isSatelliteMode) Color.White else MaunPrimaryContainer,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }

                            Surface(
                                shape = MapCardShape,
                                color = MaunSurface,
                                border = BorderStroke(1.dp, MaunOutlineVariant),
                                shadowElevation = 2.dp
                            ) {
                                Column {
                                    IconButton(
                                        onClick = {
                                            webViewRef?.evaluateJavascript("window.zoomInMap()", null)
                                        },
                                        modifier = Modifier.size(40.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Add,
                                            contentDescription = "Yakınlaştır",
                                            tint = MaunTextDark,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                    HorizontalDivider(
                                        modifier = Modifier.width(40.dp),
                                        color = MaunOutlineVariant
                                    )
                                    IconButton(
                                        onClick = {
                                            webViewRef?.evaluateJavascript("window.zoomOutMap()", null)
                                        },
                                        modifier = Modifier.size(40.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Remove,
                                            contentDescription = "Uzaklaştır",
                                            tint = MaunTextDark,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                            }

                            Surface(
                                shape = CircleShape,
                                color = MaunSurface,
                                border = BorderStroke(1.dp, MaunOutlineVariant),
                                shadowElevation = 2.dp
                            ) {
                                IconButton(
                                    onClick = {
                                        selectedPinId = maunCampusPins.first().id
                                        webViewRef?.evaluateJavascript("window.resetCampusView()", null)
                                    },
                                    modifier = Modifier.size(40.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.MyLocation,
                                        contentDescription = "MAUN Külliyesine Odakla",
                                        tint = MaunPrimaryContainer,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                // Bottom Selected Location Card
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                        .clip(MapCardShape)
                        .clickable { onLocationFilterClick(selectedPin.keyword) },
                    shape = MapCardShape,
                    colors = CardDefaults.cardColors(containerColor = MaunSurface),
                    border = BorderStroke(1.dp, MaunOutlineVariant),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Surface(
                                modifier = Modifier.size(42.dp),
                                shape = RoundedCornerShape(10.dp),
                                color = MaunSurfaceLow,
                                border = BorderStroke(1.dp, MaunOutlineVariant)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = campusBuildingIcon(selectedPin.name),
                                        contentDescription = null,
                                        tint = MaunPrimaryContainer,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                            }

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = selectedPin.name,
                                    fontFamily = SoraFontFamily,
                                    fontSize = 15.sp,
                                    lineHeight = 20.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaunTextDark,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                val lostCount = matchingItems.count { it.status == ItemStatus.LOST }
                                val foundCount = matchingItems.count { it.status == ItemStatus.FOUND }
                                val secCount = matchingItems.count { it.status == ItemStatus.AT_SECURITY }
                                if (matchingItems.isEmpty()) {
                                    Text(
                                        text = "Bu konumda henüz aktif ilan yok",
                                        fontFamily = LatoFontFamily,
                                        fontSize = 12.sp,
                                        color = MaunTextMuted
                                    )
                                } else {
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        if (lostCount > 0) {
                                            MiniCountPill("$lostCount Kayıp", StatusLostBg, StatusLostText)
                                        }
                                        if (foundCount > 0) {
                                            MiniCountPill("$foundCount Bulundu", StatusFoundBg, StatusFoundText)
                                        }
                                        if (secCount > 0) {
                                            MiniCountPill("$secCount Danışma", StatusSecurityBg, StatusSecurityText)
                                        }
                                        if (lostCount == 0 && foundCount == 0 && secCount == 0) {
                                            Text(
                                                text = "${matchingItems.size} kayıtlı ilan",
                                                fontFamily = LatoFontFamily,
                                                fontSize = 12.sp,
                                                color = MaunTextMuted
                                            )
                                        }
                                    }
                                }
                            }

                            Button(
                                onClick = { onLocationFilterClick(selectedPin.keyword) },
                                shape = PillShape,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaunPrimaryContainer,
                                    contentColor = Color.White
                                ),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                                modifier = Modifier.height(36.dp)
                            ) {
                                Text(
                                    text = "İlanları Gör",
                                    fontFamily = LatoFontFamily,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                    contentDescription = null,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MiniCountPill(
    label: String,
    backgroundColor: Color,
    contentColor: Color
) {
    Surface(
        shape = PillShape,
        color = backgroundColor
    ) {
        Text(
            text = label,
            fontFamily = LatoFontFamily,
            fontSize = 10.sp,
            lineHeight = 13.sp,
            fontWeight = FontWeight.Bold,
            color = contentColor,
            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
        )
    }
}

@Composable
private fun OfflineCampusDirectoryView(
    items: List<LostItem>,
    trLocale: Locale,
    isOffline: Boolean,
    onRetryClick: () -> Unit,
    onLocationFilterClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .background(MaunBackground)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Offline Status Banner Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = MapCardShape,
            colors = CardDefaults.cardColors(containerColor = MaunSurface),
            border = BorderStroke(1.dp, MaunOutlineVariant),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Surface(
                        modifier = Modifier.size(44.dp),
                        shape = CircleShape,
                        color = MaunTertiaryContainer,
                        border = BorderStroke(1.dp, StatusAmber.copy(alpha = 0.35f))
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.WifiOff,
                                contentDescription = null,
                                tint = MaunOnTertiaryContainer,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isOffline) "Canlı Harita Çevrimdışı" else "Harita Karoları Yüklenemedi",
                            fontFamily = SoraFontFamily,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaunTextDark
                        )
                        Text(
                            text = "Uydu haritası için internet gerekir. Aşağıdaki kampüs binalarından ilanları filtrelemeye devam edebilirsin.",
                            fontFamily = LatoFontFamily,
                            fontSize = 12.sp,
                            color = MaunTextMuted,
                            lineHeight = 17.sp
                        )
                    }
                }

                Button(
                    onClick = onRetryClick,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(42.dp),
                    shape = PillShape,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaunPrimaryContainer,
                        contentColor = Color.White
                    )
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = null,
                        modifier = Modifier.size(17.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Bağlantıyı Tekrar Dene",
                        fontFamily = LatoFontFamily,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        // Section Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "MAUN Bina Rehberi",
                fontFamily = SoraFontFamily,
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold,
                color = MaunTextDark
            )
            Surface(
                shape = PillShape,
                color = MaunSurfaceContainer,
                border = BorderStroke(1.dp, MaunOutlineVariant)
            ) {
                Text(
                    text = "${MaunPresets.campusLocations.size} Nokta",
                    fontFamily = SplineMonoFontFamily,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                    color = MaunTextMuted,
                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                )
            }
        }

        // Offline Campus Building Directory from MaunPresets.campusLocations
        MaunPresets.campusLocations.forEach { locationName ->
            val filterKeyword = campusFilterKeyword(locationName)
            val matching = items.filter { matchesLocation(it, locationName, trLocale) }
            val activeCount = matching.count { it.status != ItemStatus.DELIVERED }
            val securityCount = matching.count { it.status == ItemStatus.AT_SECURITY }
            val hasDesk = hasPrimarySecurityDesk(locationName)

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(MapCardShape)
                    .clickable { onLocationFilterClick(filterKeyword) },
                shape = MapCardShape,
                colors = CardDefaults.cardColors(containerColor = MaunSurface),
                border = BorderStroke(1.dp, MaunOutlineVariant),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        modifier = Modifier.size(42.dp),
                        shape = RoundedCornerShape(10.dp),
                        color = MaunSurfaceLow,
                        border = BorderStroke(1.dp, MaunOutlineVariant)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = campusBuildingIcon(locationName),
                                contentDescription = null,
                                tint = MaunPrimaryContainer,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = locationName,
                            fontFamily = SoraFontFamily,
                            fontSize = 14.sp,
                            lineHeight = 19.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaunTextDark,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = if (activeCount > 0) "$activeCount aktif ilan" else "Aktif ilan yok",
                                fontFamily = if (activeCount > 0) SplineMonoFontFamily else LatoFontFamily,
                                fontSize = 11.sp,
                                fontWeight = if (activeCount > 0) FontWeight.Medium else FontWeight.Normal,
                                color = if (activeCount > 0) MaunSecondary else MaunTextMuted
                            )

                            if (securityCount > 0 || hasDesk) {
                                Surface(
                                    shape = PillShape,
                                    color = MaunTertiaryContainer
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Security,
                                            contentDescription = null,
                                            tint = MaunOnTertiaryContainer,
                                            modifier = Modifier.size(10.dp)
                                        )
                                        Text(
                                            text = if (securityCount > 0) "$securityCount Danışmada" else "Danışma",
                                            fontFamily = LatoFontFamily,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = MaunOnTertiaryContainer
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Surface(
                        modifier = Modifier
                            .clip(PillShape)
                            .clickable { onLocationFilterClick(filterKeyword) },
                        shape = PillShape,
                        color = if (activeCount > 0) MaunPrimaryContainer else MaunSurfaceLow,
                        border = if (activeCount > 0) null else BorderStroke(1.dp, MaunOutlineVariant)
                    ) {
                        Text(
                            text = "İlanları Gör",
                            fontFamily = LatoFontFamily,
                            fontSize = 11.sp,
                            lineHeight = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (activeCount > 0) Color.White else MaunPrimaryContainer,
                            modifier = Modifier.padding(horizontal = 11.dp, vertical = 7.dp)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(6.dp))
    }
}

/**
 * Harici CDN (unpkg/cdnjs) gerektirmeyen, tamamen kendi içinde çalışan
 * Web Mercator Uydu Hibrit & Sokak Haritası motoru.
 */
private fun buildSelfContainedMaunMapHtml(pinsJson: String): String = """
<!DOCTYPE html>
<html>
<head>
<meta charset="utf-8" />
<meta name="viewport" content="width=device-width, initial-scale=1.0, maximum-scale=1.0, user-scalable=no" />
<style>
  * { box-sizing: border-box; -webkit-tap-highlight-color: transparent; }
  html, body { margin: 0; padding: 0; width: 100%; height: 100%; overflow: hidden; background: #F7EBEC; touch-action: none; }
  #viewport { position: relative; width: 100%; height: 100%; overflow: hidden; }
  #tiles, #overlays, #pins { position: absolute; inset: 0; pointer-events: none; }
  #pins { pointer-events: auto; }
  .tile { position: absolute; width: 256px; height: 256px; user-select: none; -webkit-user-drag: none; }
  .pin-btn {
    position: absolute; transform: translate(-50%, -65%);
    display: flex; flex-direction: column; align-items: center;
    cursor: pointer; z-index: 10;
  }
  .pin-dot {
    position: relative;
    width: 32px; height: 32px; border-radius: 50%;
    background: #8C0025; border: 2.5px solid #FFF8F7;
    box-shadow: 0 3px 10px rgba(32, 26, 27, 0.35);
    display: flex; align-items: center; justify-content: center;
    color: #FFFFFF; font: 700 12px/1 sans-serif;
    transition: transform 0.12s ease-out, background 0.12s ease-out;
  }
  .pin-btn.active .pin-dot {
    background: #006B57;
    border-color: #97F4D9;
    transform: scale(1.18);
  }
  .pin-sec-dot {
    position: absolute; top: -2px; right: -2px;
    width: 9px; height: 9px; border-radius: 50%;
    background: #D97707; border: 1.5px solid #FFF8F7;
  }
  .pin-lbl {
    margin-top: 4px; padding: 3px 8px; border-radius: 999px;
    background: rgba(32, 26, 27, 0.88); color: #FFF8F7;
    border: 1px solid rgba(225, 190, 191, 0.45);
    font: 700 10px/1.2 sans-serif; white-space: nowrap;
  }
  .pin-btn.active .pin-lbl {
    background: #006B57; color: #FFFFFF; border-color: #97F4D9;
  }
  #credit {
    position: absolute; left: 8px; bottom: 8px; z-index: 5;
    background: rgba(32, 26, 27, 0.65); color: #FFF8F7;
    padding: 2px 7px; border-radius: 999px; font: 500 9px sans-serif;
    pointer-events: none;
  }
</style>
</head>
<body>
<div id="viewport">
  <div id="tiles"></div>
  <div id="overlays"></div>
  <div id="pins"></div>
  <div id="credit">MAUN • Esri Satellite &amp; OSM</div>
</div>
<script>
(function() {
  var TILE_SIZE = 256;
  var centerLat = 38.7704;
  var centerLng = 41.4247;
  var zoom = 16;
  var minZoom = 13;
  var maxZoom = 18;
  var satelliteMode = true;
  var pins = $pinsJson;
  var activeId = pins.length > 0 ? pins[0].id : '';

  var viewport = document.getElementById('viewport');
  var tilesEl = document.getElementById('tiles');
  var overlaysEl = document.getElementById('overlays');
  var pinsEl = document.getElementById('pins');

  function project(lat, lng, z) {
    var scale = TILE_SIZE * Math.pow(2, z);
    var x = (lng + 180) / 360 * scale;
    var rad = lat * Math.PI / 180;
    var y = (1 - Math.log(Math.tan(rad) + 1 / Math.cos(rad)) / Math.PI) / 2 * scale;
    return { x: x, y: y };
  }

  function unproject(px, py, z) {
    var scale = TILE_SIZE * Math.pow(2, z);
    var lng = px / scale * 360 - 180;
    var n = Math.PI - 2 * Math.PI * py / scale;
    var lat = 180 / Math.PI * Math.atan(0.5 * (Math.exp(n) - Math.exp(-n)));
    return { lat: lat, lng: lng };
  }

  function baseTileUrl(z, x, y) {
    if (satelliteMode) {
      return 'https://server.arcgisonline.com/ArcGIS/rest/services/World_Imagery/MapServer/tile/' + z + '/' + y + '/' + x;
    }
    var sub = ['a', 'b', 'c'][Math.abs(x + y) % 3];
    return 'https://' + sub + '.basemaps.cartocdn.com/rastertiles/voyager/' + z + '/' + x + '/' + y + '.png';
  }

  function labelTileUrl(z, x, y) {
    return 'https://server.arcgisonline.com/ArcGIS/rest/services/Reference/World_Boundaries_and_Places/MapServer/tile/' + z + '/' + y + '/' + x;
  }

  function roadTileUrl(z, x, y) {
    return 'https://server.arcgisonline.com/ArcGIS/rest/services/Reference/World_Transportation/MapServer/tile/' + z + '/' + y + '/' + x;
  }

  var tileCache = {};
  function render() {
    var w = viewport.clientWidth || window.innerWidth || 360;
    var h = viewport.clientHeight || window.innerHeight || 640;
    var c = project(centerLat, centerLng, zoom);
    var topLeftX = c.x - w / 2;
    var topLeftY = c.y - h / 2;

    var startCol = Math.floor(topLeftX / TILE_SIZE);
    var endCol = Math.floor((topLeftX + w) / TILE_SIZE);
    var startRow = Math.floor(topLeftY / TILE_SIZE);
    var endRow = Math.floor((topLeftY + h) / TILE_SIZE);
    var maxTile = Math.pow(2, zoom);

    var needed = {};
    for (var col = startCol; col <= endCol; col++) {
      for (var row = startRow; row <= endRow; row++) {
        if (row < 0 || row >= maxTile) continue;
        var normCol = ((col % maxTile) + maxTile) % maxTile;
        var left = Math.round(col * TILE_SIZE - topLeftX);
        var top = Math.round(row * TILE_SIZE - topLeftY);

        var bKey = (satelliteMode ? 'sat:' : 'str:') + zoom + ':' + normCol + ':' + row;
        needed[bKey] = true;
        if (!tileCache[bKey]) {
          var img = document.createElement('img');
          img.className = 'tile';
          img.src = baseTileUrl(zoom, normCol, row);
          tilesEl.appendChild(img);
          tileCache[bKey] = img;
        }
        tileCache[bKey].style.left = left + 'px';
        tileCache[bKey].style.top = top + 'px';

        if (satelliteMode) {
          var rKey = 'rd:' + zoom + ':' + normCol + ':' + row;
          needed[rKey] = true;
          if (!tileCache[rKey]) {
            var rImg = document.createElement('img');
            rImg.className = 'tile';
            rImg.src = roadTileUrl(zoom, normCol, row);
            overlaysEl.appendChild(rImg);
            tileCache[rKey] = rImg;
          }
          tileCache[rKey].style.left = left + 'px';
          tileCache[rKey].style.top = top + 'px';

          var lKey = 'lb:' + zoom + ':' + normCol + ':' + row;
          needed[lKey] = true;
          if (!tileCache[lKey]) {
            var lImg = document.createElement('img');
            lImg.className = 'tile';
            lImg.src = labelTileUrl(zoom, normCol, row);
            overlaysEl.appendChild(lImg);
            tileCache[lKey] = lImg;
          }
          tileCache[lKey].style.left = left + 'px';
          tileCache[lKey].style.top = top + 'px';
        }
      }
    }

    Object.keys(tileCache).forEach(function(k) {
      if (!needed[k]) {
        if (tileCache[k].parentNode) tileCache[k].parentNode.removeChild(tileCache[k]);
        delete tileCache[k];
      }
    });

    pins.forEach(function(p) {
      var pt = project(p.lat, p.lng, zoom);
      var el = document.getElementById('pin-' + p.id);
      var secBadge = p.hasSecurity ? '<span class="pin-sec-dot"></span>' : '';
      var content = '<div class="pin-dot">' + (p.count > 0 ? p.count : '•') + secBadge + '</div><div class="pin-lbl">' + p.name + '</div>';
      if (!el) {
        el = document.createElement('div');
        el.id = 'pin-' + p.id;
        el.className = 'pin-btn';
        el.innerHTML = content;
        el.addEventListener('click', function(ev) {
          ev.stopPropagation();
          activeId = p.id;
          centerLat = p.lat;
          centerLng = p.lng;
          if (zoom < 17) zoom = 17;
          render();
          if (window.MaunBridge) window.MaunBridge.onPinSelected(p.id);
        });
        pinsEl.appendChild(el);
      } else {
        el.innerHTML = content;
      }
      el.className = p.id === activeId ? 'pin-btn active' : 'pin-btn';
      el.style.left = Math.round(pt.x - topLeftX) + 'px';
      el.style.top = Math.round(pt.y - topLeftY) + 'px';
    });
  }

  var dragging = false, lastX = 0, lastY = 0, pinchDist = 0;
  viewport.addEventListener('touchstart', function(e) {
    if (e.touches.length === 1) {
      dragging = true;
      lastX = e.touches[0].clientX;
      lastY = e.touches[0].clientY;
    } else if (e.touches.length === 2) {
      dragging = false;
      var dx = e.touches[0].clientX - e.touches[1].clientX;
      var dy = e.touches[0].clientY - e.touches[1].clientY;
      pinchDist = Math.hypot(dx, dy);
    }
  }, { passive: true });

  viewport.addEventListener('touchmove', function(e) {
    if (e.touches.length === 1 && dragging) {
      var nx = e.touches[0].clientX;
      var ny = e.touches[0].clientY;
      var c = project(centerLat, centerLng, zoom);
      var next = unproject(c.x - (nx - lastX), c.y - (ny - lastY), zoom);
      centerLat = next.lat;
      centerLng = next.lng;
      lastX = nx;
      lastY = ny;
      render();
    } else if (e.touches.length === 2 && pinchDist > 0) {
      var dx = e.touches[0].clientX - e.touches[1].clientX;
      var dy = e.touches[0].clientY - e.touches[1].clientY;
      var nd = Math.hypot(dx, dy);
      if (nd - pinchDist > 55 && zoom < maxZoom) {
        zoom += 1;
        pinchDist = nd;
        render();
      } else if (pinchDist - nd > 55 && zoom > minZoom) {
        zoom -= 1;
        pinchDist = nd;
        render();
      }
    }
  }, { passive: true });

  viewport.addEventListener('touchend', function() { dragging = false; pinchDist = 0; });

  window.updatePins = function(nextPins) {
    if (Array.isArray(nextPins)) {
      pins = nextPins;
      render();
    }
  };

  window.focusPin = function(id) {
    var found = pins.find(function(p) { return p.id === id; });
    if (found) {
      activeId = id;
      centerLat = found.lat;
      centerLng = found.lng;
      if (zoom < 17) zoom = 17;
      render();
    }
  };

  window.setSatelliteMode = function(sat) {
    satelliteMode = !!sat;
    render();
  };

  window.zoomInMap = function() {
    if (zoom < maxZoom) { zoom += 1; render(); }
  };

  window.zoomOutMap = function() {
    if (zoom > minZoom) { zoom -= 1; render(); }
  };

  window.resetCampusView = function() {
    activeId = pins.length > 0 ? pins[0].id : '';
    centerLat = 38.7704;
    centerLng = 41.4247;
    zoom = 16;
    render();
  };

  window.addEventListener('resize', render);
  render();
})();
</script>
</body>
</html>
""".trimIndent()
