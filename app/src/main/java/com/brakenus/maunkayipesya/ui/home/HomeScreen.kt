package com.brakenus.maunkayipesya.ui.home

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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.CloudUpload
import androidx.compose.material.icons.rounded.NotificationsNone
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.brakenus.maunkayipesya.data.InMemoryItemRepository
import com.brakenus.maunkayipesya.model.ItemStatus
import com.brakenus.maunkayipesya.model.LostItem
import com.brakenus.maunkayipesya.ui.components.LostItemCard
import com.brakenus.maunkayipesya.ui.components.StatusFilterRow
import com.brakenus.maunkayipesya.ui.theme.MaunBackground
import com.brakenus.maunkayipesya.ui.theme.MaunCrimson
import com.brakenus.maunkayipesya.ui.theme.MaunCrimsonDark
import com.brakenus.maunkayipesya.ui.theme.MaunKayipEsyaTheme
import com.brakenus.maunkayipesya.ui.theme.MaunTextDark
import com.brakenus.maunkayipesya.ui.theme.MaunTextMuted
import java.util.Locale

@Composable
fun HomeScreen(
    items: List<LostItem>,
    pendingClaimsCount: Int = 0,
    pendingSyncCount: Int = 0,
    isSyncing: Boolean = false,
    onAddClick: () -> Unit,
    onItemClick: (LostItem) -> Unit,
    onSeeAllClick: () -> Unit,
    onOpenClaims: () -> Unit = {},
    onRefreshClick: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var selectedStatusName by rememberSaveable { mutableStateOf("") }
    val selectedStatus = ItemStatus.entries.firstOrNull { it.name == selectedStatusName }
    var showNotificationsInfo by rememberSaveable { mutableStateOf(false) }

    val trLocale = remember { Locale.forLanguageTag("tr-TR") }
    val filteredItems = remember(items, searchQuery, selectedStatus) {
        val query = searchQuery.trim().lowercase(trLocale)
        items.filter { item ->
            val matchesStatus = selectedStatus == null || item.status == selectedStatus
            val matchesQuery = query.isEmpty() ||
                item.title.lowercase(trLocale).contains(query) ||
                item.locationDetail.lowercase(trLocale).contains(query) ||
                item.category.lowercase(trLocale).contains(query) ||
                item.description.lowercase(trLocale).contains(query)
            matchesStatus && matchesQuery
        }
    }

    if (showNotificationsInfo) {
        AlertDialog(
            onDismissRequest = { showNotificationsInfo = false },
            title = { Text("Kampüs Bildirimleri", fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    "Şu anda kampüste ${items.count { it.status != ItemStatus.DELIVERED }} aktif kayıp/bulunan ilanı ve " +
                        "ilanlarınıza gelen $pendingClaimsCount bekleyen sahiplik talebi bulunuyor."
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

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaunBackground)
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 88.dp)
        ) {
            item {
                HeroHeaderWithSearch(
                    searchQuery = searchQuery,
                    pendingClaimsCount = pendingClaimsCount,
                    isSyncing = isSyncing,
                    onSearchChange = { searchQuery = it },
                    onRefreshClick = onRefreshClick,
                    onNotificationClick = {
                        if (pendingClaimsCount > 0) {
                            onOpenClaims()
                        } else {
                            showNotificationsInfo = true
                        }
                    },
                    onClearFilters = {
                        searchQuery = ""
                        selectedStatusName = ""
                    }
                )
            }

            if (pendingSyncCount > 0) {
                item {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 10.dp)
                            .clickable(onClick = onRefreshClick),
                        shape = RoundedCornerShape(12.dp),
                        color = Color(0xFFFEF3C7)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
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

            item {
                StatusFilterRow(
                    items = items,
                    selectedStatus = selectedStatus,
                    onSelectStatus = { selectedStatusName = it?.name.orEmpty() },
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)
                )
            }

            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (selectedStatus == null && searchQuery.isBlank()) {
                            "Son Bildirimler"
                        } else {
                            "Arama Sonuçları (${filteredItems.size})"
                        },
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaunTextDark
                    )
                    Row(
                        modifier = Modifier
                            .clickable(onClick = onSeeAllClick)
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Tümünü Gör",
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
            }

            if (filteredItems.isEmpty()) {
                item {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "Eşleşen ilan bulunamadı",
                                fontWeight = FontWeight.SemiBold,
                                color = MaunTextDark
                            )
                            Text(
                                text = "Arama filtresini temizleyebilir veya sağ alttaki + butonuyla yeni ilan ekleyebilirsiniz.",
                                fontSize = 13.sp,
                                color = MaunTextMuted
                            )
                        }
                    }
                }
            } else {
                items(filteredItems, key = { it.id }) { item ->
                    LostItemCard(
                        item = item,
                        onClick = { onItemClick(item) },
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                    )
                }
            }
        }

        FloatingActionButton(
            onClick = onAddClick,
            shape = CircleShape,
            containerColor = MaunCrimson,
            contentColor = Color.White,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.Add,
                contentDescription = "Yeni İlan Ekle",
                modifier = Modifier.size(28.dp)
            )
        }
    }
}

@Composable
private fun HeroHeaderWithSearch(
    searchQuery: String,
    pendingClaimsCount: Int,
    isSyncing: Boolean,
    onSearchChange: (String) -> Unit,
    onRefreshClick: () -> Unit,
    onNotificationClick: () -> Unit,
    onClearFilters: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(MaunCrimsonDark, MaunCrimson)
                ),
                shape = RoundedCornerShape(bottomStart = 24.dp, bottomEnd = 24.dp)
            )
    ) {
        // Arka planda hafif kampüs binası deseni
        Canvas(
            modifier = Modifier
                .matchParentSize()
        ) {
            val tint = Color.White.copy(alpha = 0.06f)
            drawRect(
                color = tint,
                topLeft = Offset(size.width * 0.62f, size.height * 0.12f),
                size = Size(size.width * 0.34f, size.height * 0.88f)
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
                    Text(
                        text = "MAUN Kayıp Eşya",
                        color = Color.White,
                        fontSize = 23.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Kampüs'te kaybolan eşyalar,\nöğrencilerle yeniden buluşuyor.",
                        color = Color.White.copy(alpha = 0.86f),
                        fontSize = 13.sp,
                        lineHeight = 18.sp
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

            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = searchQuery,
                onValueChange = onSearchChange,
                placeholder = {
                    Text(
                        text = "Eşya, bina veya kategori ara...",
                        fontSize = 14.sp,
                        color = MaunTextMuted
                    )
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = "Ara",
                        tint = MaunTextMuted
                    )
                },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { onSearchChange("") }) {
                            Icon(
                                imageVector = Icons.Rounded.Clear,
                                contentDescription = "Temizle",
                                tint = MaunTextMuted
                            )
                        }
                    } else {
                        IconButton(onClick = onClearFilters) {
                            Icon(
                                imageVector = Icons.Rounded.Tune,
                                contentDescription = "Filtreleri Sıfırla",
                                tint = MaunCrimson
                            )
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = Color.White,
                    unfocusedContainerColor = Color.White,
                    focusedBorderColor = Color.White,
                    unfocusedBorderColor = Color.Transparent
                ),
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun HomeScreenPreview() {
    MaunKayipEsyaTheme {
        HomeScreen(
            items = InMemoryItemRepository().getAllItems(),
            onAddClick = {},
            onItemClick = {},
            onSeeAllClick = {}
        )
    }
}
