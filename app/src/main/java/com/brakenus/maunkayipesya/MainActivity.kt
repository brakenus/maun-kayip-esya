package com.brakenus.maunkayipesya

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.core.content.ContextCompat
import com.brakenus.maunkayipesya.data.CloudSyncClaimRepository
import com.brakenus.maunkayipesya.data.CloudSyncItemRepository
import com.brakenus.maunkayipesya.data.UserSessionRepository
import com.brakenus.maunkayipesya.model.ClaimStatus
import com.brakenus.maunkayipesya.model.ItemClaim
import com.brakenus.maunkayipesya.model.ItemStatus
import com.brakenus.maunkayipesya.push.NotificationHelper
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
 * Supabase (Auth, PostgreSQL, Storage), Offline-First senkronizasyon kuyruğu,
 * ekran döndürme durum koruması ve Firebase FCM bildirim yönlendirmesini yönetir.
 */
class MainActivity : ComponentActivity() {
    private lateinit var sessionRepository: UserSessionRepository
    private lateinit var itemRepository: CloudSyncItemRepository
    private lateinit var claimRepository: CloudSyncClaimRepository

    private var pendingDeepLinkTarget by mutableStateOf<Pair<String, String>?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        sessionRepository = UserSessionRepository(applicationContext)
        itemRepository = CloudSyncItemRepository(applicationContext, sessionRepository)
        claimRepository = CloudSyncClaimRepository(applicationContext, sessionRepository)
        NotificationHelper.ensureChannel(applicationContext)
        extractNotificationDeepLink(intent)

