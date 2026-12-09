package com.brakenus.maunkayipesya.ui.listings

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.ViewAgenda
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.brakenus.maunkayipesya.model.ItemStatus
import com.brakenus.maunkayipesya.model.LocationScope
import com.brakenus.maunkayipesya.model.LostItem
import com.brakenus.maunkayipesya.model.MaunPresets
import com.brakenus.maunkayipesya.ui.components.LostItemCard
import com.brakenus.maunkayipesya.ui.components.LostItemGridCard
import com.brakenus.maunkayipesya.ui.components.StatusFilterRow
import com.brakenus.maunkayipesya.ui.components.categoryIcon
import com.brakenus.maunkayipesya.ui.theme.LatoFontFamily
import com.brakenus.maunkayipesya.ui.theme.MaunBackground
import com.brakenus.maunkayipesya.ui.theme.MaunOutlineVariant
import com.brakenus.maunkayipesya.ui.theme.MaunPrimary
import com.brakenus.maunkayipesya.ui.theme.MaunPrimaryContainer
import com.brakenus.maunkayipesya.ui.theme.MaunRoseSoft
import com.brakenus.maunkayipesya.ui.theme.MaunSurface
import com.brakenus.maunkayipesya.ui.theme.MaunSurfaceContainer
import com.brakenus.maunkayipesya.ui.theme.MaunSurfaceLow
import com.brakenus.maunkayipesya.ui.theme.MaunTextDark
import com.brakenus.maunkayipesya.ui.theme.MaunTextMuted
import com.brakenus.maunkayipesya.ui.theme.SoraFontFamily
import com.brakenus.maunkayipesya.ui.theme.StatusAmber
import java.util.Locale

private val PillShape = RoundedCornerShape(999.dp)

