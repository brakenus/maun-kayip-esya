package com.brakenus.maunkayipesya.ui.home

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.material.icons.automirrored.rounded.FactCheck
import androidx.compose.material.icons.rounded.Apartment
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.CloudUpload
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.NotificationsNone
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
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
import com.brakenus.maunkayipesya.ui.components.ActiveShowcaseCard
import com.brakenus.maunkayipesya.ui.theme.MaunBackground
import com.brakenus.maunkayipesya.ui.theme.MaunBorder
import com.brakenus.maunkayipesya.ui.theme.MaunCrimson
import com.brakenus.maunkayipesya.ui.theme.MaunCrimsonDark
import com.brakenus.maunkayipesya.ui.theme.MaunKayipEsyaTheme
import com.brakenus.maunkayipesya.ui.theme.MaunRoseSoft
import com.brakenus.maunkayipesya.ui.theme.MaunTextDark
import com.brakenus.maunkayipesya.ui.theme.MaunTextMuted
import com.brakenus.maunkayipesya.ui.theme.StatusDeliveredBg
import com.brakenus.maunkayipesya.ui.theme.StatusDeliveredText
import com.brakenus.maunkayipesya.ui.theme.StatusFoundBg
import com.brakenus.maunkayipesya.ui.theme.StatusFoundText
import com.brakenus.maunkayipesya.ui.theme.StatusLostBg
import com.brakenus.maunkayipesya.ui.theme.StatusLostText
import com.brakenus.maunkayipesya.ui.theme.StatusSecurityBg
import com.brakenus.maunkayipesya.ui.theme.StatusSecurityText
import java.util.Locale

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

    val buildingStats = remember(activeItems) {
        MaunPresets.campusLocations.map { building ->
            val key = building.lowercase(trLocale).replace(".", "")
            val count = activeItems.count { item ->
                val detail = item.locationDetail.lowercase(trLocale)
                detail.contains(key) ||
                    (key.contains("kütüphane") && detail.contains("kütüphane")) ||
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
            title = { Text("Kampüs Bildirimleri", fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    "Şu anda kampüste ${activeItems.size} aktif kayıp/bulunan ilanı, " +
                        "$deliveredCount sahibine kavuşan eşya ve ilanlarınıza gelen " +
                        "$pendingClaimsCount bekleyen sahiplik talebi bulunuyor."
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showNotificationsInfo = false
                        onOpenClaims()
                    }
                ) {
                    Text("Talepleri Gör", color = MaunCrimson, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showNotificationsInfo = false }) {
                    Text("Kapat")
                }
            }
        )
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaunBackground),
        contentPadding = PaddingValues(bottom = 24.dp)
    ) {
        item {
            DashboardHeader(
                firstName = firstName,
                role = currentUser.role,
                pendingClaimsCount = pendingClaimsCount,
                isSyncing = isSyncing,
                onRefreshClick = onRefreshClick,
                onNotificationClick = {
                    if (pendingClaimsCount > 0) {
                        onOpenClaims()
                    } else {
                        showNotificationsInfo = true
                    }
                },
                onSearchBarClick = onExploreCatalogClick
            )
        }

        if (pendingClaimsCount > 0) {
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 16.dp, end = 16.dp, top = 14.dp)
                        .clickable(onClick = onOpenClaims),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaunRoseSoft),
                    border = BorderStroke(1.dp, MaunCrimson.copy(alpha = 0.28f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = MaunCrimson,
                            modifier = Modifier.size(36.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.FactCheck,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(19.dp)
                                )
                            }
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "$pendingClaimsCount Bekleyen Sahiplik Talebi",
                                color = MaunCrimsonDark,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "İlanlarınıza gelen doğrulama yanıtlarını inceleyin.",
                                color = MaunTextDark.copy(alpha = 0.78f),
                                fontSize = 12.sp
                            )
                        }
                        Icon(
                            imageVector = Icons.Rounded.ChevronRight,
                            contentDescription = null,
                            tint = MaunCrimson
                        )
                    }
                }
            }
        }

        if (pendingSyncCount > 0) {
            item {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 16.dp, end = 16.dp, top = 12.dp)
                        .clickable(onClick = onRefreshClick),
                    shape = RoundedCornerShape(12.dp),
                    color = Color(0xFFFEF3C7)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CloudUpload,
                            contentDescription = null,
                            tint = Color(0xFFB45309),
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "$pendingSyncCount çevrimdışı ilan buluta aktarılmayı bekliyor • Şimdi senkronize et",
                            color = Color(0xFF92400E),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }

        // Canlı Kampüs İstatistikleri (4 Kart)
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp, end = 16.dp, top = 16.dp)
            ) {
                Text(
                    text = "Canlı Kampüs Özeti",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaunTextDark
                )
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    CampusStatCard(
                        count = lostCount,
                        label = "Kayıp",
                        bgColor = StatusLostBg,
                        accentColor = StatusLostText,
                        onClick = { onOpenStatusInCatalog(ItemStatus.LOST) },
                        modifier = Modifier.weight(1f)
                    )
                    CampusStatCard(
                        count = foundCount,
                        label = "Bulundu",
                        bgColor = StatusFoundBg,
                        accentColor = StatusFoundText,
                        onClick = { onOpenStatusInCatalog(ItemStatus.FOUND) },
                        modifier = Modifier.weight(1f)
                    )
                    CampusStatCard(
                        count = securityCount,
                        label = "Danışmada",
                        bgColor = StatusSecurityBg,
                        accentColor = StatusSecurityText,
                        onClick = { onOpenStatusInCatalog(ItemStatus.AT_SECURITY) },
                        modifier = Modifier.weight(1f)
                    )
                    CampusStatCard(
                        count = deliveredCount,
                        label = "Kavuşan",
                        bgColor = StatusDeliveredBg,
                        accentColor = StatusDeliveredText,
                        onClick = { onOpenStatusInCatalog(ItemStatus.DELIVERED) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // Hızlı Aksiyon Kartları (Eşyamı Kaybettim / Eşya Buldum)
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp, end = 16.dp, top = 18.dp)
            ) {
                Text(
                    text = "Hızlı Bildirim",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaunTextDark
                )
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    QuickActionCard(
                        title = "Eşyamı Kaybettim",
                        subtitle = "Hızlı kayıp ilanı aç",
                        icon = Icons.Rounded.Search,
                        iconBg = StatusLostBg,
                        iconTint = StatusLostText,
                        onClick = { onQuickCreateClick(ItemStatus.LOST) },
                        modifier = Modifier.weight(1f)
                    )
                    QuickActionCard(
                        title = "Eşya Buldum",
                        subtitle = "Fotoğraflı buluntu ekle",
                        icon = Icons.Rounded.CameraAlt,
                        iconBg = StatusFoundBg,
                        iconTint = StatusFoundText,
                        onClick = { onQuickCreateClick(ItemStatus.FOUND) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // Kampüs Binaları Hızlı Kısayolları
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 18.dp)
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
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaunTextDark
                    )
                    Text(
                        text = "Aktif ilan sayısı",
                        fontSize = 12.sp,
                        color = MaunTextMuted
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(buildingStats, key = { it.first }) { (building, activeCount) ->
                        BuildingShortcutCard(
                            buildingName = building,
                            activeCount = activeCount,
                            onClick = { onOpenBuildingInCatalog(building) }
                        )
                    }
                }
            }
        }

        // Sahibini Bekleyenler Vitrini (Yalnızca Aktif İlanlar)
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 20.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Sahibini Bekleyenler (${activeItems.size})",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaunTextDark
                        )
                        Text(
                            text = "Aktif kayıp ve bulunan eşya vitrini",
                            fontSize = 12.sp,
                            color = MaunTextMuted
                        )
                    }
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .clickable(onClick = onExploreCatalogClick)
                            .padding(horizontal = 6.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Katalog (${items.size})",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaunCrimson
                        )
                        Icon(
                            imageVector = Icons.Rounded.ChevronRight,
                            contentDescription = null,
                            tint = MaunCrimson,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                if (showcaseItems.isEmpty()) {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        border = BorderStroke(1.dp, MaunBorder)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(18.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = null,
                                tint = StatusDeliveredText,
                                modifier = Modifier.size(32.dp)
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Bekleyen aktif ilan yok!",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                    color = MaunTextDark
                                )
                                Text(
                                    text = "Yeni bir kayıp veya bulunan eşya bildirimi oluşturabilir ya da arşivi katalogdan inceleyebilirsiniz.",
                                    fontSize = 12.sp,
                                    color = MaunTextMuted,
                                    lineHeight = 17.sp
                                )
                            }
                        }
                    }
                } else {
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(showcaseItems, key = { it.id }) { item ->
                            val isMine = (item.ownerId.isNotBlank() && item.ownerId == currentUser.uid) ||
                                item.ownerEmail.equals(currentUser.email, ignoreCase = true)
                            ActiveShowcaseCard(
                                item = item,
                                isMine = isMine,
                                onClick = { onItemClick(item) }
                            )
                        }
                    }
                }
            }
        }

        // Kataloğa Geçiş Kartı
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp, end = 16.dp, top = 18.dp)
                    .clickable(onClick = onExploreCatalogClick),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, MaunBorder)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaunRoseSoft,
                        modifier = Modifier.size(40.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.GridView,
                                contentDescription = null,
                                tint = MaunCrimson,
                                modifier = Modifier.size(21.dp)
                            )
                        }
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Tüm İlan Kataloğunu Keşfet",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaunTextDark
                        )
                        Text(
                            text = "Kategori, bina, fotoğraf ve arşiv filtreleriyle detaylı arama yapın",
                            fontSize = 12.sp,
                            color = MaunTextMuted
                        )
                    }
                    Icon(
                        imageVector = Icons.Rounded.ChevronRight,
                        contentDescription = null,
                        tint = MaunCrimson
                    )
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
    isSyncing: Boolean,
    onRefreshClick: () -> Unit,
    onNotificationClick: () -> Unit,
    onSearchBarClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(MaunCrimsonDark, MaunCrimson)
                ),
                shape = RoundedCornerShape(bottomStart = 26.dp, bottomEnd = 26.dp)
            )
    ) {
        Canvas(modifier = Modifier.matchParentSize()) {
            val tint = Color.White.copy(alpha = 0.06f)
            drawRect(
                color = tint,
                topLeft = Offset(size.width * 0.62f, size.height * 0.10f),
                size = Size(size.width * 0.34f, size.height * 0.90f)
            )
            drawRect(
                color = tint,
                topLeft = Offset(size.width * 0.72f, size.height * 0.24f),
                size = Size(size.width * 0.18f, size.height * 0.76f)
            )
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "MAUN Kayıp Eşya",
                            color = Color.White.copy(alpha = 0.85f),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = Color.White.copy(alpha = 0.18f)
                        ) {
                            Text(
                                text = role,
                                color = Color.White,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Merhaba, $firstName",
                        color = Color.White,
                        fontSize = 23.sp,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = CircleShape,
                        color = Color.White.copy(alpha = 0.16f)
                    ) {
                        IconButton(onClick = onRefreshClick, enabled = !isSyncing) {
                            if (isSyncing) {
                                CircularProgressIndicator(
                                    color = Color.White,
                                    strokeWidth = 2.dp,
                                    modifier = Modifier.size(18.dp)
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Rounded.Refresh,
                                    contentDescription = "Buluttan Yenile",
                                    tint = Color.White
                                )
                            }
                        }
                    }

                    Box {
                        Surface(
                            shape = CircleShape,
                            color = Color.White.copy(alpha = 0.16f)
                        ) {
                            IconButton(onClick = onNotificationClick) {
                                Icon(
                                    imageVector = Icons.Rounded.NotificationsNone,
                                    contentDescription = "Sahiplik Talepleri ve Bildirimler",
                                    tint = Color.White
                                )
                            }
                        }
                        if (pendingClaimsCount > 0) {
                            Surface(
                                modifier = Modifier.align(Alignment.TopEnd),
                                shape = CircleShape,
                                color = Color(0xFFFDE047)
                            ) {
                                Text(
                                    text = pendingClaimsCount.toString(),
                                    color = MaunCrimsonDark,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Tek dokunuşla İlan Kataloğu'na yönlendiren arama başlatıcısı
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .clickable(onClick = onSearchBarClick),
                shape = RoundedCornerShape(14.dp),
                color = Color.White,
                shadowElevation = 2.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 13.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = null,
                        tint = MaunTextMuted,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "Katalogda eşya, bina veya kategori ara...",
                        fontSize = 14.sp,
                        color = MaunTextMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = MaunRoseSoft
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Tune,
                            contentDescription = "Katalog Filtreleri",
                            tint = MaunCrimson,
                            modifier = Modifier
                                .padding(5.dp)
                                .size(16.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CampusStatCard(
    count: Int,
    label: String,
    bgColor: Color,
    accentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 10.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = bgColor
            ) {
                Text(
                    text = count.toString(),
                    color = accentColor,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.ExtraBold,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                )
            }
            Text(
                text = label,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                color = MaunTextDark,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun QuickActionCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    iconBg: Color,
    iconTint: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = iconBg,
                modifier = Modifier.size(40.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = iconTint,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = title,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaunTextDark,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    fontSize = 11.sp,
                    color = MaunTextMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun BuildingShortcutCard(
    buildingName: String,
    activeCount: Int,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .width(156.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(
            1.dp,
            if (activeCount > 0) MaunCrimson.copy(alpha = 0.25f) else MaunBorder
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Rounded.Apartment,
                    contentDescription = null,
                    tint = if (activeCount > 0) MaunCrimson else MaunTextMuted,
                    modifier = Modifier.size(18.dp)
                )
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = if (activeCount > 0) MaunRoseSoft else MaunBackground
                ) {
                    Text(
                        text = "$activeCount aktif",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (activeCount > 0) MaunCrimson else MaunTextMuted,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                    )
                }
            }
            Text(
                text = buildingName,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                color = MaunTextDark,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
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
