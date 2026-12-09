package com.brakenus.maunkayipesya.ui.home

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.FactCheck
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.Apartment
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CloudUpload
import androidx.compose.material.icons.rounded.Engineering
import androidx.compose.material.icons.rounded.LocalLibrary
import androidx.compose.material.icons.rounded.LocationCity
import androidx.compose.material.icons.rounded.NotificationsNone
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SportsBasketball
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.brakenus.maunkayipesya.data.InMemoryItemRepository
import com.brakenus.maunkayipesya.data.UserProfile
import com.brakenus.maunkayipesya.model.ItemStatus
import com.brakenus.maunkayipesya.model.LostItem
import com.brakenus.maunkayipesya.model.MaunPresets
import com.brakenus.maunkayipesya.ui.components.LostItemGridCard
import com.brakenus.maunkayipesya.ui.theme.LatoFontFamily
import com.brakenus.maunkayipesya.ui.theme.MaunBackground
import com.brakenus.maunkayipesya.ui.theme.MaunKayipEsyaTheme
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
import com.brakenus.maunkayipesya.ui.theme.StatusAmber
import com.brakenus.maunkayipesya.ui.theme.StatusDeliveredBg
import com.brakenus.maunkayipesya.ui.theme.StatusDeliveredText
import com.brakenus.maunkayipesya.ui.theme.StatusFoundBg
import com.brakenus.maunkayipesya.ui.theme.StatusFoundText
import com.brakenus.maunkayipesya.ui.theme.StatusLostBg
import com.brakenus.maunkayipesya.ui.theme.StatusLostText
import com.brakenus.maunkayipesya.ui.theme.StatusSecurityBg
import com.brakenus.maunkayipesya.ui.theme.StatusSecurityText
import java.util.Locale