private enum class CatalogSortMode(val label: String) {
    ACTIVE_FIRST("Aktif & En Yeni"),
    PHOTOS_FIRST("Fotoğraflılar Önce"),
    SECURITY_FIRST("Danışmadakiler Önce")
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ListingsScreen(
    items: List<LostItem>,
    currentUserUid: String = "",
    currentUserEmail: String = "",
    initialLocationFilter: String = "",
    initialStatusFilterName: String = "",
    onItemClick: (LostItem) -> Unit,
    modifier: Modifier = Modifier
) {
    var isGridView by rememberSaveable { mutableStateOf(true) }
    var searchQuery by rememberSaveable(initialLocationFilter) { mutableStateOf(initialLocationFilter) }
    var selectedStatusName by rememberSaveable(initialStatusFilterName) { mutableStateOf(initialStatusFilterName) }
    var selectedCategory by rememberSaveable { mutableStateOf("") }
    var selectedScopeName by rememberSaveable { mutableStateOf("") }
    var selectedBuilding by rememberSaveable { mutableStateOf("") }
    var hideDelivered by rememberSaveable { mutableStateOf(false) }
    var sortModeName by rememberSaveable { mutableStateOf(CatalogSortMode.ACTIVE_FIRST.name) }
    var showFilterSheet by rememberSaveable { mutableStateOf(false) }

    val selectedStatus = ItemStatus.entries.firstOrNull { it.name == selectedStatusName }
    val selectedScope = LocationScope.entries.firstOrNull { it.name == selectedScopeName }
    val sortMode = CatalogSortMode.entries.firstOrNull { it.name == sortModeName } ?: CatalogSortMode.ACTIVE_FIRST

    val extraFilterCount = remember(selectedScope, selectedBuilding, hideDelivered, sortMode) {
        var count = 0
        if (selectedScope != null) count++
        if (selectedBuilding.isNotBlank()) count++
        if (hideDelivered) count++
        if (sortMode != CatalogSortMode.ACTIVE_FIRST) count++
        count
    }

    val hasAnyFilter = extraFilterCount > 0 ||
        selectedCategory.isNotBlank() ||
        searchQuery.isNotBlank() ||
        selectedStatus != null

    val resetAllFilters: () -> Unit = {
        searchQuery = ""
        selectedStatusName = ""
        selectedCategory = ""
        selectedScopeName = ""
        selectedBuilding = ""
        hideDelivered = false
        sortModeName = CatalogSortMode.ACTIVE_FIRST.name
    }

    val trLocale = remember { Locale.forLanguageTag("tr-TR") }
    val filteredItems = remember(
        items,
        searchQuery,
        selectedStatus,
        selectedCategory,
        selectedScope,
        selectedBuilding,
        hideDelivered,
        sortMode
    ) {
        val query = searchQuery.trim().lowercase(trLocale)
        val buildingKey = selectedBuilding.trim().lowercase(trLocale).replace(".", "")

        val matched = items.filter { item ->
            val matchesStatus = when {
                selectedStatus != null -> item.status == selectedStatus
                hideDelivered -> item.status != ItemStatus.DELIVERED
                else -> true
            }
            val matchesCategory = selectedCategory.isBlank() ||
                item.category.equals(selectedCategory, ignoreCase = true)
            val matchesScope = selectedScope == null || item.locationScope == selectedScope
            val matchesBuilding = buildingKey.isBlank() || run {
                val detail = item.locationDetail.lowercase(trLocale)
                val unit = item.securityUnit.lowercase(trLocale)
                detail.contains(buildingKey) ||
                    unit.contains(buildingKey) ||
                    (buildingKey.contains("kütüphane") && (detail.contains("kütüphane") || unit.contains("kütüphane"))) ||
                    (buildingKey.contains("yemekhane") && detail.contains("yemekhane")) ||
                    (buildingKey.contains("mühendislik") && detail.contains("mühendislik")) ||
                    (buildingKey.contains("eğitim") && detail.contains("eğitim")) ||
                    (buildingKey.contains("fen-edebiyat") && detail.contains("fen")) ||
                    (buildingKey.contains("rektörlük") && (detail.contains("rektörlük") || detail.contains("giriş")))
            }
            val matchesQuery = query.isEmpty() ||
                item.title.lowercase(trLocale).contains(query) ||
                item.locationDetail.lowercase(trLocale).contains(query) ||
                item.category.lowercase(trLocale).contains(query) ||
                item.description.lowercase(trLocale).contains(query) ||
                item.securityUnit.lowercase(trLocale).contains(query)

            matchesStatus && matchesCategory && matchesScope && matchesBuilding && matchesQuery
        }

        fun applyGroupSort(group: List<LostItem>): List<LostItem> = when (sortMode) {
            CatalogSortMode.ACTIVE_FIRST -> group
            CatalogSortMode.PHOTOS_FIRST -> {
                val withPhoto = group.filter { it.photoUrl.isNotBlank() || it.photoPath.isNotBlank() }
                val withoutPhoto = group.filter { it.photoUrl.isBlank() && it.photoPath.isBlank() }
                withPhoto + withoutPhoto
            }
            CatalogSortMode.SECURITY_FIRST -> {
                val atSec = group.filter { it.status == ItemStatus.AT_SECURITY || it.securityUnit.isNotBlank() }
                val others = group.filter { it.status != ItemStatus.AT_SECURITY && it.securityUnit.isBlank() }
                atSec + others
            }
        }

        if (selectedStatus == ItemStatus.DELIVERED) {
            applyGroupSort(matched)
        } else {
            val activeGroup = matched.filter { it.status != ItemStatus.DELIVERED }
            val archivedGroup = matched.filter { it.status == ItemStatus.DELIVERED }
            applyGroupSort(activeGroup) + applyGroupSort(archivedGroup)
        }
    }

    val isOwner: (LostItem) -> Boolean = { item ->
        (currentUserUid.isNotBlank() && item.ownerId == currentUserUid) ||
            (currentUserEmail.isNotBlank() && item.ownerEmail.equals(currentUserEmail, ignoreCase = true))
    }

    if (showFilterSheet) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { showFilterSheet = false },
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
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp)
                    .padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Filtrele & Sırala",
                        fontFamily = SoraFontFamily,
                        fontSize = 18.sp,
                        lineHeight = 24.sp,
                        letterSpacing = (-0.2).sp,
                        fontWeight = FontWeight.Bold,
                        color = MaunTextDark
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        TextButton(onClick = resetAllFilters) {
                            Text(
                                text = "Temizle",
                                fontFamily = LatoFontFamily,
                                color = MaunPrimaryContainer,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp
                            )
                        }
                        Surface(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .clickable { showFilterSheet = false },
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
                }

