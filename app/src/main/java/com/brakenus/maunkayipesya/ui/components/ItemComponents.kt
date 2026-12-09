package com.brakenus.maunkayipesya.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.Checkroom
import androidx.compose.material.icons.rounded.CloudUpload
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.brakenus.maunkayipesya.data.rememberSavedItemPhoto
import com.brakenus.maunkayipesya.model.ItemStatus
import com.brakenus.maunkayipesya.model.LostItem
import com.brakenus.maunkayipesya.ui.theme.MaunBorder
import com.brakenus.maunkayipesya.ui.theme.MaunCrimson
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

fun categoryIcon(category: String): ImageVector = when {
    category.contains("Kimlik", ignoreCase = true) || category.contains("Kart", ignoreCase = true) ->
        Icons.Rounded.Badge
    category.contains("Elektronik", ignoreCase = true) ->
        Icons.Rounded.Headphones
    category.contains("Cüzdan", ignoreCase = true) || category.contains("Çanta", ignoreCase = true) ->
        Icons.Rounded.AccountBalanceWallet
    category.contains("Kitap", ignoreCase = true) || category.contains("Not", ignoreCase = true) ->
        Icons.AutoMirrored.Rounded.MenuBook
    category.contains("Anahtar", ignoreCase = true) ->
        Icons.Rounded.Key
    category.contains("Giyim", ignoreCase = true) ->
        Icons.Rounded.Checkroom
    else -> Icons.Rounded.Category
}

fun statusColors(status: ItemStatus): Pair<Color, Color> = when (status) {
    ItemStatus.LOST -> StatusLostBg to StatusLostText
    ItemStatus.FOUND -> StatusFoundBg to StatusFoundText
    ItemStatus.AT_SECURITY -> StatusSecurityBg to StatusSecurityText
    ItemStatus.DELIVERED -> StatusDeliveredBg to StatusDeliveredText
}

@Composable
fun StatusBadge(status: ItemStatus, modifier: Modifier = Modifier) {
    val (bg, fg) = statusColors(status)
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(10.dp),
        color = bg
    ) {
        Text(
            text = status.label,
            color = fg,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        )
    }
}

@Composable
fun StatusFilterRow(
    items: List<LostItem>,
    selectedStatus: ItemStatus?,
    onSelectStatus: (ItemStatus?) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        PillFilterChip(
            label = "Tümü (${items.size})",
            selected = selectedStatus == null,
            onClick = { onSelectStatus(null) }
        )
        ItemStatus.entries.forEach { status ->
            val count = items.count { it.status == status }
            PillFilterChip(
                label = "${status.label} ($count)",
                selected = selectedStatus == status,
                onClick = {
                    onSelectStatus(if (selectedStatus == status) null else status)
                }
            )
        }
    }
}

@Composable
private fun PillFilterChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(20.dp),
        color = if (selected) MaunCrimson else Color.White,
        border = if (selected) null else BorderStroke(1.dp, MaunBorder),
        shadowElevation = if (selected) 2.dp else 0.dp
    ) {
        Text(
            text = label,
            color = if (selected) Color.White else MaunTextDark,
            fontSize = 13.sp,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
        )
    }
}

@Composable
fun OwnerBadge(modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(8.dp),
        color = MaunCrimson
    ) {
        Text(
            text = "İlanım",
            color = Color.White,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
        )
    }
}

