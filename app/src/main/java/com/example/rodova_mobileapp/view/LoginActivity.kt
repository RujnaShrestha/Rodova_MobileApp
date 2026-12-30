package com.example.rodova_mobileapp.view

import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountCircle
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Smartphone
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialException
import androidx.lifecycle.lifecycleScope
import com.example.rodova_mobileapp.R
import com.example.rodova_mobileapp.viewmodel.UserViewModel
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import kotlinx.coroutines.launch
import kotlin.jvm.java
import com.example.rodova_mobileapp.ui.theme.*

class LoginActivity : ComponentActivity() {

    private val viewModel: UserViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)


        if (viewModel.isLoggedIn()) return openHome()

        enableEdgeToEdge()
        setContent {
            LaunchedEffect(viewModel.message) {
                viewModel.message?.let {
                    Toast.makeText(this@LoginActivity, it, Toast.LENGTH_SHORT).show()
                    viewModel.messageShown()
                }
            }
            LaunchedEffect(viewModel.success) {
                if (viewModel.success) openHome()
            }

            LoginBody(
                loading = viewModel.loading,
                onLogin = viewModel::login,
                onForgot = viewModel::forgotPassword,
                onGoogle = ::googleSignIn,

                onRegister = { startActivity(Intent(this, RegistrationActivity::class.java)) }
            )
        }
    }

    private fun openHome() {
        val intent = Intent(this, MainActivity::class.java)

        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
    }


    private fun googleSignIn() {
        val option = GetSignInWithGoogleOption.Builder(getString(R.string.default_web_client_id)).build()
        val request = GetCredentialRequest.Builder().addCredentialOption(option).build()

        lifecycleScope.launch {
            try {
                val credential = CredentialManager.create(this@LoginActivity)
                    .getCredential(this@LoginActivity, request).credential
                if (credential is CustomCredential &&
                    credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
                ) {
                    viewModel.loginWithGoogle(GoogleIdTokenCredential.createFrom(credential.data).idToken)
                }
            } catch (e: GetCredentialException) {
                viewModel.showError("Google sign-in cancelled or unavailable")
            }
        }
    }
}

@Composable
fun LoginBody(
    loading: Boolean = false,
    onLogin: (String, String) -> Unit = { _, _ -> },
    onForgot: (String) -> Unit = {},
    onGoogle: () -> Unit = {},
    onRegister: () -> Unit = {}
) {
    var identifier by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var hidden by remember { mutableStateOf(true) }

        val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedContainerColor = Color.White,
        unfocusedContainerColor = Color.White,
        focusedBorderColor = Maroon,
        unfocusedBorderColor = FieldBorder
    )

    Column(
        Modifier.fillMaxSize().background(Cream).safeDrawingPadding().padding(horizontal = 20.dp)
    ) {

        Column(Modifier.weight(1f).verticalScroll(rememberScrollState())) {
            Spacer(Modifier.height(48.dp))

            Text("RODOVA", fontSize = 26.sp, fontWeight = FontWeight.Black, color = Maroon,
                modifier = Modifier.padding(start = 30.dp))
            Spacer(Modifier.height(32.dp))
            Text("Welcome back to Rodova", fontSize = 24.sp, fontWeight = FontWeight.Light, color = Maroon)
            Text("Rent authentic Gunyu Cholo, Daura Suruwal, and festival attire across Nepal.",
                fontSize = 14.sp, color = Muted)
            Spacer(Modifier.height(24.dp))


            Text("Mobile number or email", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
            OutlinedTextField(
                value = identifier,
                onValueChange = { identifier = it },
                placeholder = { Text("+977 984-1234567", color = Color.Gray) },
                leadingIcon = { Icon(Icons.Outlined.Smartphone, contentDescription = null) },
                singleLine = true,
                shape = RoundedCornerShape(6.dp),
                colors = fieldColors,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(16.dp))
            // Password
            Text("Password", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
            OutlinedTextField(
                value = password,
                onValueChange = { password = it },
                placeholder = { Text("Enter your password", color = Color.Gray) },
                leadingIcon = { Icon(Icons.Outlined.Lock, contentDescription = null) },
                trailingIcon = {
                    IconButton(onClick = { hidden = !hidden }) {
                        Icon(
                            if (hidden) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
                            contentDescription = if (hidden) "Show password" else "Hide password"
                        )
                    }
                },
                visualTransformation = if (hidden) PasswordVisualTransformation() else VisualTransformation.None,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                singleLine = true,
                shape = RoundedCornerShape(6.dp),
                colors = fieldColors,
                modifier = Modifier.fillMaxWidth()
            )

            TextButton(onClick = { onForgot(identifier) }, modifier = Modifier.align(Alignment.End)) {
                Text("Forgot password?", color = Maroon)
            }
            Spacer(Modifier.height(8.dp))

            Button(
                onClick = { onLogin(identifier, password) },
                enabled = !loading,     // blocks double taps
                shape = RoundedCornerShape(6.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Maroon),
                modifier = Modifier.fillMaxWidth().height(48.dp)
            ) {
                Text(if (loading) "Please wait..." else "Sign in to Rodova", fontWeight = FontWeight.Bold)
            }

            Row(Modifier.padding(vertical = 16.dp), verticalAlignment = Alignment.CenterVertically) {
                HorizontalDivider(Modifier.weight(1f), color = FieldBorder)
                Text("or", Modifier.padding(horizontal = 10.dp), color = Muted, fontSize = 12.sp)
                HorizontalDivider(Modifier.weight(1f), color = FieldBorder)
            }

            // AccountCircle is a stand-in; use the official Google logo before publishing
            OutlinedButton(
                onClick = onGoogle,
                enabled = !loading,
                shape = RoundedCornerShape(6.dp),
                colors = ButtonDefaults.outlinedButtonColors(containerColor = Color.White, contentColor = Color.Black),
                modifier = Modifier.fillMaxWidth().height(48.dp)
            ) {
                Icon(Icons.Outlined.AccountCircle, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("Continue with Google", fontWeight = FontWeight.Bold)
            }

            TextButton(onClick = onRegister,
                modifier = Modifier.align(Alignment.CenterHorizontally)) {
                Text("New to Rodova? Register", color = Maroon)
            }
        }

        HorizontalDivider(color = FieldBorder)
        Row(Modifier.padding(vertical = 14.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Outlined.VerifiedUser, null, Modifier.size(16.dp), tint = Muted)
            Spacer(Modifier.width(6.dp))
            Text("Verified closets & insured deposits", fontSize = 12.sp, color = Muted)
        }
    }
}

@Preview
@Composable
fun LoginPreview() {
    LoginBody()
}