                // Sıralama
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    SheetSectionTitle("Sıralama")
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        CatalogSortMode.entries.forEach { mode ->
                            SheetChip(
                                label = mode.label,
                                selected = sortMode == mode,
                                onClick = { sortModeName = mode.name }
                            )
                        }
                    }
                }

                HorizontalDivider(color = MaunOutlineVariant)

                // Konum Kapsamı
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    SheetSectionTitle("Konum Kapsamı")
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        SheetChip(
                            label = "Tümü",
                            selected = selectedScope == null,
                            onClick = { selectedScopeName = "" }
                        )
                        LocationScope.entries.forEach { scope ->
                            SheetChip(
                                label = scope.label,
                                selected = selectedScope == scope,
                                onClick = {
                                    selectedScopeName = if (selectedScope == scope) "" else scope.name
                                }
                            )
                        }
                    }
                }

                HorizontalDivider(color = MaunOutlineVariant)

                // Kampüs Binası
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    SheetSectionTitle("Kampüs Konumu")
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        SheetChip(
                            label = "Tüm Kampüs",
                            selected = selectedBuilding.isBlank(),
                            onClick = { selectedBuilding = "" }
                        )
                        MaunPresets.campusLocations.forEach { building ->
                            SheetChip(
                                label = building,
                                selected = selectedBuilding == building,
                                onClick = {
                                    selectedBuilding = if (selectedBuilding == building) "" else building
                                }
                            )
                        }
                    }
                }

                HorizontalDivider(color = MaunOutlineVariant)

                // Arşiv Switch
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .padding(end = 12.dp)
                    ) {
                        Text(
                            text = "Teslim Edilenleri Gizle",
                            fontFamily = LatoFontFamily,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaunTextDark
                        )
                        Text(
                            text = "Yalnızca sahibini bekleyen aktif ilanları listele",
                            fontFamily = LatoFontFamily,
                            fontSize = 12.sp,
                            color = MaunTextMuted
                        )
                    }
                    Switch(
                        checked = hideDelivered,
                        onCheckedChange = { hideDelivered = it },
                        colors = SwitchDefaults.colors(checkedTrackColor = MaunPrimaryContainer)
                    )
                }

                Button(
                    onClick = { showFilterSheet = false },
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
                        text = "Sonuçları Göster (${filteredItems.size})",
                        fontFamily = LatoFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        style = TextStyle(fontFeatureSettings = "tnum")
                    )
                }
            }
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaunBackground)
    ) {
        // Compact Crimson Header with Integrated Search Bar
        CatalogHeader(
            resultCount = filteredItems.size,
            hideDeliveredActive = hideDelivered && selectedStatus == null,
            isGridView = isGridView,
            extraFilterCount = extraFilterCount,
            searchQuery = searchQuery,
            onSearchQueryChange = { searchQuery = it },
            onToggleView = { isGridView = !isGridView },
            onOpenFilters = { showFilterSheet = true }
        )

        // Status Filter Pills
        StatusFilterRow(
            items = items,
            selectedStatus = selectedStatus,
            onSelectStatus = { selectedStatusName = it?.name.orEmpty() },
            modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 2.dp)
        )

        // Horizontal Category Icon Pills
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            CategoryFilterChip(
                label = "Tüm Kategoriler",
                selected = selectedCategory.isBlank(),
                onClick = { selectedCategory = "" }
            )
            MaunPresets.categories.forEach { category ->
                CategoryFilterChip(
                    label = category,
                    selected = selectedCategory == category,
                    icon = categoryIcon(category),
                    onClick = {
                        selectedCategory = if (selectedCategory == category) "" else category
                    }
                )
            }
        }

        // Active Filter Summary + Sıfırla
        if (hasAnyFilter) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 2.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                val activeSummary = buildList {
                    if (sortMode != CatalogSortMode.ACTIVE_FIRST) add(sortMode.label)
                    if (selectedScope != null) add(selectedScope.label)
                    if (selectedBuilding.isNotBlank()) add(selectedBuilding)
                    if (hideDelivered) add("Arşiv gizli")
                }.joinToString(" • ")

                Text(
                    text = activeSummary.ifBlank { "Aktif filtre uygulanıyor" },
                    fontFamily = LatoFontFamily,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaunTextMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Sıfırla",
                    fontFamily = LatoFontFamily,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaunPrimaryContainer,
                    modifier = Modifier
                        .clip(PillShape)
                        .clickable(onClick = resetAllFilters)
                        .padding(horizontal = 8.dp, vertical = 2.dp)
                )
            }
        }

        // Grid / List / Empty State
        if (filteredItems.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(16.dp),
                contentAlignment = Alignment.TopCenter
            ) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = MaunSurface),
                    border = BorderStroke(1.dp, MaunOutlineVariant),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Bu filtrelerle eşleşen ilan yok",
                            fontFamily = SoraFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 15.sp,
                            color = MaunTextDark
                        )
                        Text(
                            text = "Arama kelimesini, kategoriyi veya filtre ayarlarını sıfırlayarak tüm ilanları görebilirsin.",
                            fontFamily = LatoFontFamily,
                            fontSize = 13.sp,
                            lineHeight = 18.sp,
                            color = MaunTextMuted
                        )
                        if (hasAnyFilter) {
                            Spacer(modifier = Modifier.height(4.dp))
                            OutlinedButton(
                                onClick = resetAllFilters,
                                shape = PillShape,
                                border = BorderStroke(1.dp, MaunPrimaryContainer)
                            ) {
                                Text(
                                    text = "Filtreleri Sıfırla",
                                    fontFamily = LatoFontFamily,
                                    color = MaunPrimaryContainer,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp
                                )
                            }
                        }
                    }
                }
            }
        } else if (isGridView) {
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 24.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(filteredItems, key = { it.id }) { item ->
                    LostItemGridCard(
                        item = item,
                        isMine = isOwner(item),
                        onClick = { onItemClick(item) }
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(filteredItems, key = { it.id }) { item ->
                    LostItemCard(
                        item = item,
                        isMine = isOwner(item),
                        onClick = { onItemClick(item) }
                    )
                }
            }
        }
    }
}

