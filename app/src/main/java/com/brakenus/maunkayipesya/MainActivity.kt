package com.brakenus.maunkayipesya

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.brakenus.maunkayipesya.data.ClaimRepository
import com.brakenus.maunkayipesya.data.ItemRepository
import com.brakenus.maunkayipesya.data.LocalJsonClaimRepository
import com.brakenus.maunkayipesya.data.LocalJsonItemRepository
import com.brakenus.maunkayipesya.data.UserSessionRepository
import com.brakenus.maunkayipesya.model.ClaimStatus
import com.brakenus.maunkayipesya.model.ItemClaim
import com.brakenus.maunkayipesya.model.ItemStatus
import com.brakenus.maunkayipesya.ui.auth.AuthScreen
import com.brakenus.maunkayipesya.ui.auth.WelcomeScreen
import com.brakenus.maunkayipesya.ui.claims.MyListingsAndClaimsScreen
import com.brakenus.maunkayipesya.ui.components.OfflineStatusBanner
import com.brakenus.maunkayipesya.ui.components.OfflineWarningDialog
import com.brakenus.maunkayipesya.ui.create.CreateItemScreen
import com.brakenus.maunkayipesya.ui.detail.ItemDetailScreen
import com.brakenus.maunkayipesya.ui.home.HomeScreen
import com.brakenus.maunkayipesya.ui.listings.ListingsScreen
import com.brakenus.maunkayipesya.ui.map.CampusMapScreen
import com.brakenus.maunkayipesya.ui.profile.ProfileScreen
import com.brakenus.maunkayipesya.ui.splash.SplashScreen
import com.brakenus.maunkayipesya.ui.theme.MaunBackground
import com.brakenus.maunkayipesya.ui.theme.MaunCrimson
import com.brakenus.maunkayipesya.ui.theme.MaunKayipEsyaTheme
import com.brakenus.maunkayipesya.ui.theme.MaunRoseSoft
import com.brakenus.maunkayipesya.ui.theme.MaunTextMuted
import com.brakenus.maunkayipesya.util.rememberConnectivityState
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

private enum class MainTab(val label: String, val icon: ImageVector) {
    HOME("Ana Sayfa", Icons.Rounded.Home),
    LISTINGS("İlanlar", Icons.AutoMirrored.Rounded.ReceiptLong),
    CREATE("Yeni İlan", Icons.Rounded.Add),
    MAP("Harita", Icons.Rounded.LocationOn),
    PROFILE("Profil", Icons.Rounded.Person)
}

private const val OVERLAY_NONE = "NONE"
private const val OVERLAY_CREATE = "CREATE"
private const val OVERLAY_DETAIL = "DETAIL"
private const val OVERLAY_MY_LISTINGS = "MY_LISTINGS"

/**
 * Uygulamanın tek Activity giriş noktası.
 * Splash → Karşılama / Giriş-Kayıt → 5 Sekmeli Ana Uygulama + Sahiplik Talepleri,
 * ekran döndürme durum koruması (rememberSaveable) ve canlı çevrimdışı uyarısını yönetir.
 */
class MainActivity : ComponentActivity() {
    private lateinit var repository: ItemRepository
    private lateinit var claimRepository: ClaimRepository
    private lateinit var sessionRepository: UserSessionRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        repository = LocalJsonItemRepository(applicationContext)
        claimRepository = LocalJsonClaimRepository(applicationContext)
        sessionRepository = UserSessionRepository(applicationContext)

