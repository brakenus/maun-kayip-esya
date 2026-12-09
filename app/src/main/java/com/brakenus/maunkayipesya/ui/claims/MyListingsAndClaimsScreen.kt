package com.brakenus.maunkayipesya.ui.claims

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Inbox
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.brakenus.maunkayipesya.data.UserProfile
import com.brakenus.maunkayipesya.model.ClaimStatus
import com.brakenus.maunkayipesya.model.ItemClaim
import com.brakenus.maunkayipesya.model.LostItem
import com.brakenus.maunkayipesya.ui.components.LostItemCard
import com.brakenus.maunkayipesya.ui.theme.LatoFontFamily
import com.brakenus.maunkayipesya.ui.theme.MaunBackground
import com.brakenus.maunkayipesya.ui.theme.MaunError
import com.brakenus.maunkayipesya.ui.theme.MaunErrorContainer
import com.brakenus.maunkayipesya.ui.theme.MaunOnErrorContainer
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
import com.brakenus.maunkayipesya.ui.theme.StatusDeliveredBg
import com.brakenus.maunkayipesya.ui.theme.StatusDeliveredText
import com.brakenus.maunkayipesya.ui.theme.StatusLostBg
import com.brakenus.maunkayipesya.ui.theme.StatusLostText

private val CardShape = RoundedCornerShape(12.dp)
private val InnerBoxShape = RoundedCornerShape(10.dp)
private val PillShape = RoundedCornerShape(999.dp)
private val HeaderBottomShape = RoundedCornerShape(bottomStart = 22.dp, bottomEnd = 22.dp)

/**
 * Giriş yapan kullanıcının kendi ilanlarını, ilanlarına gelen sahiplik taleplerini
 * (Onayla / Reddet) ve başkalarına gönderdiği talepleri yönettiği ekran.
 */
