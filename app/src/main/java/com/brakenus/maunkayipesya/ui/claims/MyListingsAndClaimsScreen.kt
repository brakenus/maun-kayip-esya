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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Inbox
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.brakenus.maunkayipesya.data.UserProfile
import com.brakenus.maunkayipesya.model.ClaimStatus
import com.brakenus.maunkayipesya.model.ItemClaim
import com.brakenus.maunkayipesya.model.LostItem
import com.brakenus.maunkayipesya.ui.components.LostItemCard
import com.brakenus.maunkayipesya.ui.theme.MaunBackground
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

/**
 * Giriş yapan kullanıcının kendi ilanlarını, ilanlarına gelen sahiplik taleplerini
 * (Onayla / Reddet) ve başkalarına gönderdiği talepleri yönettiği ekran.
 */
@OptIn(ExperimentalMaterial3Api::class)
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

    val myItems = remember(allItems, currentUser.email) {
        allItems.filter { it.ownerEmail.equals(currentUser.email, ignoreCase = true) }
    }
    val myItemIds = remember(myItems) { myItems.map { it.id }.toSet() }

    val incomingClaims = remember(allClaims, myItemIds) {
        allClaims.filter { it.itemId in myItemIds }
    }
    val outgoingClaims = remember(allClaims, currentUser.email) {
        allClaims.filter { it.claimantEmail.equals(currentUser.email, ignoreCase = true) }
    }

    val pendingIncomingCount = remember(incomingClaims) {
        incomingClaims.count { it.status == ClaimStatus.PENDING }
    }

    Scaffold(
        containerColor = MaunBackground,
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "İlanlarım ve Talepler",
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            fontSize = 18.sp
                        )
                        Text(
                            text = "${myItems.size} ilanım • $pendingIncomingCount bekleyen talep",
                            color = Color.White.copy(alpha = 0.85f),
                            fontSize = 11.sp
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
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
                .background(MaunBackground)
        ) {
            // 3 Sekmeli Yönetim Çubuğu
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                shape = RoundedCornerShape(14.dp),
                color = Color.White,
                border = BorderStroke(1.dp, MaunBorder),
                shadowElevation = 1.dp
            ) {
                Row(
                    modifier = Modifier.padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    ManagementTabChip(
                        label = "Gelen (${incomingClaims.size})",
                        selected = selectedTab == 0,
                        onClick = { selectedTab = 0 },
                        modifier = Modifier.weight(1f)
                    )
                    ManagementTabChip(
                        label = "İlanlarım (${myItems.size})",
                        selected = selectedTab == 1,
                        onClick = { selectedTab = 1 },
                        modifier = Modifier.weight(1f)
                    )
                    ManagementTabChip(
                        label = "Taleplerim (${outgoingClaims.size})",
                        selected = selectedTab == 2,
                        onClick = { selectedTab = 2 },
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                when (selectedTab) {
                    0 -> {
                        if (incomingClaims.isEmpty()) {
                            item {
                                EmptyManagementCard(
                                    title = "Henüz gelen sahiplik talebi yok",
                                    subtitle = "Açtığınız ilanlara diğer öğrenciler doğrulama sorusunu yanıtlayıp talep gönderdiğinde burada listelenir."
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
                                    title = "Henüz oluşturduğunuz ilan yok",
                                    subtitle = "Kampüste kaybettiğiniz veya bulduğunuz bir eşyayı fotoğraflı olarak hemen paylaşabilirsiniz.",
                                    actionLabel = "Yeni İlan Oluştur",
                                    onActionClick = onCreateItemClick
                                )
                            }
                        } else {
                            items(myItems, key = { it.id }) { item ->
                                LostItemCard(
                                    item = item,
                                    onClick = { onItemClick(item.id) }
                                )
                            }
                        }
                    }

                    2 -> {
                        if (outgoingClaims.isEmpty()) {
                            item {
                                EmptyManagementCard(
                                    title = "Gönderdiğiniz sahiplik talebi yok",
                                    subtitle = "Size ait olduğunu düşündüğünüz bir ilanın detayına girip doğrulama sorusunu yanıtlayarak talep oluşturabilirsiniz."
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

                item { Spacer(modifier = Modifier.height(16.dp)) }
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
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(10.dp),
        color = if (selected) MaunCrimson else Color.Transparent
    ) {
        Box(
            modifier = Modifier.padding(vertical = 10.dp, horizontal = 4.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = label,
                fontSize = 12.sp,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                color = if (selected) Color.White else MaunTextMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun ClaimStatusBadge(status: ClaimStatus, modifier: Modifier = Modifier) {
    val (bg, fg) = when (status) {
        ClaimStatus.PENDING -> StatusFoundBg to StatusFoundText
        ClaimStatus.APPROVED -> StatusDeliveredBg to StatusDeliveredText
        ClaimStatus.REJECTED -> StatusLostBg to StatusLostText
    }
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
private fun IncomingClaimCard(
    claim: ItemClaim,
    onOpenItem: () -> Unit,
    onApprove: () -> Unit,
    onReject: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onOpenItem),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = claim.itemTitle,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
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
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Person,
                    contentDescription = null,
                    tint = MaunCrimson,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = "${claim.claimantName} • ${claim.claimantRole}",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaunTextDark
                )
            }

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                color = MaunBackground
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "Verilen Yanıt: \"${claim.answerText}\"",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaunTextDark
                    )
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = if (claim.isAnswerMatch) StatusSecurityBg else MaunRoseSoft
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.VerifiedUser,
                                contentDescription = null,
                                tint = if (claim.isAnswerMatch) StatusSecurityText else MaunCrimson,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = if (claim.isAnswerMatch) {
                                    "Gizli cevabınızla birebir eşleşiyor"
                                } else {
                                    "Gizli cevabınızdan farklı"
                                },
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = if (claim.isAnswerMatch) StatusSecurityText else MaunCrimson
                            )
                        }
                    }

                    if (claim.contactNote.isNotBlank()) {
                        Text(
                            text = "Teslim Notu: ${claim.contactNote}",
                            fontSize = 12.sp,
                            color = MaunTextMuted
                        )
                    }
                }
            }

            Text(
                text = "Talep Tarihi: ${claim.createdAt}",
                fontSize = 11.sp,
                color = MaunTextMuted
            )

            if (claim.status == ClaimStatus.PENDING) {
                HorizontalDivider(color = MaunBorder)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onReject,
                        modifier = Modifier
                            .weight(1f)
                            .height(44.dp),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, MaunCrimson)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = null,
                            tint = MaunCrimson,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Reddet",
                            color = MaunCrimson,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Button(
                        onClick = onApprove,
                        modifier = Modifier
                            .weight(1.3f)
                            .height(44.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = StatusSecurityText)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Onayla & Teslim Et",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1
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
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onOpenItem),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = claim.itemTitle,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaunTextDark,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = 8.dp)
                )
                ClaimStatusBadge(status = claim.status)
            }

            Text(
                text = "Gönderdiğiniz Yanıt: \"${claim.answerText}\"",
                fontSize = 13.sp,
                color = MaunTextDark
            )

            val statusMessage = when (claim.status) {
                ClaimStatus.PENDING -> "İlan sahibinin onayı bekleniyor."
                ClaimStatus.APPROVED -> "Talebiniz onaylandı! Eşyayı belirtilen danışma veya teslim noktasından alabilirsiniz."
                ClaimStatus.REJECTED -> "Talebiniz ilan sahibi tarafından reddedildi."
            }
            Text(
                text = statusMessage,
                fontSize = 12.sp,
                color = when (claim.status) {
                    ClaimStatus.APPROVED -> StatusSecurityText
                    ClaimStatus.REJECTED -> MaunCrimson
                    ClaimStatus.PENDING -> MaunTextMuted
                },
                fontWeight = FontWeight.Medium
            )

            Text(
                text = claim.createdAt,
                fontSize = 11.sp,
                color = MaunTextMuted
            )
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
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.Inbox,
                contentDescription = null,
                tint = MaunCrimson.copy(alpha = 0.7f),
                modifier = Modifier.size(36.dp)
            )
            Text(
                text = title,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = MaunTextDark
            )
            Text(
                text = subtitle,
                fontSize = 13.sp,
                color = MaunTextMuted,
                lineHeight = 18.sp
            )
            if (actionLabel != null && onActionClick != null) {
                Spacer(modifier = Modifier.height(6.dp))
                Button(
                    onClick = onActionClick,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MaunCrimson)
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(actionLabel, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
