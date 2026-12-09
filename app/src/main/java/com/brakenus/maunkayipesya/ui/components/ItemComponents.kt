package com.brakenus.maunkayipesya.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.rounded.VerifiedUser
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
import com.brakenus.maunkayipesya.ui.theme.LatoFontFamily
import com.brakenus.maunkayipesya.ui.theme.MaunOnSecondaryContainer
import com.brakenus.maunkayipesya.ui.theme.MaunOnTertiaryContainer
import com.brakenus.maunkayipesya.ui.theme.MaunOutlineVariant
import com.brakenus.maunkayipesya.ui.theme.MaunPrimaryContainer
import com.brakenus.maunkayipesya.ui.theme.MaunSecondaryContainer
import com.brakenus.maunkayipesya.ui.theme.MaunSurface
import com.brakenus.maunkayipesya.ui.theme.MaunSurfaceLow
import com.brakenus.maunkayipesya.ui.theme.MaunTertiaryContainer
import com.brakenus.maunkayipesya.ui.theme.MaunTextDark
import com.brakenus.maunkayipesya.ui.theme.MaunTextMuted
import com.brakenus.maunkayipesya.ui.theme.SoraFontFamily
import com.brakenus.maunkayipesya.ui.theme.SplineMonoFontFamily
import com.brakenus.maunkayipesya.ui.theme.StatusDeliveredBg
import com.brakenus.maunkayipesya.ui.theme.StatusDeliveredText
import com.brakenus.maunkayipesya.ui.theme.StatusFoundBg
import com.brakenus.maunkayipesya.ui.theme.StatusFoundText
import com.brakenus.maunkayipesya.ui.theme.StatusLostBg
import com.brakenus.maunkayipesya.ui.theme.StatusLostText
import com.brakenus.maunkayipesya.ui.theme.StatusSecurityBg
import com.brakenus.maunkayipesya.ui.theme.StatusSecurityText

private val CardShape = RoundedCornerShape(12.dp)
private val PillShape = RoundedCornerShape(999.dp)
private val BadgeSmallShape = RoundedCornerShape(6.dp)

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
        shape = PillShape,
        color = bg
    ) {
        Text(
            text = status.label,
            color = fg,
            fontFamily = LatoFontFamily,
            fontSize = 11.sp,
            lineHeight = 14.sp,
            letterSpacing = 0.2.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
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
        horizontalArrangement = Arrangement.spacedBy(6.dp)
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
            .clip(PillShape)
            .clickable(onClick = onClick),
        shape = PillShape,
        color = if (selected) MaunPrimaryContainer else MaunSurface,
        border = if (selected) null else BorderStroke(1.dp, MaunOutlineVariant),
        shadowElevation = 0.dp
    ) {
        Text(
            text = label,
            color = if (selected) Color.White else MaunTextDark,
            fontFamily = LatoFontFamily,
            fontSize = 12.sp,
            lineHeight = 16.sp,
            letterSpacing = 0.1.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
        )
    }
}