@Composable
fun MyListingsAndClaimsScreen(
    currentUser: UserProfile,
    allItems: List<LostItem>,
    allClaims: List<ItemClaim>,
    initialTab: Int = 0,
    onBack: () -> Unit,
    onItemClick: (String) -> Unit,
    onCreateItemClick: () -> Unit,
    onApproveClaim: (ItemClaim) -> Unit,
    onRejectClaim: (ItemClaim) -> Unit
) {
    var selectedTab by rememberSaveable(initialTab) { mutableIntStateOf(initialTab.coerceIn(0, 2)) }

    val myItems = remember(allItems, currentUser.uid, currentUser.email) {
        allItems.filter {
            (it.ownerId.isNotBlank() && it.ownerId == currentUser.uid) ||
                it.ownerEmail.equals(currentUser.email, ignoreCase = true)
        }
    }
    val myItemIds = remember(myItems) { myItems.map { it.id }.toSet() }

    val incomingClaims = remember(allClaims, myItemIds, currentUser.uid) {
        allClaims.filter {
            it.itemId in myItemIds ||
                (it.itemOwnerId.isNotBlank() && it.itemOwnerId == currentUser.uid)
        }
    }
    val outgoingClaims = remember(allClaims, currentUser.uid, currentUser.email) {
        allClaims.filter {
            (it.claimantId.isNotBlank() && it.claimantId == currentUser.uid) ||
                it.claimantEmail.equals(currentUser.email, ignoreCase = true)
        }
    }

    val pendingIncomingCount = remember(incomingClaims) {
        incomingClaims.count { it.status == ClaimStatus.PENDING }
    }

    Scaffold(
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
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Surface(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .clickable(onClick = onBack),
                        shape = CircleShape,
                        color = MaunPrimary
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = "Geri",
                                tint = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "İlanlarım & Talepler",
                            fontFamily = SoraFontFamily,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            fontSize = 18.sp,
                            lineHeight = 24.sp,
                            letterSpacing = (-0.2).sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${myItems.size} ilanım • $pendingIncomingCount bekleyen talep",
                            fontFamily = LatoFontFamily,
                            color = Color.White.copy(alpha = 0.85f),
                            fontSize = 12.sp,
                            lineHeight = 16.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Surface(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .clickable(onClick = onCreateItemClick),
                        shape = CircleShape,
                        color = MaunPrimary
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.Add,
                                contentDescription = "Yeni İlan Oluştur",
                                tint = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaunBackground)
        ) {
            // Modern Segmented Full-Pill 3-Tab Bar
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                shape = PillShape,
                color = MaunSurfaceContainer,
                border = BorderStroke(1.dp, MaunOutlineVariant),
                shadowElevation = 0.dp
            ) {
                Row(
                    modifier = Modifier.padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    ManagementTabChip(
                        label = "Gelen Talepler (${incomingClaims.size})",
                        selected = selectedTab == 0,
                        onClick = { selectedTab = 0 },
                        modifier = Modifier.weight(1.25f)
                    )
                    ManagementTabChip(
                        label = "İlanlarım (${myItems.size})",
                        selected = selectedTab == 1,
                        onClick = { selectedTab = 1 },
                        modifier = Modifier.weight(0.9f)
                    )
                    ManagementTabChip(
                        label = "Taleplerim (${outgoingClaims.size})",
                        selected = selectedTab == 2,
                        onClick = { selectedTab = 2 },
                        modifier = Modifier.weight(0.95f)
                    )
                }
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(
                    start = 16.dp,
                    end = 16.dp,
                    top = 4.dp,
                    bottom = 24.dp
                ),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                when (selectedTab) {
                    0 -> {
                        if (incomingClaims.isEmpty()) {
                            item {
                                EmptyManagementCard(
                                    title = "Henüz gelen sahiplik talebi yok",
                                    subtitle = "Açtığın ilanlara diğer öğrenciler doğrulama sorusunu yanıtlayıp talep gönderdiğinde burada listelenir."
                                )
                            }
                        } else {
                            items(incomingClaims, key = { it.id }) { claim ->
                                IncomingClaimCard(
                                    claim = claim,
                                    onOpenItem = { onItemClick(claim.itemId) },
                                    onApprove = { onApproveClaim(claim) },
                                    onReject = { onRejectClaim(claim) }
                                )
                            }
                        }
                    }

                    1 -> {
                        if (myItems.isEmpty()) {
                            item {
                                EmptyManagementCard(
                                    title = "Henüz oluşturduğun ilan yok",
                                    subtitle = "Kampüste kaybettiğin veya bulduğun bir eşyayı fotoğraflı olarak hemen paylaşabilirsin.",
                                    actionLabel = "Yeni İlan Oluştur",
                                    onActionClick = onCreateItemClick
                                )
                            }
                        } else {
                            items(myItems, key = { it.id }) { item ->
                                LostItemCard(
                                    item = item,
                                    isMine = true,
                                    onClick = { onItemClick(item.id) }
                                )
                            }
                        }
                    }

                    2 -> {
                        if (outgoingClaims.isEmpty()) {
                            item {
                                EmptyManagementCard(
                                    title = "Gönderdiğin sahiplik talebi yok",
                                    subtitle = "Sana ait olduğunu düşündüğün bir ilanın detayına girip doğrulama sorusunu yanıtlayarak talep oluşturabilirsin."
                                )
                            }
                        } else {
                            items(outgoingClaims, key = { it.id }) { claim ->
                                OutgoingClaimCard(
                                    claim = claim,
                                    onOpenItem = { onItemClick(claim.itemId) }
                                )
                            }
                        }
                    }
                }

                item {
                    Spacer(
                        modifier = Modifier
                            .navigationBarsPadding()
                            .height(8.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun ManagementTabChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .clip(PillShape)
            .clickable(onClick = onClick),
        shape = PillShape,
        color = if (selected) MaunPrimaryContainer else Color.Transparent,
        shadowElevation = 0.dp
    ) {
        Box(
            modifier = Modifier.padding(vertical = 9.dp, horizontal = 6.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = label,
                fontFamily = LatoFontFamily,
                fontSize = 11.sp,
                lineHeight = 14.sp,
                letterSpacing = 0.1.sp,
                fontWeight = FontWeight.Bold,
                color = if (selected) Color.White else MaunTextMuted,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun ClaimStatusBadge(status: ClaimStatus, modifier: Modifier = Modifier) {
    val (bg, fg) = when (status) {
        ClaimStatus.PENDING -> MaunTertiaryContainer to MaunOnTertiaryContainer
        ClaimStatus.APPROVED -> StatusDeliveredBg to StatusDeliveredText
        ClaimStatus.REJECTED -> StatusLostBg to StatusLostText
    }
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
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
        )
    }
}

@Composable
private fun IncomingClaimCard(
    claim: ItemClaim,
    onOpenItem: () -> Unit,
    onApprove: () -> Unit,
    onReject: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(CardShape)
            .clickable(onClick = onOpenItem),
        shape = CardShape,
        colors = CardDefaults.cardColors(containerColor = MaunSurface),
        border = BorderStroke(1.dp, MaunOutlineVariant),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = claim.itemTitle,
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
                ClaimStatusBadge(status = claim.status)
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    modifier = Modifier.size(26.dp),
                    shape = CircleShape,
                    color = MaunSurfaceLow,
                    border = BorderStroke(1.dp, MaunOutlineVariant)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.Person,
                            contentDescription = null,
                            tint = MaunPrimaryContainer,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
                Text(
                    text = "${claim.claimantName} • ${claim.claimantRole}",
                    fontFamily = LatoFontFamily,
                    fontSize = 12.sp,
                    lineHeight = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaunTextDark,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = InnerBoxShape,
                color = MaunSurfaceLow,
                border = BorderStroke(1.dp, MaunOutlineVariant)
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "Verilen Yanıt",
                        fontFamily = LatoFontFamily,
                        fontSize = 11.sp,
                        lineHeight = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaunTextMuted
                    )
                    Text(
                        text = "\"${claim.answerText}\"",
                        fontFamily = LatoFontFamily,
                        fontSize = 14.sp,
                        lineHeight = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaunTextDark
                    )

                    if (claim.contactNote.isNotBlank()) {
                        HorizontalDivider(color = MaunOutlineVariant.copy(alpha = 0.7f))
                        Text(
                            text = "Teslim Notu: ${claim.contactNote}",
                            fontFamily = LatoFontFamily,
                            fontSize = 12.sp,
                            lineHeight = 16.sp,
                            color = MaunTextMuted
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.VerifiedUser,
                            contentDescription = null,
                            tint = MaunSecondary,
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            text = "Yanıtı kontrol edip Onayla veya Reddet kararı verebilirsin.",
                            fontFamily = LatoFontFamily,
                            fontSize = 11.sp,
                            lineHeight = 14.sp,
                            color = MaunTextMuted
                        )
                    }
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Schedule,
                    contentDescription = null,
                    tint = MaunTextMuted,
                    modifier = Modifier.size(13.dp)
                )
                Text(
                    text = claim.createdAt,
                    fontFamily = SplineMonoFontFamily,
                    fontSize = 11.sp,
                    lineHeight = 14.sp,
                    fontWeight = FontWeight.Medium,
                    color = MaunTextMuted
                )
            }

            if (claim.status == ClaimStatus.PENDING) {
                HorizontalDivider(color = MaunOutlineVariant)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = onReject,
                        modifier = Modifier
                            .weight(1f)
                            .height(42.dp),
                        shape = PillShape,
                        border = BorderStroke(1.dp, MaunError),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = null,
                            tint = MaunError,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Reddet",
                            color = MaunError,
                            fontFamily = LatoFontFamily,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1
                        )
                    }

                    Button(
                        onClick = onApprove,
                        modifier = Modifier
                            .weight(1.4f)
                            .height(42.dp),
                        shape = PillShape,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaunSecondary,
                            contentColor = Color.White
                        ),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = "Onayla & Teslim Et",
                            fontFamily = LatoFontFamily,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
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
private fun OutgoingClaimCard(
    claim: ItemClaim,
    onOpenItem: () -> Unit
) {
    val (statusBg, statusFg, statusMessage) = when (claim.status) {
        ClaimStatus.PENDING -> Triple(
            MaunTertiaryContainer.copy(alpha = 0.55f),
            MaunOnTertiaryContainer,
            "İlan sahibinin doğrulama onayı bekleniyor."
        )
        ClaimStatus.APPROVED -> Triple(
            MaunSecondaryContainer.copy(alpha = 0.5f),
            MaunOnSecondaryContainer,
            "Talebin onaylandı! Eşyayı belirtilen danışma veya teslim noktasından alabilirsin."
        )
        ClaimStatus.REJECTED -> Triple(
            MaunErrorContainer.copy(alpha = 0.65f),
            MaunOnErrorContainer,
            "Talebin ilan sahibi tarafından reddedildi."
        )
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(CardShape)
            .clickable(onClick = onOpenItem),
        shape = CardShape,
        colors = CardDefaults.cardColors(containerColor = MaunSurface),
        border = BorderStroke(1.dp, MaunOutlineVariant),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = claim.itemTitle,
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
                ClaimStatusBadge(status = claim.status)
            }

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = InnerBoxShape,
                color = MaunSurfaceLow,
                border = BorderStroke(1.dp, MaunOutlineVariant)
            ) {
                Column(
                    modifier = Modifier.padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "Gönderdiğin Yanıt: \"${claim.answerText}\"",
                        fontFamily = LatoFontFamily,
                        fontSize = 13.sp,
                        lineHeight = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaunTextDark
                    )
                    if (claim.contactNote.isNotBlank()) {
                        Text(
                            text = "Notun: ${claim.contactNote}",
                            fontFamily = LatoFontFamily,
                            fontSize = 12.sp,
                            lineHeight = 16.sp,
                            color = MaunTextMuted
                        )
                    }
                }
            }

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = InnerBoxShape,
                color = statusBg
            ) {
                Text(
                    text = statusMessage,
                    fontFamily = LatoFontFamily,
                    fontSize = 12.sp,
                    lineHeight = 17.sp,
                    fontWeight = FontWeight.Bold,
                    color = statusFg,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Schedule,
                    contentDescription = null,
                    tint = MaunTextMuted,
                    modifier = Modifier.size(13.dp)
                )
                Text(
                    text = claim.createdAt,
                    fontFamily = SplineMonoFontFamily,
                    fontSize = 11.sp,
                    lineHeight = 14.sp,
                    fontWeight = FontWeight.Medium,
                    color = MaunTextMuted
                )
            }
        }
    }
}

