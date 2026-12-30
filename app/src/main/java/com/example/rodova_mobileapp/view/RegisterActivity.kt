package com.example.rodova_mobileapp.view

import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import com.example.rodova_mobileapp.viewmodel.UserViewModel
import androidx.activity.viewModels
import androidx.activity.enableEdgeToEdge
import androidx.activity.compose.setContent
import androidx.activity.ComponentActivity
import android.widget.Toast
import android.os.Bundle
import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.Call
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.rodova_mobileapp.model.UserModel
import com.example.rodova_mobileapp.ui.theme.*

class RegistrationActivity : ComponentActivity() {

    private val viewModel: UserViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            LaunchedEffect(viewModel.message) {
                viewModel.message?.let {
                    Toast.makeText(this@RegistrationActivity, it, Toast.LENGTH_LONG).show()
                    viewModel.messageShown()
                }
            }
            RegisterBody(
                loading = viewModel.loading,
                onBack = { finish() },
                onSubmit = { user, password, agreed ->
                    if (viewModel.validate(user, password, agreed)) {

                        startActivity(
                            Intent(this, OtpActivity::class.java)
                                .putExtra("name", user.fullName)
                                .putExtra("phone", user.phone)
                                .putExtra("email", user.email)
                                .putExtra("password", password)
                        )
                    }
                }
            )
        }
    }
}

@Composable
fun RegisterBody(
    loading: Boolean = false,
    onBack: () -> Unit = {},
    onSubmit: (UserModel, String, Boolean) -> Unit = { _, _, _ -> }
) {
    var name by rememberSaveable { mutableStateOf("") }
    var phone by rememberSaveable { mutableStateOf("") }
    var email by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var agreed by rememberSaveable { mutableStateOf(false) }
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
            Spacer(Modifier.height(24.dp))
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                FilledIconButton(
                    onClick = onBack,
                    shape = CircleShape,
                    colors = IconButtonDefaults.filledIconButtonColors(
                        containerColor = Color(0xFFEBE7DC), contentColor = Color.Black
                    )
                ) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back") }
                Spacer(Modifier.weight(1f))
                Text("RODOVA", fontSize = 20.sp, fontWeight = FontWeight.Black, color = Maroon)
                Spacer(Modifier.width(24.dp))
            }
            Spacer(Modifier.height(24.dp))
            Text("Create your Rodova account", fontSize = 24.sp, fontWeight = FontWeight.Light, color = Maroon)
            Text("Rent authentic Gunyu Cholo, Daura Suruwal, and festival attire across Nepal.",
                fontSize = 14.sp, color = Muted)
            Spacer(Modifier.height(24.dp))


            Text("Full name", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                placeholder = { Text("Sita Maharjan", color = Color.Gray) },
                singleLine = true,
                shape = RoundedCornerShape(6.dp),
                colors = fieldColors,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(14.dp))

            Text("Mobile number (+977)", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
            OutlinedTextField(
                value = phone,
                onValueChange = { input -> phone = input.filter { it.isDigit() }.take(10) },
                placeholder = { Text("984-1234567", color = Color.Gray) },
                leadingIcon = { Icon(Icons.Outlined.Call, contentDescription = null) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                singleLine = true,
                shape = RoundedCornerShape(6.dp),
                colors = fieldColors,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(14.dp))

            Text("Email address", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
            OutlinedTextField(
                value = email,
                onValueChange = { email = it },
                placeholder = { Text("sita@kathmandu.np", color = Color.Gray) },
                leadingIcon = { Icon(Icons.Outlined.Email, contentDescription = null) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                singleLine = true,
                shape = RoundedCornerShape(6.dp),
                colors = fieldColors,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(14.dp))

            Text("Create password", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
            OutlinedTextField(
                value = password,
                onValueChange = { password = it },
                placeholder = { Text("At least 8 characters", color = Color.Gray) },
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

            Row(Modifier.padding(top = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                Checkbox(agreed, { agreed = it },
                    colors = CheckboxDefaults.colors(checkedColor = Maroon))
                Text("I agree to Rodova's rental policy, deposit terms, and community guidelines.",
                    fontSize = 12.sp, color = Muted)
            }
        }

        Button(
            onClick = {
                onSubmit(
                    UserModel(fullName = name.trim(), phone = phone, email = email.trim()),
                    password, agreed
                )
            },
            enabled = !loading,
            shape = RoundedCornerShape(6.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Maroon),
            modifier = Modifier.fillMaxWidth().height(48.dp)
        ) {
            Text(if (loading) "Please wait..." else "Create account & send OTP", fontWeight = FontWeight.Bold)
        }
        TextButton(onClick = onBack, modifier = Modifier.align(Alignment.CenterHorizontally)) {
            Text("Already have an account? Sign in", color = Maroon)
        }
    }
}

@Preview
@Composable
fun RegisterPreview() {
    RegisterBody()
}