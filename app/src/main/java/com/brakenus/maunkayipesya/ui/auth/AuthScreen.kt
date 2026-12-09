package com.brakenus.maunkayipesya.ui.auth

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.brakenus.maunkayipesya.R
import com.brakenus.maunkayipesya.ui.theme.LatoFontFamily
import com.brakenus.maunkayipesya.ui.theme.MaunBackground
import com.brakenus.maunkayipesya.ui.theme.MaunError
import com.brakenus.maunkayipesya.ui.theme.MaunErrorContainer
import com.brakenus.maunkayipesya.ui.theme.MaunKayipEsyaTheme
import com.brakenus.maunkayipesya.ui.theme.MaunOnErrorContainer
import com.brakenus.maunkayipesya.ui.theme.MaunOutlineVariant
import com.brakenus.maunkayipesya.ui.theme.MaunPrimary
import com.brakenus.maunkayipesya.ui.theme.MaunPrimaryContainer
import com.brakenus.maunkayipesya.ui.theme.MaunRoseSoft
import com.brakenus.maunkayipesya.ui.theme.MaunSecondary
import com.brakenus.maunkayipesya.ui.theme.MaunSurface
import com.brakenus.maunkayipesya.ui.theme.MaunSurfaceContainer
import com.brakenus.maunkayipesya.ui.theme.MaunTextDark
import com.brakenus.maunkayipesya.ui.theme.MaunTextMuted
import com.brakenus.maunkayipesya.ui.theme.SoraFontFamily
import kotlinx.coroutines.launch

private data class CampusRoleOption(
    val shortLabel: String,
    val fullRoleName: String,
    val icon: ImageVector
)

private val campusRoleOptions = listOf(
    CampusRoleOption("Öğrenci", "MAUN Öğrencisi", Icons.Rounded.School),
    CampusRoleOption("Personel", "Akademik / İdari", Icons.Rounded.Badge),
    CampusRoleOption("Danışma", "Danışma / Güvenlik", Icons.Rounded.Shield)
)

