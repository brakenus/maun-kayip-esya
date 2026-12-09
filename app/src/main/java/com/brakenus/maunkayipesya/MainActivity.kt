package com.brakenus.maunkayipesya

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import kotlinx.coroutines.launch
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.brakenus.maunkayipesya.data.ItemRepository
import com.brakenus.maunkayipesya.data.LocalJsonItemRepository
import com.brakenus.maunkayipesya.data.UserSessionRepository
import com.brakenus.maunkayipesya.model.ItemStatus
import com.brakenus.maunkayipesya.ui.auth.AuthScreen
import com.brakenus.maunkayipesya.ui.auth.WelcomeScreen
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

private enum class MainTab(val label: String, val icon: ImageVector) {
    HOME("Ana Sayfa", Icons.Rounded.Home),
    LISTINGS("İlanlar", Icons.AutoMirrored.Rounded.ReceiptLong),
    CREATE("Yeni İlan", Icons.Rounded.Add),
    MAP("Harita", Icons.Rounded.LocationOn),
    PROFILE("Profil", Icons.Rounded.Person)
}

private sealed interface AuthStep {
    data object Welcome : AuthStep
    data class Form(val registerMode: Boolean) : AuthStep
}

private sealed interface OverlayScreen {
    data object None : OverlayScreen
    data object CreateItem : OverlayScreen
    data class ItemDetail(val itemId: String) : OverlayScreen
}

/**
 * Uygulamanın tek Activity giriş noktası.
 * Splash → Karşılama / Giriş-Kayıt → 5 Sekmeli Ana Uygulama akışını yönetir.
 */
class MainActivity : ComponentActivity() {
    private lateinit var repository: ItemRepository
    private lateinit var sessionRepository: UserSessionRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        repository = LocalJsonItemRepository(applicationContext)
        sessionRepository = UserSessionRepository(applicationContext)

        enableEdgeToEdge()
        setContent {
            MaunKayipEsyaTheme {
                var showSplash by remember { mutableStateOf(true) }
                var currentUser by remember { mutableStateOf(sessionRepository.getCurrentUser()) }
                var authStep by remember { mutableStateOf<AuthStep>(AuthStep.Welcome) }

                var selectedTab by remember { mutableStateOf(MainTab.HOME) }
                var overlay by remember { mutableStateOf<OverlayScreen>(OverlayScreen.None) }
                var listingsLocationFilter by remember { mutableStateOf("") }
                var items by remember { mutableStateOf(repository.getAllItems()) }
                val snackbarHostState = remember { SnackbarHostState() }
                val scope = rememberCoroutineScope()

                LaunchedEffect(Unit) {
                    repository.consumeLastError()?.let { msg ->
                        snackbarHostState.showSnackbar(msg)
                    }
                }

                BackHandler(
                    enabled = !showSplash && (
                        (currentUser == null && authStep is AuthStep.Form) ||
                            (currentUser != null && (overlay !is OverlayScreen.None || selectedTab != MainTab.HOME))
                        )
                ) {
                    if (currentUser == null) {
                        authStep = AuthStep.Welcome
                    } else if (overlay !is OverlayScreen.None) {
                        overlay = OverlayScreen.None
                    } else if (selectedTab != MainTab.HOME) {
                        selectedTab = MainTab.HOME
                    }
                }

                when {
                    showSplash -> {
                        SplashScreen(onFinished = { showSplash = false })
                    }

                    currentUser == null -> {
                        when (val step = authStep) {
                            AuthStep.Welcome -> {
                                WelcomeScreen(
                                    onStartRegister = { authStep = AuthStep.Form(registerMode = true) },
                                    onGoToLogin = { authStep = AuthStep.Form(registerMode = false) }
                                )
                            }

                            is AuthStep.Form -> {
                                AuthScreen(
                                    initialRegisterMode = step.registerMode,
                                    onBack = { authStep = AuthStep.Welcome },
                                    onLoginSubmit = { email, password ->
                                        val result = sessionRepository.login(email, password)
                                        result.fold(
                                            onSuccess = { profile ->
                                                currentUser = profile
                                                selectedTab = MainTab.HOME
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
                                                selectedTab = MainTab.HOME
                                                null
                                            },
                                            onFailure = { error -> error.message ?: "Kayıt başarısız." }
                                        )
                                    }
                                )
                            }
                        }
                    }

                    else -> {
                        val loggedInUser = currentUser!!
                        when (val activeOverlay = overlay) {
                            OverlayScreen.CreateItem -> {
                                CreateItemScreen(
                                    onBack = { overlay = OverlayScreen.None },
                                    onSave = { newItem ->
                                        val ownedItem = newItem.copy(
                                            ownerEmail = loggedInUser.email,
                                            ownerName = loggedInUser.fullName
                                        )
                                        repository.addItem(ownedItem).fold(
                                            onSuccess = { updatedList ->
                                                items = updatedList
                                                overlay = OverlayScreen.None
                                                selectedTab = MainTab.HOME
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

                            is OverlayScreen.ItemDetail -> {
                                val selectedItem = items.firstOrNull { it.id == activeOverlay.itemId }
                                if (selectedItem == null) {
                                    overlay = OverlayScreen.None
                                } else {
                                    val isOwner = selectedItem.ownerEmail.equals(
                                        loggedInUser.email,
                                        ignoreCase = true
                                    )
                                    ItemDetailScreen(
                                        item = selectedItem,
                                        canManageItem = isOwner,
                                        onBack = { overlay = OverlayScreen.None },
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
                                                    overlay = OverlayScreen.None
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

                            OverlayScreen.None -> {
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
                                                            overlay = OverlayScreen.CreateItem
                                                        } else {
                                                            if (tab != MainTab.LISTINGS) {
                                                                listingsLocationFilter = ""
                                                            }
                                                            selectedTab = tab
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
                                                onAddClick = { overlay = OverlayScreen.CreateItem },
                                                onItemClick = { item ->
                                                    overlay = OverlayScreen.ItemDetail(item.id)
                                                },
                                                onSeeAllClick = {
                                                    listingsLocationFilter = ""
                                                    selectedTab = MainTab.LISTINGS
                                                },
                                                modifier = Modifier.padding(bottom = innerPadding.calculateBottomPadding())
                                            )
                                        }

                                        MainTab.LISTINGS -> {
                                            ListingsScreen(
                                                items = items,
                                                initialLocationFilter = listingsLocationFilter,
                                                onItemClick = { item ->
                                                    overlay = OverlayScreen.ItemDetail(item.id)
                                                },
                                                modifier = Modifier.padding(bottom = innerPadding.calculateBottomPadding())
                                            )
                                        }

                                        MainTab.MAP -> {
                                            CampusMapScreen(
                                                items = items,
                                                onLocationFilterClick = { keyword ->
                                                    listingsLocationFilter = keyword
                                                    selectedTab = MainTab.LISTINGS
                                                },
                                                modifier = Modifier.padding(bottom = innerPadding.calculateBottomPadding())
                                            )
                                        }

                                        MainTab.PROFILE -> {
                                            ProfileScreen(
                                                user = loggedInUser,
                                                totalItemsCount = items.size,
                                                onOpenMyListings = {
                                                    listingsLocationFilter = ""
                                                    selectedTab = MainTab.LISTINGS
                                                },
                                                onLogout = {
                                                    sessionRepository.logout()
                                                    currentUser = null
                                                    authStep = AuthStep.Form(registerMode = false)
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
    }
}
