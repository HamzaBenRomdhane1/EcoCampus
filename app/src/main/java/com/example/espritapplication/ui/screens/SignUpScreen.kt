package com.example.espritapplication.ui.screens

import android.util.Patterns
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.espritapplication.ui.components.EcoCampusHeaderLogoCard
import com.example.espritapplication.ui.theme.*

@Composable
fun SignUpScreen(
    onNavigateToLogin: () -> Unit,
    onSignUpSubmit: (
        nom: String,
        prenom: String,
        phone: String,
        email: String,
        username: String,
        password: String,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) -> Unit
) {
    var nom by remember { mutableStateOf("") }
    var prenom by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }

    var isPasswordVisible by remember { mutableStateOf(false) }
    var isConfirmPasswordVisible by remember { mutableStateOf(false) }
    var isLoading by remember { mutableStateOf(false) }
    var generalError by remember { mutableStateOf("") }
    var successMessage by remember { mutableStateOf("") }

    // Touched state to trigger field error messages
    var isSubmittedAttempt by remember { mutableStateOf(false) }

    // Field-level error evaluations
    val nomError = when {
        nom.isBlank() -> "Le nom est obligatoire."
        !nom.matches(Regex("^[a-zA-ZÀ-ÿ\\s\\-]+$")) -> "Le nom ne doit contenir que des lettres."
        else -> null
    }

    val prenomError = when {
        prenom.isBlank() -> "Le prénom est obligatoire."
        !prenom.matches(Regex("^[a-zA-ZÀ-ÿ\\s\\-]+$")) -> "Le prénom ne doit contenir que des lettres."
        else -> null
    }

    val phoneError = when {
        phone.isBlank() -> "Le numéro de téléphone est obligatoire."
        !phone.matches(Regex("^[0-9+\\s\\-]{8,}$")) -> "Numéro de téléphone invalide (8 chiffres minimum)."
        else -> null
    }

    val emailError = when {
        email.isBlank() -> "L'adresse e-mail est obligatoire."
        !Patterns.EMAIL_ADDRESS.matcher(email).matches() -> "Format d'adresse e-mail invalide."
        else -> null
    }

    val usernameError = when {
        username.isBlank() -> "L'identifiant est obligatoire."
        username.length < 3 -> "L'identifiant doit contenir au moins 3 caractères."
        username.contains(" ") -> "L'identifiant ne doit pas contenir d'espaces."
        else -> null
    }

    val passwordError = when {
        password.isBlank() -> "Le mot de passe est obligatoire."
        password.length < 4 -> "Le mot de passe doit contenir au moins 4 caractères."
        else -> null
    }

    val confirmPasswordError = when {
        confirmPassword.isBlank() -> "La confirmation du mot de passe est obligatoire."
        confirmPassword != password -> "La confirmation ne correspond pas au mot de passe."
        else -> null
    }

    val isFormValid = nomError == null && prenomError == null && phoneError == null &&
            emailError == null && usernameError == null && passwordError == null && confirmPasswordError == null

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundLight)
            .padding(horizontal = 24.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.Start
    ) {
        Spacer(modifier = Modifier.height(24.dp))

        // Header Logo Card
        EcoCampusHeaderLogoCard()

        Spacer(modifier = Modifier.height(28.dp))

        // Subtitle tag
        Text(
            text = "INSCRIPTION",
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = GreenPrimary,
            letterSpacing = 1.sp
        )

        Spacer(modifier = Modifier.height(4.dp))

        // Title
        Text(
            text = "Créer un compte",
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            color = TextPrimary
        )

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = "Rejoignez la communauté EcoCampus et suivez votre impact.",
            fontSize = 14.sp,
            color = TextSecondary
        )

        Spacer(modifier = Modifier.height(20.dp))

        if (generalError.isNotEmpty()) {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFFFEE2E2)),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth().padding(bottom = 14.dp)
            ) {
                Text(
                    text = generalError,
                    color = RedBadgeText,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(12.dp)
                )
            }
        }

        if (successMessage.isNotEmpty()) {
            Card(
                colors = CardDefaults.cardColors(containerColor = GreenLightBg),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth().padding(bottom = 14.dp)
            ) {
                Text(
                    text = successMessage,
                    color = GreenPrimary,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(12.dp)
                )
            }
        }

        // 1. Nom
        FormInputField(
            label = "Nom",
            value = nom,
            onValueChange = { nom = it; generalError = "" },
            error = if (isSubmittedAttempt) nomError else null
        )

        // 2. Prénom
        FormInputField(
            label = "Prénom",
            value = prenom,
            onValueChange = { prenom = it; generalError = "" },
            error = if (isSubmittedAttempt) prenomError else null
        )

        // 3. Téléphone
        FormInputField(
            label = "Numéro de téléphone",
            value = phone,
            onValueChange = { phone = it; generalError = "" },
            keyboardType = KeyboardType.Phone,
            error = if (isSubmittedAttempt) phoneError else null
        )

        // 4. E-mail
        FormInputField(
            label = "Adresse e-mail",
            value = email,
            onValueChange = { email = it; generalError = "" },
            keyboardType = KeyboardType.Email,
            error = if (isSubmittedAttempt) emailError else null
        )

        // 5. Identifiant
        FormInputField(
            label = "Identifiant (nom d'utilisateur)",
            value = username,
            onValueChange = { username = it; generalError = "" },
            error = if (isSubmittedAttempt) usernameError else null
        )

        // 6. Mot de passe
        FormInputField(
            label = "Mot de passe",
            value = password,
            onValueChange = { password = it; generalError = "" },
            isPassword = true,
            isPasswordVisible = isPasswordVisible,
            onTogglePasswordVisibility = { isPasswordVisible = !isPasswordVisible },
            error = if (isSubmittedAttempt) passwordError else null
        )

        // 7. Confirmer le mot de passe
        FormInputField(
            label = "Confirmer le mot de passe",
            value = confirmPassword,
            onValueChange = { confirmPassword = it; generalError = "" },
            isPassword = true,
            isPasswordVisible = isConfirmPasswordVisible,
            onTogglePasswordVisibility = { isConfirmPasswordVisible = !isConfirmPasswordVisible },
            error = if (isSubmittedAttempt) confirmPasswordError else null
        )

        Spacer(modifier = Modifier.height(20.dp))

        // Submit Button: Créer mon compte (Always enabled unless loading)
        Button(
            onClick = {
                isSubmittedAttempt = true
                if (isFormValid) {
                    isLoading = true
                    generalError = ""
                    onSignUpSubmit(
                        nom, prenom, phone, email, username, password,
                        {
                            isLoading = false
                            successMessage = "Compte créé avec succès ! Redirection en cours..."
                        },
                        { err ->
                            isLoading = false
                            generalError = err
                        }
                    )
                } else {
                    generalError = "Veuillez remplir correctement tous les champs ci-dessus."
                }
            },
            enabled = !isLoading,
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = GreenPrimary
            )
        ) {
            if (isLoading) {
                CircularProgressIndicator(
                    color = Color.White,
                    modifier = Modifier.size(24.dp),
                    strokeWidth = 2.5.dp
                )
            } else {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = "Créer mon compte",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Bottom link to login
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Vous avez déjà un compte ? ",
                fontSize = 13.sp,
                color = TextSecondary
            )
            Text(
                text = "Se connecter",
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = GreenPrimary,
                modifier = Modifier.clickable { onNavigateToLogin() }
            )
        }

        Spacer(modifier = Modifier.height(28.dp))

        // Footer logo text
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.Eco,
                contentDescription = null,
                tint = GreenPrimary,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = "Plateforme officielle EcoCampus - Esprit",
                fontSize = 11.sp,
                color = TextMuted,
                fontWeight = FontWeight.Medium
            )
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
private fun FormInputField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    keyboardType: KeyboardType = KeyboardType.Text,
    isPassword: Boolean = false,
    isPasswordVisible: Boolean = false,
    onTogglePasswordVisibility: (() -> Unit)? = null,
    error: String? = null
) {
    Column(modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)) {
        Text(
            text = label,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            color = TextPrimary,
            modifier = Modifier.padding(bottom = 4.dp)
        )

        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            colors = OutlinedTextFieldDefaults.colors(
                unfocusedContainerColor = Color.White,
                focusedContainerColor = Color.White,
                unfocusedBorderColor = if (error != null) Color.Red else CardBorderColor,
                focusedBorderColor = if (error != null) Color.Red else GreenPrimary
            ),
            singleLine = true,
            visualTransformation = if (isPassword && !isPasswordVisible) PasswordVisualTransformation() else VisualTransformation.None,
            keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
            trailingIcon = if (isPassword && onTogglePasswordVisibility != null) {
                {
                    Text(
                        text = if (isPasswordVisible) "Masquer" else "Afficher",
                        color = GreenPrimary,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier
                            .clickable { onTogglePasswordVisibility() }
                            .padding(end = 12.dp)
                    )
                }
            } else null
        )

        if (error != null) {
            Text(
                text = error,
                color = Color.Red,
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.padding(start = 4.dp, top = 2.dp)
            )
        }
    }
}