        enableEdgeToEdge()
        setContent {
            MaunKayipEsyaTheme {
                // Ekran döndürmede (configuration change) korunacak tüm navigasyon durumları ilkel tiplerle saklanır
                var showSplash by rememberSaveable { mutableStateOf(true) }
                var authIsForm by rememberSaveable { mutableStateOf(false) }
                var authRegisterMode by rememberSaveable { mutableStateOf(false) }
                var selectedTabName by rememberSaveable { mutableStateOf(MainTab.HOME.name) }
                var overlayType by rememberSaveable { mutableStateOf(OVERLAY_NONE) }
                var overlayItemId by rememberSaveable { mutableStateOf("") }
                var myListingsInitialTab by rememberSaveable { mutableIntStateOf(0) }
                var listingsLocationFilter by rememberSaveable { mutableStateOf("") }

                var currentUser by remember { mutableStateOf(sessionRepository.getCurrentUser()) }
                var items by remember { mutableStateOf(repository.getAllItems()) }
                var claims by remember { mutableStateOf(claimRepository.getAllClaims()) }

                val snackbarHostState = remember { SnackbarHostState() }
                val scope = rememberCoroutineScope()
                val trLocale = remember { Locale.forLanguageTag("tr-TR") }

                // Canlı internet bağlantısı takibi ve çevrimdışı uyarı penceresi durumu
                val connectivity = rememberConnectivityState()
                var dismissedOfflineDialog by rememberSaveable { mutableStateOf(false) }
                var offlineRetryFeedback by rememberSaveable { mutableStateOf<String?>(null) }

                LaunchedEffect(connectivity.isOnline) {
                    if (connectivity.isOnline) {
                        dismissedOfflineDialog = false
                        offlineRetryFeedback = null
                    }
                }

                LaunchedEffect(Unit) {
                    repository.consumeLastError()?.let { msg ->
                        snackbarHostState.showSnackbar(msg)
                    }
                    claimRepository.consumeLastError()?.let { msg ->
                        snackbarHostState.showSnackbar(msg)
                    }
                }

                val selectedTab = MainTab.entries.firstOrNull { it.name == selectedTabName } ?: MainTab.HOME

                val handleRetryConnection: () -> Unit = {
                    val onlineNow = connectivity.recheck()
                    if (onlineNow) {
                        dismissedOfflineDialog = false
                        offlineRetryFeedback = null
                        scope.launch {
                            snackbarHostState.showSnackbar("İnternet bağlantısı yeniden sağlandı.")
                        }
                    } else {
                        dismissedOfflineDialog = false
                        offlineRetryFeedback = "Son kontrol (${connectivity.lastCheckedTime}): İnternet bağlantısı hâlâ yok."
                    }
                }

                BackHandler(
                    enabled = !showSplash && (
                        (currentUser == null && authIsForm) ||
                            (currentUser != null && (overlayType != OVERLAY_NONE || selectedTab != MainTab.HOME))
                        )
                ) {
                    if (currentUser == null) {
                        authIsForm = false
                    } else if (overlayType != OVERLAY_NONE) {
                        overlayType = OVERLAY_NONE
                        overlayItemId = ""
                    } else if (selectedTab != MainTab.HOME) {
                        selectedTabName = MainTab.HOME.name
                    }
                }

                Box(modifier = Modifier.fillMaxSize()) {
                    when {
                        showSplash -> {
                            SplashScreen(onFinished = { showSplash = false })
                        }

                        currentUser == null -> {
                            if (!authIsForm) {
                                WelcomeScreen(
                                    onStartRegister = {
                                        authRegisterMode = true
                                        authIsForm = true
                                    },
                                    onGoToLogin = {
                                        authRegisterMode = false
                                        authIsForm = true
                                    }
                                )
                            } else {
                                AuthScreen(
                                    initialRegisterMode = authRegisterMode,
                                    onBack = { authIsForm = false },
                                    onLoginSubmit = { email, password ->
                                        val result = sessionRepository.login(email, password)
                                        result.fold(
                                            onSuccess = { profile ->
                                                currentUser = profile
                                                selectedTabName = MainTab.HOME.name
                                                null
                                            },
                                            onFailure = { error -> error.message ?: "Giriş başarısız." }
                                        )
                                    },
                                    onRegisterSubmit = { fullName, email, password, role ->
                                        val result = sessionRepository.registerAndLogin(
                                            fullName = fullName,
                                            email = email,
                                            password = password,
                                            role = role
                                        )
                                        result.fold(
                                            onSuccess = { profile ->
                                                currentUser = profile
                                                selectedTabName = MainTab.HOME.name
                                                null
                                            },
                                            onFailure = { error -> error.message ?: "Kayıt başarısız." }
                                        )
                                    }
                                )
                            }
                        }

                        else -> {
                            val loggedInUser = currentUser!!
                            val myItemIds = remember(items, loggedInUser.email) {
                                items
                                    .filter { it.ownerEmail.equals(loggedInUser.email, ignoreCase = true) }
                                    .map { it.id }
                                    .toSet()
                            }
                            val pendingIncomingCount = remember(claims, myItemIds) {
                                claims.count { it.itemId in myItemIds && it.status == ClaimStatus.PENDING }
                            }

                            val approveClaimAction: (ItemClaim) -> Unit = { claim ->
                                val itemOwner = items.firstOrNull { it.id == claim.itemId }?.ownerEmail.orEmpty()
                                claimRepository.updateClaimStatus(
                                    claimId = claim.id,
                                    newStatus = ClaimStatus.APPROVED,
                                    reviewerEmail = loggedInUser.email,
                                    itemOwnerEmail = itemOwner
                                ).fold(
                                    onSuccess = { updatedClaims ->
                                        claims = updatedClaims
                                        repository.updateStatus(claim.itemId, ItemStatus.DELIVERED).fold(
                                            onSuccess = { updatedItems ->
                                                items = updatedItems
                                                scope.launch {
                                                    snackbarHostState.showSnackbar(
                                                        "Talep onaylandı ve ilan 'Teslim Edildi' olarak güncellendi."
                                                    )
                                                }
                                            },
                                            onFailure = { err ->
                                                scope.launch {
                                                    snackbarHostState.showSnackbar(
                                                        err.message ?: "İlan durumu güncellenemedi."
                                                    )
                                                }
                                            }
                                        )
                                    },
                                    onFailure = { err ->
                                        scope.launch {
                                            snackbarHostState.showSnackbar(
                                                err.message ?: "Talep onaylanamadı."
                                            )
                                        }
                                    }
                                )
                            }

                            val rejectClaimAction: (ItemClaim) -> Unit = { claim ->
                                val itemOwner = items.firstOrNull { it.id == claim.itemId }?.ownerEmail.orEmpty()
                                claimRepository.updateClaimStatus(
                                    claimId = claim.id,
                                    newStatus = ClaimStatus.REJECTED,
                                    reviewerEmail = loggedInUser.email,
                                    itemOwnerEmail = itemOwner
                                ).fold(
                                    onSuccess = { updatedClaims ->
                                        claims = updatedClaims
                                        scope.launch {
                                            snackbarHostState.showSnackbar("Sahiplik talebi reddedildi.")
                                        }
                                    },
                                    onFailure = { err ->
                                        scope.launch {
                                            snackbarHostState.showSnackbar(
                                                err.message ?: "Talep güncellenemedi."
                                            )
                                        }
                                    }
                                )
                            }

                            Column(modifier = Modifier.fillMaxSize()) {
                                if (!connectivity.isOnline && dismissedOfflineDialog) {
                                    OfflineStatusBanner(onRetryClick = handleRetryConnection)
                                }

                                Box(modifier = Modifier.weight(1f)) {
                                    when (overlayType) {
                                        OVERLAY_CREATE -> {
                                            CreateItemScreen(
                                                onBack = { overlayType = OVERLAY_NONE },
                                                onSave = { newItem ->
                                                    val ownedItem = newItem.copy(
                                                        ownerEmail = loggedInUser.email,
                                                        ownerName = loggedInUser.fullName
                                                    )
                                                    repository.addItem(ownedItem).fold(
                                                        onSuccess = { updatedList ->
                                                            items = updatedList
                                                            overlayType = OVERLAY_NONE
                                                            selectedTabName = MainTab.HOME.name
                                                        },
                                                        onFailure = { err ->
                                                            scope.launch {
                                                                snackbarHostState.showSnackbar(
                                                                    err.message ?: "İlan kaydedilemedi."
                                                                )
                                                            }
                                                        }
                                                    )
                                                }
                                            )
                                        }

                                        OVERLAY_MY_LISTINGS -> {
                                            MyListingsAndClaimsScreen(
                                                currentUser = loggedInUser,
                                                allItems = items,
                                                allClaims = claims,
                                                initialTab = myListingsInitialTab,
                                                onBack = { overlayType = OVERLAY_NONE },
                                                onItemClick = { id ->
                                                    overlayItemId = id
                                                    overlayType = OVERLAY_DETAIL
                                                },
                                                onCreateItemClick = { overlayType = OVERLAY_CREATE },
                                                onApproveClaim = approveClaimAction,
                                                onRejectClaim = rejectClaimAction
                                            )
                                        }

                                        OVERLAY_DETAIL -> {
                                            val selectedItem = items.firstOrNull { it.id == overlayItemId }
                                            if (selectedItem == null) {
                                                overlayType = OVERLAY_NONE
                                                overlayItemId = ""
                                            } else {
                                                val itemClaims = claims.filter { it.itemId == selectedItem.id }
                                                ItemDetailScreen(
                                                    item = selectedItem,
                                                    currentUser = loggedInUser,
                                                    claimsForItem = itemClaims,
                                                    onBack = {
                                                        overlayType = OVERLAY_NONE
                                                        overlayItemId = ""
                                                    },
                                                    onSubmitClaim = { answer, note ->
                                                        val expected = selectedItem.verificationAnswer
                                                            .trim()
                                                            .lowercase(trLocale)
                                                        val actual = answer.trim().lowercase(trLocale)
                                                        val matched = expected.isNotEmpty() && actual == expected
                                                        val formatter = SimpleDateFormat("dd.MM.yyyy, HH:mm", trLocale)
                                                        val newClaim = ItemClaim(
                                                            id = UUID.randomUUID().toString(),
                                                            itemId = selectedItem.id,
                                                            itemTitle = selectedItem.title,
                                                            claimantEmail = loggedInUser.email,
                                                            claimantName = loggedInUser.fullName,
                                                            claimantRole = loggedInUser.role,
                                                            answerText = answer.trim(),
                                                            contactNote = note.trim(),
                                                            isAnswerMatch = matched,
                                                            status = ClaimStatus.PENDING,
                                                            createdAt = formatter.format(Date())
                                                        )
                                                        claimRepository.submitClaim(newClaim).fold(
                                                            onSuccess = { updatedClaims ->
                                                                claims = updatedClaims
                                                                null
                                                            },
                                                            onFailure = { err ->
                                                                err.message ?: "Talep gönderilemedi."
                                                            }
                                                        )
                                                    },
                                                    onApproveClaim = approveClaimAction,
                                                    onRejectClaim = rejectClaimAction,
                                                    onMarkDelivered = { id ->
                                                        repository.updateStatus(id, ItemStatus.DELIVERED).fold(
                                                            onSuccess = { updated -> items = updated },
                                                            onFailure = { err ->
                                                                scope.launch {
                                                                    snackbarHostState.showSnackbar(
                                                                        err.message ?: "Durum güncellenemedi."
                                                                    )
                                                                }
                                                            }
                                                        )
                                                    },
                                                    onDelete = { id ->
                                                        repository.deleteItem(id, loggedInUser.email).fold(
                                                            onSuccess = { updated ->
                                                                items = updated
                                                                claimRepository.removeClaimsForItem(id).onSuccess {
                                                                    claims = it
                                                                }
                                                                overlayType = OVERLAY_NONE
                                                                overlayItemId = ""
                                                            },
                                                            onFailure = { err ->
                                                                scope.launch {
                                                                    snackbarHostState.showSnackbar(
                                                                        err.message ?: "İlan silinemedi."
                                                                    )
                                                                }
                                                            }
                                                        )
                                                    }
                                                )
                                            }
                                        }

                                        else -> {
                                            Scaffold(
                                                containerColor = MaunBackground,
                                                snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                                                bottomBar = {
                                                    NavigationBar(
                                                        containerColor = Color.White,
                                                        tonalElevation = 6.dp
                                                    ) {
                                                        MainTab.entries.forEach { tab ->
                                                            val isSelected = selectedTab == tab
                                                            NavigationBarItem(
                                                                selected = isSelected,
                                                                onClick = {
                                                                    if (tab == MainTab.CREATE) {
                                                                        overlayType = OVERLAY_CREATE
                                                                    } else {
                                                                        if (tab != MainTab.LISTINGS) {
                                                                            listingsLocationFilter = ""
                                                                        }
                                                                        selectedTabName = tab.name
                                                                    }
                                                                },
                                                                icon = {
                                                                    Icon(
                                                                        imageVector = tab.icon,
                                                                        contentDescription = tab.label
                                                                    )
                                                                },
                                                                label = {
                                                                    Text(
                                                                        text = tab.label,
                                                                        fontSize = 11.sp,
                                                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                                                        maxLines = 1
                                                                    )
                                                                },
                                                                colors = NavigationBarItemDefaults.colors(
                                                                    selectedIconColor = MaunCrimson,
                                                                    selectedTextColor = MaunCrimson,
                                                                    indicatorColor = MaunRoseSoft,
                                                                    unselectedIconColor = MaunTextMuted,
                                                                    unselectedTextColor = MaunTextMuted
                                                                )
                                                            )
                                                        }
                                                    }
                                                }
                                            ) { innerPadding ->
                                                when (selectedTab) {
                                                    MainTab.HOME -> {
                                                        HomeScreen(
                                                            items = items,
                                                            pendingClaimsCount = pendingIncomingCount,
                                                            onAddClick = { overlayType = OVERLAY_CREATE },
                                                            onItemClick = { item ->
                                                                overlayItemId = item.id
                                                                overlayType = OVERLAY_DETAIL
                                                            },
                                                            onSeeAllClick = {
                                                                listingsLocationFilter = ""
                                                                selectedTabName = MainTab.LISTINGS.name
                                                            },
                                                            onOpenClaims = {
                                                                myListingsInitialTab = 0
                                                                overlayType = OVERLAY_MY_LISTINGS
                                                            },
                                                            modifier = Modifier.padding(bottom = innerPadding.calculateBottomPadding())
                                                        )
                                                    }

                                                    MainTab.LISTINGS -> {
                                                        ListingsScreen(
                                                            items = items,
                                                            initialLocationFilter = listingsLocationFilter,
                                                            onItemClick = { item ->
                                                                overlayItemId = item.id
                                                                overlayType = OVERLAY_DETAIL
                                                            },
                                                            modifier = Modifier.padding(bottom = innerPadding.calculateBottomPadding())
                                                        )
                                                    }

                                                    MainTab.MAP -> {
                                                        CampusMapScreen(
                                                            items = items,
                                                            isOnline = connectivity.isOnline,
                                                            onRetryConnection = handleRetryConnection,
                                                            onLocationFilterClick = { keyword ->
                                                                listingsLocationFilter = keyword
                                                                selectedTabName = MainTab.LISTINGS.name
                                                            },
                                                            modifier = Modifier.padding(bottom = innerPadding.calculateBottomPadding())
                                                        )
                                                    }

                                                    MainTab.PROFILE -> {
                                                        ProfileScreen(
                                                            user = loggedInUser,
                                                            myItemsCount = myItemIds.size,
                                                            pendingClaimsCount = pendingIncomingCount,
                                                            onOpenMyListings = {
                                                                myListingsInitialTab = 1
                                                                overlayType = OVERLAY_MY_LISTINGS
                                                            },
                                                            onOpenClaims = {
                                                                myListingsInitialTab = 0
                                                                overlayType = OVERLAY_MY_LISTINGS
                                                            },
                                                            onLogout = {
                                                                sessionRepository.logout()
                                                                currentUser = null
                                                                authRegisterMode = false
                                                                authIsForm = true
                                                            },
                                                            modifier = Modifier.padding(bottom = innerPadding.calculateBottomPadding())
                                                        )
                                                    }

                                                    MainTab.CREATE -> Unit
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // İnternet bağlantısı yoksa açılış sonrası ekranda "Tekrar Dene" bağlantılı uyarı penceresi göster
                    if (!showSplash && !connectivity.isOnline && !dismissedOfflineDialog) {
                        OfflineWarningDialog(
                            lastCheckedTime = connectivity.lastCheckedTime,
                            retryFeedback = offlineRetryFeedback,
                            onRetry = handleRetryConnection,
                            onContinueOffline = { dismissedOfflineDialog = true }
                        )
                    }
                }
            }
        }
    }
}