@Composable
fun AuthScreen(
    initialRegisterMode: Boolean,
    onBack: () -> Unit,
    onLoginSubmit: suspend (email: String, password: String) -> String?,
    onRegisterSubmit: suspend (fullName: String, email: String, password: String, role: String) -> String?
) {
    val scope = rememberCoroutineScope()
    var isRegisterMode by rememberSaveable(initialRegisterMode) { mutableStateOf(initialRegisterMode) }
    var fullName by rememberSaveable { mutableStateOf("") }
    var email by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var passwordVisible by rememberSaveable { mutableStateOf(false) }
    var selectedRoleIndex by rememberSaveable { mutableIntStateOf(0) }
    val selectedRole = campusRoleOptions.getOrElse(selectedRoleIndex) { campusRoleOptions.first() }
    var isSubmitting by rememberSaveable { mutableStateOf(false) }
    var errorMessage by rememberSaveable { mutableStateOf<String?>(null) }

    val inputTextStyle = TextStyle(
        fontFamily = LatoFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        color = MaunTextDark
    )

    val inputColors = OutlinedTextFieldDefaults.colors(
        focusedContainerColor = MaunSurface,
        unfocusedContainerColor = MaunSurface,
        disabledContainerColor = MaunSurface,
        focusedBorderColor = MaunPrimaryContainer,
        unfocusedBorderColor = MaunOutlineVariant,
        focusedTextColor = MaunTextDark,
        unfocusedTextColor = MaunTextDark,
        focusedLeadingIconColor = MaunPrimaryContainer,
        unfocusedLeadingIconColor = MaunTextMuted,
        focusedTrailingIconColor = MaunTextMuted,
        unfocusedTrailingIconColor = MaunTextMuted,
        cursorColor = MaunPrimaryContainer
    )

    val inputShape = RoundedCornerShape(12.dp)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaunBackground)
            .imePadding()
            .verticalScroll(rememberScrollState())
    ) {
        // MAUN Kırmızısı kompakt üst başlık (rounded-b-xl)
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(bottomStart = 22.dp, bottomEnd = 22.dp),
            color = MaunPrimaryContainer
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .clickable(role = Role.Button, onClick = onBack),
                        shape = CircleShape,
                        color = MaunPrimary
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = "Geri dön",
                                tint = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    Surface(
                        shape = CircleShape,
                        color = MaunPrimary
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.maun_app_logo),
                                contentDescription = null,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(20.dp)
                                    .clip(RoundedCornerShape(6.dp))
                            )
                            Text(
                                text = "MAUN Kayıp Eşya",
                                fontFamily = LatoFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp,
                                lineHeight = 14.sp,
                                letterSpacing = 0.2.sp,
                                color = Color.White
                            )
                        }
                    }
                }

                Column(
                    modifier = Modifier.padding(bottom = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = if (isRegisterMode) "Hemen Katıl" else "Tekrar Hoş Geldin",
                        fontFamily = SoraFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 24.sp,
                        lineHeight = 30.sp,
                        letterSpacing = (-0.3).sp,
                        color = Color.White
                    )
                    Text(
                        text = if (isRegisterMode) {
                            "Üniversite e-postanla saniyelerde kampüs hesabı oluştur."
                        } else {
                            "Kampüs hesabınla giriş yap, ilanları ve talepleri takip et."
                        },
                        fontFamily = LatoFontFamily,
                        fontWeight = FontWeight.Normal,
                        fontSize = 13.sp,
                        lineHeight = 18.sp,
                        color = Color.White.copy(alpha = 0.88f)
                    )
                }
            }
        }

        // Form Gövdesi
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 16.dp, vertical = 18.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Segmented Pill Switch (Giriş Yap / Hesap Oluştur)
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = CircleShape,
                color = MaunSurfaceContainer,
                border = BorderStroke(1.dp, MaunOutlineVariant)
            ) {
                Row(
                    modifier = Modifier.padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    AuthModePillTab(
                        label = "Giriş Yap",
                        selected = !isRegisterMode,
                        onClick = {
                            if (isRegisterMode) {
                                isRegisterMode = false
                                errorMessage = null
                            }
                        },
                        modifier = Modifier.weight(1f)
                    )
                    AuthModePillTab(
                        label = "Hesap Oluştur",
                        selected = isRegisterMode,
                        onClick = {
                            if (!isRegisterMode) {
                                isRegisterMode = true
                                errorMessage = null
                            }
                        },
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // Form Alanları
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (isRegisterMode) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        FieldCaption("Ad Soyad")
                        OutlinedTextField(
                            value = fullName,
                            onValueChange = {
                                fullName = it
                                errorMessage = null
                            },
                            textStyle = inputTextStyle,
                            placeholder = {
                                Text(
                                    text = "Örn: Ali Yılmaz",
                                    fontFamily = LatoFontFamily,
                                    fontSize = 14.sp,
                                    color = MaunTextMuted
                                )
                            },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Rounded.Person,
                                    contentDescription = null,
                                    modifier = Modifier.size(20.dp)
                                )
                            },
                            singleLine = true,
                            shape = inputShape,
                            colors = inputColors,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            FieldCaption("Kampüs Rolü")
                            Text(
                                text = selectedRole.fullRoleName,
                                fontFamily = LatoFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp,
                                lineHeight = 14.sp,
                                color = MaunPrimaryContainer
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            campusRoleOptions.forEachIndexed { index, option ->
                                val isSelected = index == selectedRoleIndex
                                Surface(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(CircleShape)
                                        .clickable(role = Role.RadioButton) {
                                            selectedRoleIndex = index
                                        },
                                    shape = CircleShape,
                                    color = if (isSelected) MaunRoseSoft else MaunSurface,
                                    border = BorderStroke(
                                        width = 1.dp,
                                        color = if (isSelected) MaunPrimaryContainer else MaunOutlineVariant
                                    )
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
                                        horizontalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterHorizontally),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = option.icon,
                                            contentDescription = null,
                                            tint = if (isSelected) MaunPrimary else MaunTextMuted,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Text(
                                            text = option.shortLabel,
                                            fontFamily = LatoFontFamily,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 11.sp,
                                            lineHeight = 14.sp,
                                            letterSpacing = 0.2.sp,
                                            color = if (isSelected) MaunPrimary else MaunTextDark,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    FieldCaption("Üniversite E-posta")
                    OutlinedTextField(
                        value = email,
                        onValueChange = {
                            email = it
                            errorMessage = null
                        },
                        textStyle = inputTextStyle,
                        placeholder = {
                            Text(
                                text = "ad.soyad@alparslan.edu.tr",
                                fontFamily = LatoFontFamily,
                                fontSize = 14.sp,
                                color = MaunTextMuted
                            )
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Rounded.Email,
                                contentDescription = null,
                                modifier = Modifier.size(20.dp)
                            )
                        },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                        singleLine = true,
                        shape = inputShape,
                        colors = inputColors,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    FieldCaption("Şifre")
                    OutlinedTextField(
                        value = password,
                        onValueChange = {
                            password = it
                            errorMessage = null
                        },
                        textStyle = inputTextStyle,
                        placeholder = {
                            Text(
                                text = "En az 6 karakter",
                                fontFamily = LatoFontFamily,
                                fontSize = 14.sp,
                                color = MaunTextMuted
                            )
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Rounded.Lock,
                                contentDescription = null,
                                modifier = Modifier.size(20.dp)
                            )
                        },
                        trailingIcon = {
                            IconButton(onClick = { passwordVisible = !passwordVisible }) {
                                Icon(
                                    imageVector = if (passwordVisible) {
                                        Icons.Rounded.VisibilityOff
                                    } else {
                                        Icons.Rounded.Visibility
                                    },
                                    contentDescription = if (passwordVisible) "Şifreyi gizle" else "Şifreyi göster",
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        },
                        visualTransformation = if (passwordVisible) {
                            VisualTransformation.None
                        } else {
                            PasswordVisualTransformation()
                        },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        singleLine = true,
                        shape = inputShape,
                        colors = inputColors,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                if (errorMessage != null) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaunErrorContainer,
                        border = BorderStroke(1.dp, MaunError.copy(alpha = 0.25f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.ErrorOutline,
                                contentDescription = null,
                                tint = MaunOnErrorContainer,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = errorMessage!!,
                                fontFamily = LatoFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                lineHeight = 16.sp,
                                color = MaunOnErrorContainer
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                Button(
                    enabled = !isSubmitting,
                    onClick = {
                        val cleanEmail = email.trim()
                        when {
                            isRegisterMode && fullName.trim().length < 3 ->
                                errorMessage = "Lütfen adınızı ve soyadınızı eksiksiz girin."
                            !cleanEmail.contains("@") || !cleanEmail.contains(".") ->
                                errorMessage = "Lütfen geçerli bir e-posta adresi girin."
                            password.length < 6 ->
                                errorMessage = "Şifre en az 6 karakter olmalıdır."
                            else -> {
                                isSubmitting = true
                                errorMessage = null
                                scope.launch {
                                    val resultErr = if (isRegisterMode) {
                                        onRegisterSubmit(
                                            fullName.trim(),
                                            cleanEmail,
                                            password,
                                            selectedRole.fullRoleName
                                        )
                                    } else {
                                        onLoginSubmit(cleanEmail, password)
                                    }
                                    isSubmitting = false
                                    if (resultErr != null) {
                                        errorMessage = resultErr
                                    }
                                }
                            }
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    shape = CircleShape,
                    contentPadding = PaddingValues(horizontal = 24.dp, vertical = 12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaunPrimaryContainer,
                        contentColor = Color.White,
                        disabledContainerColor = MaunPrimaryContainer.copy(alpha = 0.65f),
                        disabledContentColor = Color.White
                    ),
                    elevation = ButtonDefaults.buttonElevation(
                        defaultElevation = 0.dp,
                        pressedElevation = 0.dp
                    )
                ) {
                    if (isSubmitting) {
                        CircularProgressIndicator(
                            color = Color.White,
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = if (isRegisterMode) "Hesap Oluşturuluyor..." else "Giriş Yapılıyor...",
                            fontFamily = LatoFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            lineHeight = 18.sp,
                            letterSpacing = 0.1.sp
                        )
                    } else {
                        Text(
                            text = if (isRegisterMode) "Hesap Oluştur ve Giriş Yap" else "Giriş Yap",
                            fontFamily = LatoFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            lineHeight = 18.sp,
                            letterSpacing = 0.1.sp
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            // Alt Hızlı Mod Değiştirme Bağlantısı
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Text(
                    text = if (isRegisterMode) "Zaten hesabın var mı? " else "Hesabın yok mu? ",
                    fontFamily = LatoFontFamily,
                    fontWeight = FontWeight.Normal,
                    fontSize = 14.sp,
                    lineHeight = 20.sp,
                    color = MaunTextMuted
                )
                Text(
                    text = if (isRegisterMode) "Giriş Yap" else "Hesap Oluştur",
                    fontFamily = LatoFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    lineHeight = 20.sp,
                    color = MaunPrimaryContainer,
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .clickable(role = Role.Button) {
                            isRegisterMode = !isRegisterMode
                            errorMessage = null
                        }
                        .padding(horizontal = 4.dp, vertical = 4.dp)
                )
            }

            // Minimal Gizlilik Bilgi Satırı
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp, bottom = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally)
            ) {
                Icon(
                    imageVector = Icons.Rounded.VerifiedUser,
                    contentDescription = null,
                    tint = MaunSecondary,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = "Telefon numaran ilanlarda gizli tutulur.",
                    fontFamily = LatoFontFamily,
                    fontWeight = FontWeight.Normal,
                    fontSize = 12.sp,
                    lineHeight = 16.sp,
                    color = MaunTextMuted
                )
            }
        }
    }
}

@Composable
private fun FieldCaption(text: String) {
    Text(
        text = text,
        fontFamily = LatoFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.1.sp,
        color = MaunTextDark
    )
}

@Composable
private fun AuthModePillTab(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .clip(CircleShape)
            .clickable(role = Role.Tab, onClick = onClick),
        shape = CircleShape,
        color = if (selected) MaunPrimaryContainer else Color.Transparent
    ) {
        Box(
            modifier = Modifier.padding(vertical = 10.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = label,
                fontFamily = LatoFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                lineHeight = 18.sp,
                letterSpacing = 0.1.sp,
                color = if (selected) Color.White else MaunTextMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun AuthScreenLoginPreview() {
    MaunKayipEsyaTheme {
        AuthScreen(
            initialRegisterMode = false,
            onBack = {},
            onLoginSubmit = { _, _ -> null },
            onRegisterSubmit = { _, _, _, _ -> null }
        )
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun AuthScreenRegisterPreview() {
    MaunKayipEsyaTheme {
        AuthScreen(
            initialRegisterMode = true,
            onBack = {},
            onLoginSubmit = { _, _ -> null },
            onRegisterSubmit = { _, _, _, _ -> null }
        )
    }
}