@Composable
fun SecurityUnitBadge(
    securityUnit: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(8.dp),
        color = StatusSecurityBg
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.Security,
                contentDescription = null,
                tint = StatusSecurityText,
                modifier = Modifier.size(11.dp)
            )
            Text(
                text = securityUnit,
                fontSize = 10.sp,
                fontWeight = FontWeight.SemiBold,
                color = StatusSecurityText,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LostItemCard(
    item: LostItem,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    isMine: Boolean = false
) {
    val isArchived = item.status == ItemStatus.DELIVERED
    Card(
        modifier = modifier
            .fillMaxWidth()
            .alpha(if (isArchived) 0.76f else 1f)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isArchived) Color(0xFFFDFDFE) else Color.White
        ),
        border = if (isArchived) BorderStroke(1.dp, MaunBorder) else null,
        elevation = CardDefaults.cardElevation(defaultElevation = if (isArchived) 0.dp else 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            val photoBitmap = rememberSavedItemPhoto(item.photoPath, item.photoUrl)
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(MaunRoseSoft.copy(alpha = 0.7f)),
                contentAlignment = Alignment.Center
            ) {
                if (photoBitmap != null) {
                    Image(
                        bitmap = photoBitmap,
                        contentDescription = item.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Surface(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(4.dp)
                            .size(18.dp),
                        shape = CircleShape,
                        color = Color.Black.copy(alpha = 0.58f)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.CameraAlt,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(11.dp)
                            )
                        }
                    }
                } else {
                    Icon(
                        imageVector = categoryIcon(item.category),
                        contentDescription = item.category,
                        tint = MaunCrimson,
                        modifier = Modifier.size(28.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = item.title,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaunTextDark,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier
                            .weight(1f)
                            .padding(end = 8.dp)
                    )
                    StatusBadge(status = item.status)
                }

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = "${item.locationScope.label} • ${item.locationDetail}",
                    fontSize = 12.sp,
                    color = MaunTextMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(4.dp))

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.Schedule,
                        contentDescription = null,
                        tint = MaunTextMuted,
                        modifier = Modifier.size(13.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "${item.createdAt} • ${item.category}",
                        fontSize = 11.sp,
                        color = MaunTextMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                val hasBadges = isMine || item.securityUnit.isNotBlank() || item.pendingSync
                if (hasBadges) {
                    Spacer(modifier = Modifier.height(6.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        if (isMine) {
                            OwnerBadge()
                        }
                        if (item.securityUnit.isNotBlank()) {
                            SecurityUnitBadge(securityUnit = item.securityUnit)
                        }
                        if (item.pendingSync) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = Color(0xFFFEF3C7)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.CloudUpload,
                                        contentDescription = null,
                                        tint = Color(0xFFB45309),
                                        modifier = Modifier.size(12.dp)
                                    )
                                    Text(
                                        text = "Senkronizasyon Bekliyor",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFFB45309)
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
fun LostItemGridCard(
    item: LostItem,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    isMine: Boolean = false
) {
    val isArchived = item.status == ItemStatus.DELIVERED
    val photoBitmap = rememberSavedItemPhoto(item.photoPath, item.photoUrl)

    Card(
        modifier = modifier
            .fillMaxWidth()
            .alpha(if (isArchived) 0.76f else 1f)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isArchived) Color(0xFFFDFDFE) else Color.White
        ),
        border = if (isArchived) BorderStroke(1.dp, MaunBorder) else null,
        elevation = CardDefaults.cardElevation(defaultElevation = if (isArchived) 0.dp else 2.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(126.dp)
                    .background(MaunRoseSoft.copy(alpha = 0.65f)),
                contentAlignment = Alignment.Center
            ) {
                if (photoBitmap != null) {
                    Image(
                        bitmap = photoBitmap,
                        contentDescription = item.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Surface(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(8.dp)
                            .size(22.dp),
                        shape = CircleShape,
                        color = Color.Black.copy(alpha = 0.56f)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.CameraAlt,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(12.dp)
                            )
                        }
                    }
                } else {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = categoryIcon(item.category),
                            contentDescription = item.category,
                            tint = MaunCrimson,
                            modifier = Modifier.size(34.dp)
                        )
                        Text(
                            text = item.category,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaunCrimson.copy(alpha = 0.8f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                StatusBadge(
                    status = item.status,
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(8.dp)
                )

                if (isMine) {
                    OwnerBadge(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(8.dp)
                    )
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Text(
                    text = item.title,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaunTextDark,
                    maxLines = 2,
                    minLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    lineHeight = 18.sp
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.LocationOn,
                        contentDescription = null,
                        tint = MaunTextMuted,
                        modifier = Modifier.size(13.dp)
                    )
                    Text(
                        text = item.locationDetail,
                        fontSize = 11.sp,
                        color = MaunTextMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                if (item.securityUnit.isNotBlank()) {
                    SecurityUnitBadge(securityUnit = item.securityUnit)
                }

                if (item.pendingSync) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = Color(0xFFFEF3C7)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CloudUpload,
                                contentDescription = null,
                                tint = Color(0xFFB45309),
                                modifier = Modifier.size(11.dp)
                            )
                            Text(
                                text = "Senkron Bekliyor",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFB45309),
                                maxLines = 1
                            )
                        }
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Schedule,
                        contentDescription = null,
                        tint = MaunTextMuted,
                        modifier = Modifier.size(12.dp)
                    )
                    Text(
                        text = item.createdAt,
                        fontSize = 10.sp,
                        color = MaunTextMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
fun ActiveShowcaseCard(
    item: LostItem,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    isMine: Boolean = false
) {
    val photoBitmap = rememberSavedItemPhoto(item.photoPath, item.photoUrl)

    Card(
        modifier = modifier
            .width(236.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(118.dp)
                    .background(MaunRoseSoft.copy(alpha = 0.65f)),
                contentAlignment = Alignment.Center
            ) {
                if (photoBitmap != null) {
                    Image(
                        bitmap = photoBitmap,
                        contentDescription = item.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Surface(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(8.dp)
                            .size(22.dp),
                        shape = CircleShape,
                        color = Color.Black.copy(alpha = 0.56f)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.CameraAlt,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(12.dp)
                            )
                        }
                    }
                } else {
                    Icon(
                        imageVector = categoryIcon(item.category),
                        contentDescription = item.category,
                        tint = MaunCrimson,
                        modifier = Modifier.size(36.dp)
                    )
                }

                StatusBadge(
                    status = item.status,
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(8.dp)
                )

                if (isMine) {
                    OwnerBadge(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(8.dp)
                    )
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = item.title,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaunTextDark,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Text(
                    text = "${item.locationScope.label} • ${item.locationDetail}",
                    fontSize = 12.sp,
                    color = MaunTextMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                if (item.securityUnit.isNotBlank()) {
                    SecurityUnitBadge(securityUnit = item.securityUnit)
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
                        text = "${item.createdAt} • ${item.category}",
                        fontSize = 11.sp,
                        color = MaunTextMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}