@Composable
private fun EmptyManagementCard(
    title: String,
    subtitle: String,
    actionLabel: String? = null,
    onActionClick: (() -> Unit)? = null
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = CardShape,
        colors = CardDefaults.cardColors(containerColor = MaunSurface),
        border = BorderStroke(1.dp, MaunOutlineVariant),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Surface(
                modifier = Modifier.size(48.dp),
                shape = CircleShape,
                color = MaunSurfaceLow,
                border = BorderStroke(1.dp, MaunOutlineVariant)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.Inbox,
                        contentDescription = null,
                        tint = MaunPrimaryContainer,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
            Text(
                text = title,
                fontFamily = SoraFontFamily,
                fontSize = 15.sp,
                lineHeight = 20.sp,
                fontWeight = FontWeight.SemiBold,
                color = MaunTextDark,
                textAlign = TextAlign.Center
            )
            Text(
                text = subtitle,
                fontFamily = LatoFontFamily,
                fontSize = 13.sp,
                lineHeight = 18.sp,
                color = MaunTextMuted,
                textAlign = TextAlign.Center
            )
            if (actionLabel != null && onActionClick != null) {
                Spacer(modifier = Modifier.height(6.dp))
                Button(
                    onClick = onActionClick,
                    shape = PillShape,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaunPrimaryContainer,
                        contentColor = Color.White
                    ),
                    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = actionLabel,
                        fontFamily = LatoFontFamily,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}