@Composable
private fun CatalogHeader(
    resultCount: Int,
    hideDeliveredActive: Boolean,
    isGridView: Boolean,
    extraFilterCount: Int,
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    onToggleView: () -> Unit,
    onOpenFilters: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                color = MaunPrimaryContainer,
                shape = RoundedCornerShape(bottomStart = 22.dp, bottomEnd = 22.dp)
            )
            .statusBarsPadding()
            .padding(horizontal = 16.dp, vertical = 16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "İlan Kataloğu",
                    fontFamily = SoraFontFamily,
                    fontSize = 24.sp,
                    lineHeight = 30.sp,
                    letterSpacing = (-0.3).sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Text(
                    text = "$resultCount sonuç${if (hideDeliveredActive) " • Arşiv gizli" else ""}",
                    fontFamily = LatoFontFamily,
                    fontSize = 12.sp,
                    lineHeight = 16.sp,
                    color = Color.White.copy(alpha = 0.9f),
                    style = TextStyle(fontFeatureSettings = "tnum")
                )
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .clickable(onClick = onToggleView),
                    shape = CircleShape,
                    color = MaunPrimary
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = if (isGridView) Icons.Rounded.ViewAgenda else Icons.Rounded.GridView,
                            contentDescription = if (isGridView) "Liste Görünümüne Geç" else "Izgara Görünümüne Geç",
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                Box {
                    Surface(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .clickable(onClick = onOpenFilters),
                        shape = CircleShape,
                        color = MaunPrimary
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.Tune,
                                contentDescription = "Filtrele ve Sırala",
                                tint = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                    if (extraFilterCount > 0) {
                        Surface(
                            modifier = Modifier.align(Alignment.TopEnd),
                            shape = PillShape,
                            color = StatusAmber
                        ) {
                            Text(
                                text = extraFilterCount.toString(),
                                fontFamily = LatoFontFamily,
                                color = Color.White,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                style = TextStyle(fontFeatureSettings = "tnum"),
                                modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Integrated Full-Pill White Search Bar
        Surface(
            modifier = Modifier.fillMaxWidth(),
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
                Box(
                    modifier = Modifier.weight(1f),
                    contentAlignment = Alignment.CenterStart
                ) {
                    if (searchQuery.isEmpty()) {
                        Text(
                            text = "İlan, bina, kategori ara...",
                            fontFamily = LatoFontFamily,
                            fontSize = 14.sp,
                            lineHeight = 20.sp,
                            color = MaunTextMuted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    BasicTextField(
                        value = searchQuery,
                        onValueChange = onSearchQueryChange,
                        singleLine = true,
                        textStyle = TextStyle(
                            fontFamily = LatoFontFamily,
                            fontSize = 14.sp,
                            lineHeight = 20.sp,
                            color = MaunTextDark
                        ),
                        cursorBrush = SolidColor(MaunPrimaryContainer),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                if (searchQuery.isNotEmpty()) {
                    Surface(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .clickable { onSearchQueryChange("") },
                        shape = CircleShape,
                        color = Color.Transparent
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.Clear,
                                contentDescription = "Temizle",
                                tint = MaunTextMuted,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(2.dp))
                }
                Surface(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .clickable(onClick = onOpenFilters),
                    shape = CircleShape,
                    color = MaunSurfaceLow
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.Tune,
                            contentDescription = "Filtre çekmecesini aç",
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
private fun CategoryFilterChip(
    label: String,
    selected: Boolean,
    icon: ImageVector? = null,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .clip(PillShape)
            .clickable(onClick = onClick),
        shape = PillShape,
        color = if (selected) MaunRoseSoft else MaunSurface,
        border = BorderStroke(1.dp, if (selected) MaunPrimaryContainer else MaunOutlineVariant),
        shadowElevation = 0.dp
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (selected) MaunPrimary else MaunTextMuted,
                    modifier = Modifier.size(14.dp)
                )
            }
            Text(
                text = label,
                fontFamily = LatoFontFamily,
                fontSize = 12.sp,
                lineHeight = 16.sp,
                fontWeight = FontWeight.Bold,
                color = if (selected) MaunPrimary else MaunTextDark,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun SheetSectionTitle(text: String) {
    Text(
        text = text,
        fontFamily = LatoFontFamily,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        fontWeight = FontWeight.Bold,
        color = MaunTextDark
    )
}

@Composable
private fun SheetChip(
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
            color = if (selected) Color.White else MaunTextDark,
            fontSize = 12.sp,
            lineHeight = 16.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
        )
    }
}
