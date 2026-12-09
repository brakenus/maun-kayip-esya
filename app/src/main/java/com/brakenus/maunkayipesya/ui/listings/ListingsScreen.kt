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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Clear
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
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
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
import com.brakenus.maunkayipesya.ui.theme.MaunBackground
import com.brakenus.maunkayipesya.ui.theme.MaunBorder
import com.brakenus.maunkayipesya.ui.theme.MaunCrimson
import com.brakenus.maunkayipesya.ui.theme.MaunCrimsonDark
import com.brakenus.maunkayipesya.ui.theme.MaunRoseSoft
import com.brakenus.maunkayipesya.ui.theme.MaunTextDark
import com.brakenus.maunkayipesya.ui.theme.MaunTextMuted
import java.util.Locale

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
            containerColor = Color.White,
            shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp)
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
                        fontSize = 18.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaunTextDark
                    )
                    TextButton(onClick = resetAllFilters) {
                        Text(
                            text = "Tümünü Sıfırla",
                            color = MaunCrimson,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                    }
                }

                // Sıralama
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    SheetSectionTitle("Sıralama")
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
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

                HorizontalDivider(color = MaunBorder)

                // Konum Kapsamı
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    SheetSectionTitle("Konum Kapsamı")
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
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

                HorizontalDivider(color = MaunBorder)

                // Kampüs Binası
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    SheetSectionTitle("Kampüs Binası")
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        SheetChip(
                            label = "Tüm Binalar",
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

                HorizontalDivider(color = MaunBorder)

                // Arşiv Switch
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                        Text(
                            text = "Teslim Edilenleri Gizle",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaunTextDark
                        )
                        Text(
                            text = "Yalnızca sahibini bekleyen aktif ilanları listele",
                            fontSize = 12.sp,
                            color = MaunTextMuted
                        )
                    }
                    Switch(
                        checked = hideDelivered,
                        onCheckedChange = { hideDelivered = it },
                        colors = SwitchDefaults.colors(checkedTrackColor = MaunCrimson)
                    )
                }

                Button(
                    onClick = { showFilterSheet = false },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MaunCrimson)
                ) {
                    Text(
                        text = "Sonuçları Göster (${filteredItems.size})",
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )
                }
            }
        }
    }

    Scaffold(
        modifier = modifier,
        containerColor = MaunBackground,
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "İlan Kataloğu",
                            fontWeight = FontWeight.Bold,
                            fontSize = 19.sp,
                            color = Color.White
                        )
                        Text(
                            text = "${filteredItems.size} sonuç${if (hideDelivered && selectedStatus == null) " • Arşiv gizli" else ""}",
                            fontSize = 11.sp,
                            color = Color.White.copy(alpha = 0.85f)
                        )
                    }
                },
                actions = {
                    IconButton(onClick = { isGridView = !isGridView }) {
                        Icon(
                            imageVector = if (isGridView) Icons.Rounded.ViewAgenda else Icons.Rounded.GridView,
                            contentDescription = if (isGridView) "Liste Görünümüne Geç" else "Izgara Görünümüne Geç",
                            tint = Color.White
                        )
                    }
                    Box(modifier = Modifier.padding(end = 4.dp)) {
                        IconButton(onClick = { showFilterSheet = true }) {
                            Icon(
                                imageVector = Icons.Rounded.Tune,
                                contentDescription = "Filtrele ve Sırala",
                                tint = Color.White
                            )
                        }
                        if (extraFilterCount > 0) {
                            Surface(
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(top = 6.dp, end = 6.dp),
                                shape = CircleShape,
                                color = Color(0xFFFDE047)
                            ) {
                                Text(
                                    text = extraFilterCount.toString(),
                                    color = MaunCrimsonDark,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                                )
                            }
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
                .background(MaunBackground)
        ) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = {
                    Text(
                        text = "İlan, bina, kategori veya danışma ara...",
                        fontSize = 14.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = null,
                        tint = MaunTextMuted
                    )
                },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(imageVector = Icons.Rounded.Clear, contentDescription = "Temizle")
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = Color.White,
                    unfocusedContainerColor = Color.White
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp)
            )

            StatusFilterRow(
                items = items,
                selectedStatus = selectedStatus,
                onSelectStatus = { selectedStatusName = it?.name.orEmpty() },
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 2.dp)
            )

            // Kategori Hızlı Çipleri
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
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
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        color = MaunTextMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Sıfırla",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaunCrimson,
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .clickable(onClick = resetAllFilters)
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }

            if (filteredItems.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    contentAlignment = Alignment.TopCenter
                ) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        border = BorderStroke(1.dp, MaunBorder)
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
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                color = MaunTextDark
                            )
                            Text(
                                text = "Arama kelimesini, kategoriyi veya filtre ayarlarını sıfırlayarak tüm ilanları görebilirsiniz.",
                                fontSize = 13.sp,
                                color = MaunTextMuted
                            )
                            if (hasAnyFilter) {
                                Spacer(modifier = Modifier.height(4.dp))
                                OutlinedButton(
                                    onClick = resetAllFilters,
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(1.dp, MaunCrimson)
                                ) {
                                    Text(
                                        text = "Filtreleri Sıfırla",
                                        color = MaunCrimson,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }
            } else if (isGridView) {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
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
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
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
}

@Composable
private fun CategoryFilterChip(
    label: String,
    selected: Boolean,
    icon: androidx.compose.ui.graphics.vector.ImageVector? = null,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        color = if (selected) MaunRoseSoft else Color.White,
        border = BorderStroke(1.dp, if (selected) MaunCrimson else MaunBorder)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (selected) MaunCrimson else MaunTextMuted,
                    modifier = Modifier.size(14.dp)
                )
            }
            Text(
                text = label,
                fontSize = 12.sp,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                color = if (selected) MaunCrimson else MaunTextDark
            )
        }
    }
}

@Composable
private fun SheetSectionTitle(text: String) {
    Text(
        text = text,
        fontSize = 13.sp,
        fontWeight = FontWeight.Bold,
        color = MaunTextMuted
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
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        color = if (selected) MaunCrimson else MaunBackground,
        border = if (selected) null else BorderStroke(1.dp, MaunBorder)
    ) {
        Text(
            text = label,
            color = if (selected) Color.White else MaunTextDark,
            fontSize = 12.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
        )
    }
}