@Composable
fun OwnerBadge(modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = PillShape,
        color = MaunPrimaryContainer
    ) {
        Text(
            text = "İlanım",
            color = Color.White,
            fontFamily = LatoFontFamily,
            fontSize = 11.sp,
            lineHeight = 14.sp,
            letterSpacing = 0.2.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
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
        shape = BadgeSmallShape,
        color = MaunSecondaryContainer
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.VerifiedUser,
                contentDescription = null,
                tint = MaunOnSecondaryContainer,
                modifier = Modifier.size(12.dp)
            )
            Text(
                text = securityUnit,
                fontFamily = LatoFontFamily,
                fontSize = 11.sp,
                lineHeight = 14.sp,
                letterSpacing = 0.2.sp,
                fontWeight = FontWeight.Bold,
                color = MaunOnSecondaryContainer,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun PendingSyncPill(compact: Boolean = false) {
    Surface(
        shape = BadgeSmallShape,
        color = MaunTertiaryContainer
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.CloudUpload,
                contentDescription = null,
                tint = MaunOnTertiaryContainer,
                modifier = Modifier.size(11.dp)
            )
            Text(
                text = if (compact) "Senkron Bekliyor" else "Senkronizasyon Bekliyor",
                fontFamily = LatoFontFamily,
                fontSize = 10.sp,
                lineHeight = 13.sp,
                fontWeight = FontWeight.Bold,
                color = MaunOnTertiaryContainer,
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
            .alpha(if (isArchived) 0.78f else 1f)
            .clip(CardShape)
            .clickable(onClick = onClick),
        shape = CardShape,
        colors = CardDefaults.cardColors(
            containerColor = if (isArchived) MaunSurfaceLow else MaunSurface
        ),
        border = BorderStroke(1.dp, MaunOutlineVariant),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            val photoBitmap = rememberSavedItemPhoto(item.photoPath, item.photoUrl)
            Box(
                modifier = Modifier
                    .size(68.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(MaunSurfaceLow)
                    .border(1.dp, MaunOutlineVariant, RoundedCornerShape(10.dp)),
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
                        color = Color.Black.copy(alpha = 0.56f)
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
                        tint = MaunPrimaryContainer,
                        modifier = Modifier.size(26.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.width(10.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = item.title,
                        fontFamily = SoraFontFamily,
                        fontSize = 15.sp,
                        lineHeight = 20.sp,
                        letterSpacing = (-0.1).sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaunTextDark,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier
                            .weight(1f)
                            .padding(end = 8.dp)
                    )
                    StatusBadge(status = item.status)
                }

                Spacer(modifier = Modifier.height(3.dp))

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
                        text = "${item.locationScope.label} • ${item.locationDetail}",
                        fontFamily = LatoFontFamily,
                        fontSize = 12.sp,
                        lineHeight = 16.sp,
                        color = MaunTextMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Spacer(modifier = Modifier.height(3.dp))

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
                        text = item.createdAt,
                        fontFamily = SplineMonoFontFamily,
                        fontSize = 11.sp,
                        lineHeight = 14.sp,
                        fontWeight = FontWeight.Medium,
                        color = MaunTextMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "• ${item.category}",
                        fontFamily = LatoFontFamily,
                        fontSize = 11.sp,
                        lineHeight = 14.sp,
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
                            PendingSyncPill(compact = false)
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
            .alpha(if (isArchived) 0.78f else 1f)
            .clip(CardShape)
            .clickable(onClick = onClick),
        shape = CardShape,
        colors = CardDefaults.cardColors(
            containerColor = if (isArchived) MaunSurfaceLow else MaunSurface
        ),
        border = BorderStroke(1.dp, MaunOutlineVariant),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(112.dp)
                    .background(MaunSurfaceLow),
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
                            tint = MaunPrimaryContainer,
                            modifier = Modifier.size(30.dp)
                        )
                        Text(
                            text = item.category,
                            fontFamily = LatoFontFamily,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaunPrimaryContainer.copy(alpha = 0.85f),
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
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = item.title,
                    fontFamily = SoraFontFamily,
                    fontSize = 14.sp,
                    lineHeight = 19.sp,
                    letterSpacing = (-0.1).sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaunTextDark,
                    maxLines = 2,
                    minLines = 2,
                    overflow = TextOverflow.Ellipsis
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
                        fontFamily = LatoFontFamily,
                        fontSize = 12.sp,
                        lineHeight = 16.sp,
                        color = MaunTextMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                if (item.securityUnit.isNotBlank()) {
                    SecurityUnitBadge(securityUnit = item.securityUnit)
                }

                if (item.pendingSync) {
                    PendingSyncPill(compact = true)
                }

                Text(
                    text = item.createdAt,
                    fontFamily = SplineMonoFontFamily,
                    fontSize = 11.sp,
                    lineHeight = 14.sp,
                    fontWeight = FontWeight.Medium,
                    color = MaunTextMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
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
            .width(220.dp)
            .clip(CardShape)
            .clickable(onClick = onClick),
        shape = CardShape,
        colors = CardDefaults.cardColors(containerColor = MaunSurface),
        border = BorderStroke(1.dp, MaunOutlineVariant),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(112.dp)
                    .background(MaunSurfaceLow),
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
                        tint = MaunPrimaryContainer,
                        modifier = Modifier.size(32.dp)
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
                    .padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = item.title,
                    fontFamily = SoraFontFamily,
                    fontSize = 15.sp,
                    lineHeight = 20.sp,
                    letterSpacing = (-0.1).sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaunTextDark,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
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
                        text = "${item.locationScope.label} • ${item.locationDetail}",
                        fontFamily = LatoFontFamily,
                        fontSize = 12.sp,
                        lineHeight = 16.sp,
                        color = MaunTextMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                if (item.securityUnit.isNotBlank()) {
                    SecurityUnitBadge(securityUnit = item.securityUnit)
                }

                Text(
                    text = item.createdAt,
                    fontFamily = SplineMonoFontFamily,
                    fontSize = 11.sp,
                    lineHeight = 14.sp,
                    fontWeight = FontWeight.Medium,
                    color = MaunTextMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