        enableEdgeToEdge()
        setContent {
            MaunKayipEsyaTheme {
                // Ekran döndürmede (configuration change) korunacak tüm navigasyon durumları
                var showSplash by rememberSaveable { mutableStateOf(true) }
                var authIsForm by rememberSaveable { mutableStateOf(false) }
                var authRegisterMode by rememberSaveable { mutableStateOf(false) }
                var selectedTabName by rememberSaveable { mutableStateOf(MainTab.HOME.name) }
                var overlayType by rememberSaveable { mutableStateOf(OVERLAY_NONE) }
                var overlayItemId by rememberSaveable { mutableStateOf("") }
                var myListingsInitialTab by rememberSaveable { mutableIntStateOf(0) }
                var listingsLocationFilter by rememberSaveable { mutableStateOf("") }
                var listingsStatusFilterName by rememberSaveable { mutableStateOf("") }
                var createInitialStatusName by rememberSaveable { mutableStateOf(ItemStatus.LOST.name) }

                var currentUser by remember { mutableStateOf(sessionRepository.getCurrentUser()) }
                var items by remember { mutableStateOf(itemRepository.getCachedItems()) }
                var claims by remember { mutableStateOf(claimRepository.getCachedClaims()) }
                var isSyncing by remember { mutableStateOf(false) }
                var isSavingItem by remember { mutableStateOf(false) }
                var askedNotificationPermission by rememberSaveable { mutableStateOf(false) }

                val snackbarHostState = remember { SnackbarHostState() }
                val scope = rememberCoroutineScope()
                val trLocale = remember { Locale.forLanguageTag("tr-TR") }

                val connectivity = rememberConnectivityState()
                var dismissedOfflineDialog by rememberSaveable { mutableStateOf(false) }
                var offlineRetryFeedback by rememberSaveable { mutableStateOf<String?>(null) }

                val notificationPermissionLauncher = rememberLauncherForActivityResult(
                    contract = ActivityResultContracts.RequestPermission()
                ) { _ ->
                    // İzin reddedilse bile uygulama çökmeden çalışmaya devam eder
                    NotificationHelper.syncFcmTokenWithSupabase(applicationContext, sessionRepository)
                }

                val triggerCloudSync: (Boolean) -> Unit = { showUserFeedback ->
                    if (currentUser != null && connectivity.isOnline && !isSyncing) {
                        isSyncing = true
                        scope.launch {
                            val itemSync = itemRepository.syncPendingAndRefresh()
                            items = itemSync.items
                            claimRepository.refreshClaims().onSuccess { updatedClaims ->
                                claims = updatedClaims
                            }
                            isSyncing = false

                            when {
                                itemSync.syncedPendingCount > 0 -> {
                                    snackbarHostState.showSnackbar(
                                        "${itemSync.syncedPendingCount} çevrimdışı ilan fotoğrafıyla birlikte buluta aktarıldı."
                                    )
                                }
                                showUserFeedback && itemSync.errorMessage != null -> {
                                    snackbarHostState.showSnackbar(itemSync.errorMessage)
                                }
                                showUserFeedback -> {
                                    snackbarHostState.showSnackbar("İlanlar ve talepler güncellendi.")
                                }
                            }
                        }
                    }
                }

                // Oturum açıldığında veya internet geri geldiğinde otomatik senkronizasyon + FCM token kaydı
                LaunchedEffect(currentUser?.uid, connectivity.isOnline) {
                    val user = currentUser
                    if (connectivity.isOnline) {
                        dismissedOfflineDialog = false
                        offlineRetryFeedback = null
                    }
                    if (user != null) {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !askedNotificationPermission) {
                            askedNotificationPermission = true
                            val hasPerm = ContextCompat.checkSelfPermission(
                                applicationContext,
                                Manifest.permission.POST_NOTIFICATIONS
                            ) == PackageManager.PERMISSION_GRANTED
                            if (!hasPerm) {
                                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                            } else {
                                NotificationHelper.syncFcmTokenWithSupabase(applicationContext, sessionRepository)
                            }
                        } else {
                            NotificationHelper.syncFcmTokenWithSupabase(applicationContext, sessionRepository)
                        }

                        if (connectivity.isOnline) {
                            triggerCloudSync(false)
                        }
                    }
                }

                // Bildirime tıklanarak gelen derin bağlantı yönlendirmesi
                LaunchedEffect(pendingDeepLinkTarget, currentUser?.uid, showSplash) {
                    val link = pendingDeepLinkTarget
                    if (link != null && currentUser != null && !showSplash) {
                        val (targetType, targetItemId) = link
                        when (targetType) {
                            NotificationHelper.TARGET_CLAIMS -> {
                                myListingsInitialTab = 0
                                overlayType = OVERLAY_MY_LISTINGS
                            }
                            NotificationHelper.TARGET_ITEM -> {
                                if (targetItemId.isNotBlank()) {
                                    overlayItemId = targetItemId
                                    overlayType = OVERLAY_DETAIL
                                }
                            }
                        }
                        pendingDeepLinkTarget = null
                        if (connectivity.isOnline) {
                            triggerCloudSync(false)
                        }
                    }
                }

                LaunchedEffect(Unit) {
                    itemRepository.consumeLastError()?.let { msg ->
                        snackbarHostState.showSnackbar(msg)
                    }
                }

                val selectedTab = MainTab.entries.firstOrNull { it.name == selectedTabName } ?: MainTab.HOME

                val handleRetryConnection: () -> Unit = {
                    val onlineNow = connectivity.recheck()
                    if (onlineNow) {
                        dismissedOfflineDialog = false
                        offlineRetryFeedback = null
                        triggerCloudSync(true)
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
                                        if (!connectivity.recheck()) {
                                            "Giriş yapabilmek için internet bağlantısı gereklidir."
                                        } else {
                                            sessionRepository.login(email, password).fold(
                                                onSuccess = { profile ->
                                                    currentUser = profile
                                                    selectedTabName = MainTab.HOME.name
                                                    null
                                                },
                                                onFailure = { error -> error.message ?: "Giriş başarısız." }
                                            )
                                        }
                                    },
                                    onRegisterSubmit = { fullName, email, password, role ->
                                        if (!connectivity.recheck()) {
                                            "Hesap oluşturabilmek için internet bağlantısı gereklidir."
                                        } else {
                                            sessionRepository.registerAndLogin(
                                                fullName = fullName,
                                                email = email,
                                                password = password,
                                                role = role
                                            ).fold(
                                                onSuccess = { profile ->
                                                    currentUser = profile
                                                    selectedTabName = MainTab.HOME.name
                                                    null
                                                },
                                                onFailure = { error -> error.message ?: "Kayıt başarısız." }
                                            )
                                        }
                                    }
                                )
                            }
                        }

                        else -> {
                            val loggedInUser = currentUser!!
                            val myItemIds = remember(items, loggedInUser.uid, loggedInUser.email) {
                                items
                                    .filter {
                                        (it.ownerId.isNotBlank() && it.ownerId == loggedInUser.uid) ||
                                            it.ownerEmail.equals(loggedInUser.email, ignoreCase = true)
                                    }
                                    .map { it.id }
                                    .toSet()
                            }
                            val pendingIncomingCount = remember(claims, myItemIds, loggedInUser.uid) {
                                claims.count {
                                    (it.itemId in myItemIds || it.itemOwnerId == loggedInUser.uid) &&
                                        it.status == ClaimStatus.PENDING
                                }
                            }
                            val pendingSyncCount = remember(items) { items.count { it.pendingSync } }

                            val approveClaimAction: (ItemClaim) -> Unit = { claim ->
                                if (!connectivity.recheck()) {
                                    dismissedOfflineDialog = false
                                    scope.launch {
                                        snackbarHostState.showSnackbar("Talebi onaylamak için internet bağlantısı gerekir.")
                                    }
                                } else {
                                    scope.launch {
                                        claimRepository.updateClaimStatus(claim, ClaimStatus.APPROVED).fold(
                                            onSuccess = { updatedClaims ->
                                                claims = updatedClaims
                                                itemRepository.updateStatus(claim.itemId, ItemStatus.DELIVERED).fold(
                                                    onSuccess = { updatedItems ->
                                                        items = updatedItems
                                                        snackbarHostState.showSnackbar(
                                                            "Talep onaylandı, ilan 'Teslim Edildi' oldu ve talep sahibine bildirim gönderildi."
                                                        )
                                                    },
                                                    onFailure = { err ->
                                                        snackbarHostState.showSnackbar(
                                                            err.message ?: "İlan durumu güncellenemedi."
                                                        )
                                                    }
                                                )
                                            },
                                            onFailure = { err ->
                                                snackbarHostState.showSnackbar(
                                                    err.message ?: "Talep onaylanamadı."
                                                )
                                            }
                                        )
                                    }
                                }
                            }

                            val rejectClaimAction: (ItemClaim) -> Unit = { claim ->
                                if (!connectivity.recheck()) {
                                    dismissedOfflineDialog = false
                                    scope.launch {
                                        snackbarHostState.showSnackbar("Talebi güncellemek için internet bağlantısı gerekir.")
                                    }
                                } else {
                                    scope.launch {
                                        claimRepository.updateClaimStatus(claim, ClaimStatus.REJECTED).fold(
                                            onSuccess = { updatedClaims ->
                                                claims = updatedClaims
                                                snackbarHostState.showSnackbar("Sahiplik talebi reddedildi.")
                                            },
                                            onFailure = { err ->
                                                snackbarHostState.showSnackbar(
                                                    err.message ?: "Talep güncellenemedi."
                                                )
                                            }
                                        )
                                    }
                                }
                            }

                            Column(modifier = Modifier.fillMaxSize()) {
                                if (!connectivity.isOnline && dismissedOfflineDialog) {
                                    OfflineStatusBanner(onRetryClick = handleRetryConnection)
                                }

                                Box(modifier = Modifier.weight(1f)) {
                                    when (overlayType) {
                                        OVERLAY_CREATE -> {
                                            val initialStatus = ItemStatus.entries
                                                .firstOrNull { it.name == createInitialStatusName }
                                                ?: ItemStatus.LOST
                                            CreateItemScreen(
                                                initialStatus = initialStatus,
                                                isSaving = isSavingItem,
                                                onBack = {
                                                    if (!isSavingItem) overlayType = OVERLAY_NONE
                                                },
                                                onSave = { newItem ->
                                                    if (isSavingItem) return@CreateItemScreen
                                                    isSavingItem = true
                                                    val ownedItem = newItem.copy(
                                                        ownerId = loggedInUser.uid,
                                                        ownerEmail = loggedInUser.email,
                                                        ownerName = loggedInUser.fullName
                                                    )
                                                    scope.launch {
                                                        val onlineNow = connectivity.recheck()
                                                        itemRepository.addItem(ownedItem, onlineNow).fold(
                                                            onSuccess = { outcome ->
                                                                items = outcome.items
                                                                isSavingItem = false
                                                                overlayType = OVERLAY_NONE
                                                                selectedTabName = MainTab.HOME.name
                                                                snackbarHostState.showSnackbar(outcome.message)
                                                            },
                                                            onFailure = { err ->
                                                                isSavingItem = false
                                                                snackbarHostState.showSnackbar(
                                                                    err.message ?: "İlan kaydedilemedi."
                                                                )
                                                            }
                                                        )
                                                    }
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
                                                onCreateItemClick = {
                                                    createInitialStatusName = ItemStatus.LOST.name
                                                    overlayType = OVERLAY_CREATE
                                                },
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
                                                    onAttachPhoto = { localPhotoPath ->
                                                        if (!connectivity.recheck()) {
                                                            dismissedOfflineDialog = false
                                                            "Fotoğraf yüklemek için internet bağlantısı gereklidir."
                                                        } else {
                                                            itemRepository.updateItemPhoto(
                                                                itemId = selectedItem.id,
                                                                localPhotoPath = localPhotoPath
                                                            ).fold(
                                                                onSuccess = { updatedItems ->
                                                                    items = updatedItems
                                                                    scope.launch {
                                                                        snackbarHostState.showSnackbar(
                                                                            "İlan fotoğrafı bulut depolamaya yüklendi."
                                                                        )
                                                                    }
                                                                    null
                                                                },
                                                                onFailure = { err ->
                                                                    err.message ?: "Fotoğraf buluta yüklenemedi."
                                                                }
                                                            )
                                                        }
                                                    },
                                                    onSubmitClaim = { answer, note ->
                                                        if (!connectivity.recheck()) {
                                                            dismissedOfflineDialog = false
                                                            "Sahiplik talebi göndermek için internet bağlantısı gereklidir."
                                                        } else {
                                                            val formatter = SimpleDateFormat("dd.MM.yyyy, HH:mm", trLocale)
                                                            val newClaim = ItemClaim(
                                                                id = UUID.randomUUID().toString(),
                                                                itemId = selectedItem.id,
                                                                itemTitle = selectedItem.title,
                                                                itemOwnerId = selectedItem.ownerId,
                                                                claimantId = loggedInUser.uid,
                                                                claimantEmail = loggedInUser.email,
                                                                claimantName = loggedInUser.fullName,
                                                                claimantRole = loggedInUser.role,
                                                                answerText = answer.trim(),
                                                                contactNote = note.trim(),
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
                                                        }
                                                    },
                                                    onApproveClaim = approveClaimAction,
                                                    onRejectClaim = rejectClaimAction,
                                                    onMarkDelivered = { id ->
                                                        scope.launch {
                                                            itemRepository.updateStatus(id, ItemStatus.DELIVERED).fold(
                                                                onSuccess = { updated -> items = updated },
                                                                onFailure = { err ->
                                                                    snackbarHostState.showSnackbar(
                                                                        err.message ?: "Durum güncellenemedi."
                                                                    )
                                                                }
                                                            )
                                                        }
                                                    },
                                                    onDelete = { id ->
                                                        scope.launch {
                                                            itemRepository.deleteItem(
                                                                itemId = id,
                                                                requesterUid = loggedInUser.uid,
                                                                requesterEmail = loggedInUser.email
                                                            ).fold(
                                                                onSuccess = { updated ->
                                                                    items = updated
                                                                    claims = claimRepository.removeLocalClaimsForItem(id)
                                                                    overlayType = OVERLAY_NONE
                                                                    overlayItemId = ""
                                                                },
                                                                onFailure = { err ->
                                                                    snackbarHostState.showSnackbar(
                                                                        err.message ?: "İlan silinemedi."
                                                                    )
                                                                }
                                                            )
                                                        }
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
                                                                        createInitialStatusName = ItemStatus.LOST.name
                                                                        overlayType = OVERLAY_CREATE
                                                                    } else {
                                                                        if (tab != MainTab.LISTINGS) {
                                                                            listingsLocationFilter = ""
                                                                            listingsStatusFilterName = ""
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
                                                            currentUser = loggedInUser,
                                                            items = items,
                                                            pendingClaimsCount = pendingIncomingCount,
                                                            pendingSyncCount = pendingSyncCount,
                                                            isSyncing = isSyncing,
                                                            onQuickCreateClick = { status ->
                                                                createInitialStatusName = status.name
                                                                overlayType = OVERLAY_CREATE
                                                            },
                                                            onItemClick = { item ->
                                                                overlayItemId = item.id
                                                                overlayType = OVERLAY_DETAIL
                                                            },
                                                            onExploreCatalogClick = {
                                                                listingsLocationFilter = ""
                                                                listingsStatusFilterName = ""
                                                                selectedTabName = MainTab.LISTINGS.name
                                                            },
                                                            onOpenStatusInCatalog = { status ->
                                                                listingsLocationFilter = ""
                                                                listingsStatusFilterName = status.name
                                                                selectedTabName = MainTab.LISTINGS.name
                                                            },
                                                            onOpenBuildingInCatalog = { building ->
                                                                listingsLocationFilter = building
                                                                listingsStatusFilterName = ""
                                                                selectedTabName = MainTab.LISTINGS.name
                                                            },
                                                            onOpenClaims = {
                                                                myListingsInitialTab = 0
                                                                overlayType = OVERLAY_MY_LISTINGS
                                                            },
                                                            onRefreshClick = {
                                                                if (connectivity.recheck()) {
                                                                    triggerCloudSync(true)
                                                                } else {
                                                                    dismissedOfflineDialog = false
                                                                    offlineRetryFeedback = "Son kontrol (${connectivity.lastCheckedTime}): İnternet bağlantısı yok."
                                                                }
                                                            },
                                                            modifier = Modifier.padding(bottom = innerPadding.calculateBottomPadding())
                                                        )
                                                    }

                                                    MainTab.LISTINGS -> {
                                                        ListingsScreen(
                                                            items = items,
                                                            currentUserUid = loggedInUser.uid,
                                                            currentUserEmail = loggedInUser.email,
                                                            initialLocationFilter = listingsLocationFilter,
                                                            initialStatusFilterName = listingsStatusFilterName,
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
                                                                listingsStatusFilterName = ""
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
                                                            onToggleNotifications = { enabled ->
                                                                scope.launch {
                                                                    sessionRepository.updateNotificationsEnabled(enabled).onSuccess {
                                                                        currentUser = it
                                                                    }
                                                                }
                                                            },
                                                            onLogout = {
                                                                scope.launch {
                                                                    sessionRepository.logout()
                                                                    currentUser = null
                                                                    authRegisterMode = false
                                                                    authIsForm = true
                                                                }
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

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        extractNotificationDeepLink(intent)
    }

    private fun extractNotificationDeepLink(intent: Intent?) {
        if (intent == null) return
        val targetType = intent.getStringExtra(NotificationHelper.EXTRA_TARGET_TYPE)
            ?: intent.getStringExtra("target_type")
            ?: return
        val itemId = intent.getStringExtra(NotificationHelper.EXTRA_ITEM_ID)
            ?: intent.getStringExtra("item_id")
            ?: ""
        pendingDeepLinkTarget = targetType to itemId
    }
}