private val PillShape = RoundedCornerShape(999.dp)

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun HomeScreen(
    currentUser: UserProfile,
    items: List<LostItem>,
    pendingClaimsCount: Int = 0,
    pendingSyncCount: Int = 0,
    isSyncing: Boolean = false,
    onQuickCreateClick: (ItemStatus) -> Unit,
    onItemClick: (LostItem) -> Unit,
    onExploreCatalogClick: () -> Unit,
    onOpenStatusInCatalog: (ItemStatus) -> Unit,
    onOpenBuildingInCatalog: (String) -> Unit,
    onOpenClaims: () -> Unit = {},
    onRefreshClick: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    var showNotificationsInfo by rememberSaveable { mutableStateOf(false) }
    var showBuildingFilterSheet by rememberSaveable { mutableStateOf(false) }
    var sheetSelectedBuilding by rememberSaveable { mutableStateOf("") }
    val trLocale = remember { Locale.forLanguageTag("tr-TR") }

    val lostCount = remember(items) { items.count { it.status == ItemStatus.LOST } }
    val foundCount = remember(items) { items.count { it.status == ItemStatus.FOUND } }
    val securityCount = remember(items) { items.count { it.status == ItemStatus.AT_SECURITY } }
    val deliveredCount = remember(items) { items.count { it.status == ItemStatus.DELIVERED } }

    val activeItems = remember(items) {
        items.filter { it.status != ItemStatus.DELIVERED }
    }

    val showcaseItems = remember(activeItems) {
        val withPhoto = activeItems.filter { it.photoUrl.isNotBlank() || it.photoPath.isNotBlank() }
        val withoutPhoto = activeItems.filter { it.photoUrl.isBlank() && it.photoPath.isBlank() }
        (withPhoto + withoutPhoto).take(6)
    }

    val showcaseRows = remember(showcaseItems) {
        showcaseItems.chunked(2)
    }

    val buildingStats = remember(activeItems) {
        MaunPresets.campusLocations.map { building ->
            val key = building.lowercase(trLocale).replace(".", "")
            val count = activeItems.count { item ->
                val detail = item.locationDetail.lowercase(trLocale)
                val unit = item.securityUnit.lowercase(trLocale)
                detail.contains(key) ||
                    unit.contains(key) ||
                    (key.contains("kütüphane") && (detail.contains("kütüphane") || unit.contains("kütüphane"))) ||
                    (key.contains("yemekhane") && detail.contains("yemekhane")) ||
                    (key.contains("mühendislik") && detail.contains("mühendislik")) ||
                    (key.contains("eğitim") && detail.contains("eğitim")) ||
                    (key.contains("fen-edebiyat") && detail.contains("fen")) ||
                    (key.contains("rektörlük") && (detail.contains("rektörlük") || detail.contains("giriş")))
            }
            building to count
        }.sortedByDescending { it.second }
    }

    val firstName = remember(currentUser.fullName) {
        currentUser.fullName.trim().substringBefore(" ").ifBlank { "MAUN Üyesi" }
    }

    if (showNotificationsInfo) {
        AlertDialog(
            onDismissRequest = { showNotificationsInfo = false },
            containerColor = MaunSurface,
            shape = RoundedCornerShape(16.dp),
            title = {
                Text(
                    text = "Kampüs Bildirimleri",
                    fontFamily = SoraFontFamily,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaunTextDark
                )
            },
            text = {
                Text(
                    text = "Şu anda kampüste ${activeItems.size} aktif kayıp/bulunan ilanı, " +
                        "$deliveredCount sahibine kavuşan eşya ve ilanlarınıza gelen " +
                        "$pendingClaimsCount bekleyen sahiplik talebi bulunuyor.",
                    fontFamily = LatoFontFamily,
                    fontSize = 14.sp,
                    lineHeight = 20.sp,
                    color = MaunTextMuted
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showNotificationsInfo = false
                        onOpenClaims()
                    }
                ) {
                    Text(
                        text = "Talepleri Gör",
                        fontFamily = LatoFontFamily,
                        color = MaunPrimaryContainer,
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { showNotificationsInfo = false }) {
                    Text(
                        text = "Kapat",
                        fontFamily = LatoFontFamily,
                        color = MaunTextMuted,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        )
    }

    if (showBuildingFilterSheet) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { showBuildingFilterSheet = false },
            sheetState = sheetState,
            containerColor = MaunSurface,
            shape = RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp),
            dragHandle = {
                Box(
                    modifier = Modifier
                        .padding(top = 12.dp, bottom = 6.dp)
                        .width(40.dp)
                        .height(4.dp)
                        .clip(PillShape)
                        .background(MaunOutlineVariant)
                )
            }
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Hızlı Filtre",
                        fontFamily = SoraFontFamily,
                        fontSize = 18.sp,
                        lineHeight = 24.sp,
                        letterSpacing = (-0.2).sp,
                        fontWeight = FontWeight.Bold,
                        color = MaunTextDark
                    )
                    Surface(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .clickable { showBuildingFilterSheet = false },
                        shape = CircleShape,
                        color = MaunSurfaceContainer
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Kapat",
                                tint = MaunTextDark,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Kampüs Noktası",
                        fontFamily = LatoFontFamily,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaunTextDark
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        QuickFilterSheetChip(
                            label = "Tümü (${activeItems.size})",
                            selected = sheetSelectedBuilding.isBlank(),
                            onClick = { sheetSelectedBuilding = "" }
                        )
                        buildingStats.forEach { (building, activeCount) ->
                            val chipLabel = if (activeCount > 0) "$building ($activeCount)" else building
                            QuickFilterSheetChip(
                                label = chipLabel,
                                selected = sheetSelectedBuilding == building,
                                onClick = {
                                    sheetSelectedBuilding = if (sheetSelectedBuilding == building) "" else building
                                }
                            )
                        }
                    }
                }

                Button(
                    onClick = {
                        showBuildingFilterSheet = false
                        if (sheetSelectedBuilding.isBlank()) {
                            onExploreCatalogClick()
                        } else {
                            onOpenBuildingInCatalog(sheetSelectedBuilding)
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    shape = PillShape,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaunPrimaryContainer,
                        contentColor = Color.White
                    )
                ) {
                    Text(
                        text = "Sonuçları Göster",
                        fontFamily = LatoFontFamily,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaunBackground),
        contentPadding = PaddingValues(bottom = 28.dp)
    ) {
        // 1. Compact Vibrant Crimson Header
        item {
            DashboardHeader(
                firstName = firstName,
                role = currentUser.role,
                pendingClaimsCount = pendingClaimsCount,
                pendingSyncCount = pendingSyncCount,
                isSyncing = isSyncing,
                onRefreshClick = onRefreshClick,
                onNotificationClick = {
                    if (pendingClaimsCount > 0) {
                        onOpenClaims()
                    } else {
                        showNotificationsInfo = true
                    }
                },
                onSearchBarClick = onExploreCatalogClick,
                onFilterClick = {
                    sheetSelectedBuilding = ""
                    showBuildingFilterSheet = true
                }
            )
        }

        // Priority Alert: Pending Claims
        if (pendingClaimsCount > 0) {
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 16.dp, end = 16.dp, top = 14.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .clickable(onClick = onOpenClaims),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = MaunSurfaceLow),
                    border = BorderStroke(1.dp, MaunPrimaryContainer.copy(alpha = 0.28f)),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = MaunPrimaryContainer,
                            modifier = Modifier.size(34.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.FactCheck,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "$pendingClaimsCount Bekleyen Sahiplik Talebi",
                                fontFamily = SoraFontFamily,
                                color = MaunPrimary,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = "İlanlarınıza gelen doğrulama yanıtlarını inceleyin.",
                                fontFamily = LatoFontFamily,
                                color = MaunTextMuted,
                                fontSize = 12.sp
                            )
                        }
                        Icon(
                            imageVector = Icons.Rounded.ChevronRight,
                            contentDescription = null,
                            tint = MaunPrimaryContainer,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }

        // Priority Alert: Pending Offline Sync
        if (pendingSyncCount > 0) {
            item {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 16.dp, end = 16.dp, top = 10.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .clickable(onClick = onRefreshClick),
                    shape = RoundedCornerShape(12.dp),
                    color = MaunTertiaryContainer,
                    border = BorderStroke(1.dp, StatusAmber.copy(alpha = 0.35f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CloudUpload,
                            contentDescription = null,
                            tint = MaunOnTertiaryContainer,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "$pendingSyncCount çevrimdışı ilan senkronize bekliyor • Şimdi aktar",
                            fontFamily = LatoFontFamily,
                            color = MaunOnTertiaryContainer,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        // 2. Canlı Kampüs Özeti (Single White Bordered Card with 4 Tinted Tiles)
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp, end = 16.dp, top = 16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Canlı Kampüs Özeti",
                        fontFamily = SoraFontFamily,
                        fontSize = 15.sp,
                        lineHeight = 20.sp,
                        letterSpacing = (-0.1).sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaunTextDark
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(7.dp)
                                .background(
                                    color = if (isSyncing) StatusAmber else MaunSecondary,
                                    shape = CircleShape
                                )
                        )
                        Text(
                            text = if (isSyncing) "Yenileniyor" else "Güncel",
                            fontFamily = LatoFontFamily,
                            fontSize = 11.sp,
                            lineHeight = 14.sp,
                            letterSpacing = 0.2.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isSyncing) StatusAmber else MaunSecondary
                        )
                    }
                }

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = MaunSurface),
                    border = BorderStroke(1.dp, MaunOutlineVariant),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(8.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        CampusStatTile(
                            count = lostCount,
                            label = "Kayıp",
                            bgColor = StatusLostBg,
                            contentColor = StatusLostText,
                            onClick = { onOpenStatusInCatalog(ItemStatus.LOST) },
                            modifier = Modifier.weight(1f)
                        )
                        CampusStatTile(
                            count = foundCount,
                            label = "Bulundu",
                            bgColor = StatusFoundBg,
                            contentColor = StatusFoundText,
                            onClick = { onOpenStatusInCatalog(ItemStatus.FOUND) },
                            modifier = Modifier.weight(1f)
                        )
                        CampusStatTile(
                            count = securityCount,
                            label = "Danışma",
                            bgColor = StatusSecurityBg,
                            contentColor = StatusSecurityText,
                            onClick = { onOpenStatusInCatalog(ItemStatus.AT_SECURITY) },
                            modifier = Modifier.weight(1f)
                        )
                        CampusStatTile(
                            count = deliveredCount,
                            label = "Kavuşan",
                            bgColor = StatusDeliveredBg,
                            contentColor = StatusDeliveredText,
                            onClick = { onOpenStatusInCatalog(ItemStatus.DELIVERED) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        // 3. Two-Column Quick Actions (Eşyam Kayıp / Eşya Buldum)
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp, end = 16.dp, top = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                QuickActionCard(
                    title = "Eşyam Kayıp",
                    subtitle = "Hızlı kayıp ilanı aç",
                    icon = Icons.Rounded.Search,
                    cardBg = MaunSurfaceLow,
                    borderColor = MaunOutlineVariant,
                    iconBoxBg = MaunPrimaryContainer,
                    arrowTint = MaunPrimaryContainer,
                    arrowBorderColor = MaunOutlineVariant,
                    onClick = { onQuickCreateClick(ItemStatus.LOST) },
                    modifier = Modifier.weight(1f)
                )
                QuickActionCard(
                    title = "Eşya Buldum",
                    subtitle = "Fotoğraflı paylaş",
                    icon = Icons.Rounded.CameraAlt,
                    cardBg = MaunSecondaryContainer.copy(alpha = 0.35f),
                    borderColor = MaunSecondary.copy(alpha = 0.25f),
                    iconBoxBg = MaunSecondary,
                    arrowTint = MaunSecondary,
                    arrowBorderColor = MaunSecondary.copy(alpha = 0.25f),
                    onClick = { onQuickCreateClick(ItemStatus.FOUND) },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // 4. Kampüs Noktaları (Horizontal Pill Chips + Tüm Noktalar Sheet Trigger)
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 20.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Kampüs Noktaları",
                        fontFamily = SoraFontFamily,
                        fontSize = 15.sp,
                        lineHeight = 20.sp,
                        letterSpacing = (-0.1).sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaunTextDark
                    )
                    Surface(
                        modifier = Modifier
                            .clip(PillShape)
                            .clickable {
                                sheetSelectedBuilding = ""
                                showBuildingFilterSheet = true
                            },
                        shape = PillShape,
                        color = MaunSurfaceContainer
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Tune,
                                contentDescription = null,
                                tint = MaunPrimaryContainer,
                                modifier = Modifier.size(13.dp)
                            )
                            Text(
                                text = "Tüm Noktalar",
                                fontFamily = LatoFontFamily,
                                fontSize = 11.sp,
                                lineHeight = 14.sp,
                                letterSpacing = 0.2.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaunTextDark
                            )
                        }
                    }
                }

                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    item(key = "campus_all") {
                        Surface(
                            modifier = Modifier
                                .clip(PillShape)
                                .clickable(onClick = onExploreCatalogClick),
                            shape = PillShape,
                            color = MaunPrimaryContainer
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Text(
                                    text = "Tümü",
                                    fontFamily = LatoFontFamily,
                                    fontSize = 12.sp,
                                    lineHeight = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                                Text(
                                    text = activeItems.size.toString(),
                                    fontFamily = LatoFontFamily,
                                    fontSize = 11.sp,
                                    lineHeight = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White.copy(alpha = 0.9f),
                                    style = TextStyle(fontFeatureSettings = "tnum")
                                )
                            }
                        }
                    }

                    items(buildingStats, key = { it.first }) { (building, activeCount) ->
                        CampusPointPill(
                            label = shortBuildingName(building),
                            icon = buildingIcon(building),
                            activeCount = activeCount,
                            onClick = { onOpenBuildingInCatalog(building) }
                        )
                    }
                }
            }
        }

        // 5. Sahibini Bekleyenler Header
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp, end = 16.dp, top = 20.dp, bottom = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Sahibini Bekleyenler (${activeItems.size})",
                    fontFamily = SoraFontFamily,
                    fontSize = 15.sp,
                    lineHeight = 20.sp,
                    letterSpacing = (-0.1).sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaunTextDark
                )
                Row(
                    modifier = Modifier
                        .clip(PillShape)
                        .clickable(onClick = onExploreCatalogClick)
                        .padding(horizontal = 6.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = "Katalog (${items.size})",
                        fontFamily = LatoFontFamily,
                        fontSize = 12.sp,
                        lineHeight = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaunPrimaryContainer,
                        style = TextStyle(fontFeatureSettings = "tnum")
                    )
                    Icon(
                        imageVector = Icons.Rounded.ChevronRight,
                        contentDescription = null,
                        tint = MaunPrimaryContainer,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }

        // 6. Sahibini Bekleyenler — 2-Column Compact Photo Grid (up to 6 items)
        if (showcaseItems.isEmpty()) {
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = MaunSurface),
                    border = BorderStroke(1.dp, MaunOutlineVariant),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = null,
                            tint = MaunSecondary,
                            modifier = Modifier.size(28.dp)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Bekleyen aktif ilan yok!",
                                fontFamily = SoraFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 14.sp,
                                color = MaunTextDark
                            )
                            Text(
                                text = "Yeni kayıp veya bulunan eşya bildirimi oluşturabilir ya da arşivi katalogdan inceleyebilirsin.",
                                fontFamily = LatoFontFamily,
                                fontSize = 12.sp,
                                color = MaunTextMuted,
                                lineHeight = 16.sp
                            )
                        }
                    }
                }
            }
        } else {
            items(
                items = showcaseRows,
                key = { row -> row.joinToString("_") { it.id } }
            ) { rowItems ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 16.dp, end = 16.dp, bottom = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    rowItems.forEach { item ->
                        val isMine = (item.ownerId.isNotBlank() && item.ownerId == currentUser.uid) ||
                            item.ownerEmail.equals(currentUser.email, ignoreCase = true)
                        LostItemGridCard(
                            item = item,
                            isMine = isMine,
                            onClick = { onItemClick(item) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    if (rowItems.size == 1) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@Composable
private fun DashboardHeader(
    firstName: String,
    role: String,
    pendingClaimsCount: Int,
    pendingSyncCount: Int,
    isSyncing: Boolean,
    onRefreshClick: () -> Unit,
    onNotificationClick: () -> Unit,
    onSearchBarClick: () -> Unit,
    onFilterClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                color = MaunPrimaryContainer,
                shape = RoundedCornerShape(bottomStart = 22.dp, bottomEnd = 22.dp)
            )
            .statusBarsPadding()
            .padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 22.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "MAUN Kayıp Eşya",
                        fontFamily = LatoFontFamily,
                        color = Color.White.copy(alpha = 0.9f),
                        fontSize = 11.sp,
                        lineHeight = 14.sp,
                        letterSpacing = 0.2.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Surface(
                        shape = PillShape,
                        color = MaunRoseSoft
                    ) {
                        Text(
                            text = role,
                            fontFamily = LatoFontFamily,
                            color = MaunPrimary,
                            fontSize = 11.sp,
                            lineHeight = 14.sp,
                            letterSpacing = 0.2.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Merhaba, $firstName",
                    fontFamily = SoraFontFamily,
                    color = Color.White,
                    fontSize = 24.sp,
                    lineHeight = 30.sp,
                    letterSpacing = (-0.3).sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .clickable(enabled = !isSyncing, onClick = onRefreshClick),
                    shape = CircleShape,
                    color = MaunPrimary
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        if (isSyncing) {
                            CircularProgressIndicator(
                                color = Color.White,
                                strokeWidth = 2.dp,
                                modifier = Modifier.size(16.dp)
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Rounded.Refresh,
                                contentDescription = "Yenile",
                                tint = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }

                Box {
                    Surface(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .clickable(onClick = onNotificationClick),
                        shape = CircleShape,
                        color = MaunPrimary
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.NotificationsNone,
                                contentDescription = "Bildirimler",
                                tint = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                    when {
                        pendingClaimsCount > 0 -> {
                            Surface(
                                modifier = Modifier.align(Alignment.TopEnd),
                                shape = PillShape,
                                color = StatusAmber
                            ) {
                                Text(
                                    text = pendingClaimsCount.toString(),
                                    fontFamily = LatoFontFamily,
                                    color = Color.White,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    style = TextStyle(fontFeatureSettings = "tnum"),
                                    modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                                )
                            }
                        }
                        pendingSyncCount > 0 -> {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(top = 6.dp, end = 6.dp)
                                    .size(8.dp)
                                    .background(StatusAmber, CircleShape)
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Integrated Full-Pill White Search Bar
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .clip(PillShape)
                .clickable(onClick = onSearchBarClick),
            shape = PillShape,
            color = MaunSurface,
            shadowElevation = 0.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 14.dp, end = 6.dp, top = 6.dp, bottom = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Rounded.Search,
                    contentDescription = null,
                    tint = MaunTextMuted,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Eşya, bina veya kategori ara...",
                    fontFamily = LatoFontFamily,
                    fontSize = 14.sp,
                    lineHeight = 20.sp,
                    color = MaunTextMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Surface(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .clickable(onClick = onFilterClick),
                    shape = CircleShape,
                    color = MaunSurfaceLow
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.Tune,
                            contentDescription = "Filtrele",
                            tint = MaunPrimaryContainer,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CampusStatTile(
    count: Int,
    label: String,
    bgColor: Color,
    contentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(6.dp))
            .background(bgColor)
            .clickable(onClick = onClick)
            .padding(vertical = 7.dp, horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(1.dp)
    ) {
        Text(
            text = count.toString(),
            fontFamily = SoraFontFamily,
            fontSize = 18.sp,
            lineHeight = 24.sp,
            letterSpacing = (-0.2).sp,
            fontWeight = FontWeight.Bold,
            color = contentColor,
            style = TextStyle(fontFeatureSettings = "tnum")
        )
        Text(
            text = label,
            fontFamily = LatoFontFamily,
            fontSize = 11.sp,
            lineHeight = 14.sp,
            letterSpacing = 0.2.sp,
            fontWeight = FontWeight.Bold,
            color = contentColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun QuickActionCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    cardBg: Color,
    borderColor: Color,
    iconBoxBg: Color,
    arrowTint: Color,
    arrowBorderColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = cardBg),
        border = BorderStroke(1.dp, borderColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = iconBoxBg,
                    modifier = Modifier.size(40.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
                Surface(
                    shape = CircleShape,
                    color = MaunSurface,
                    border = BorderStroke(1.dp, arrowBorderColor),
                    modifier = Modifier.size(28.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = null,
                            tint = arrowTint,
                            modifier = Modifier.size(15.dp)
                        )
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = title,
                    fontFamily = SoraFontFamily,
                    fontSize = 15.sp,
                    lineHeight = 20.sp,
                    letterSpacing = (-0.1).sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaunTextDark,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    fontFamily = LatoFontFamily,
                    fontSize = 12.sp,
                    lineHeight = 16.sp,
                    color = MaunTextMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun CampusPointPill(
    label: String,
    icon: ImageVector,
    activeCount: Int,
    onClick: () -> Unit
) {
    val hasActive = activeCount > 0
    Surface(
        modifier = Modifier
            .clip(PillShape)
            .clickable(onClick = onClick),
        shape = PillShape,
        color = MaunSurface,
        border = BorderStroke(1.dp, MaunOutlineVariant),
        shadowElevation = 0.dp
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (hasActive) MaunPrimaryContainer else MaunTextMuted,
                modifier = Modifier.size(15.dp)
            )
            Text(
                text = label,
                fontFamily = LatoFontFamily,
                fontSize = 12.sp,
                lineHeight = 16.sp,
                fontWeight = FontWeight.Bold,
                color = if (hasActive) MaunTextDark else MaunTextMuted,
                maxLines = 1
            )
            Text(
                text = activeCount.toString(),
                fontFamily = LatoFontFamily,
                fontSize = 11.sp,
                lineHeight = 14.sp,
                fontWeight = FontWeight.Bold,
                color = if (hasActive) MaunPrimary else MaunTextMuted,
                style = TextStyle(fontFeatureSettings = "tnum")
            )
        }
    }
}

@Composable
private fun QuickFilterSheetChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .clip(PillShape)
            .clickable(onClick = onClick),
        shape = PillShape,
        color = if (selected) MaunPrimaryContainer else MaunSurfaceLow,
        border = if (selected) null else BorderStroke(1.dp, MaunOutlineVariant)
    ) {
        Text(
            text = label,
            fontFamily = LatoFontFamily,
            fontSize = 12.sp,
            lineHeight = 16.sp,
            fontWeight = FontWeight.Bold,
            color = if (selected) Color.White else MaunTextDark,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
        )
    }
}

private fun shortBuildingName(building: String): String = when {
    building.contains("Kütüphane", ignoreCase = true) -> "Kütüphane"
    building.contains("Yemekhane", ignoreCase = true) -> "Yemekhane"
    building.contains("Mühendislik", ignoreCase = true) -> "Mühendislik"
    building.contains("Eğitim", ignoreCase = true) -> "Eğitim"
    building.contains("Fen-Edebiyat", ignoreCase = true) -> "Fen-Edebiyat"
    building.contains("Rektörlük", ignoreCase = true) -> "Rektörlük"
    else -> building
}

private fun buildingIcon(building: String): ImageVector = when {
    building.contains("Kütüphane", ignoreCase = true) -> Icons.Rounded.LocalLibrary
    building.contains("Yemekhane", ignoreCase = true) -> Icons.Rounded.Restaurant
    building.contains("Mühendislik", ignoreCase = true) -> Icons.Rounded.Engineering
    building.contains("Eğitim", ignoreCase = true) -> Icons.Rounded.School
    building.contains("Fen-Edebiyat", ignoreCase = true) -> Icons.Rounded.Science
    building.contains("İİBF", ignoreCase = true) -> Icons.Rounded.AccountBalance
    building.contains("Spor", ignoreCase = true) -> Icons.Rounded.SportsBasketball
    building.contains("Rektörlük", ignoreCase = true) -> Icons.Rounded.LocationCity
    else -> Icons.Rounded.Apartment
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun HomeScreenPreview() {
    MaunKayipEsyaTheme {
        HomeScreen(
            currentUser = UserProfile(
                uid = "demo",
                fullName = "Burak Yılmaz",
                email = "test.ogrenci@alparslan.edu.tr",
                role = "Öğrenci"
            ),
            items = InMemoryItemRepository().getAllItems(),
            pendingClaimsCount = 1,
            onQuickCreateClick = {},
            onItemClick = {},
            onExploreCatalogClick = {},
            onOpenStatusInCatalog = {},
            onOpenBuildingInCatalog = {}
        )
    }
}
