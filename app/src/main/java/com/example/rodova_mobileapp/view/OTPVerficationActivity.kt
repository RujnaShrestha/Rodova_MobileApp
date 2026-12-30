package com.example.rodova_mobileapp.view

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.Sms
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
import com.example.rodova_mobileapp.viewmodel.UserViewModel
import kotlinx.coroutines.delay
import com.example.rodova_mobileapp.ui.theme.*



class OtpActivity : ComponentActivity() {

    private val viewModel: UserViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()


        val phone = intent.getStringExtra("phone").orEmpty()
        val user = UserModel(
            fullName = intent.getStringExtra("name").orEmpty(),
            phone = phone,
            email = intent.getStringExtra("email").orEmpty()
        )
        viewModel.startOtp(user, intent.getStringExtra("password").orEmpty(), this)

        setContent {
            LaunchedEffect(viewModel.message) {
                viewModel.message?.let {
                    Toast.makeText(this@OtpActivity, it, Toast.LENGTH_LONG).show()
                    viewModel.messageShown()
                }
            }
            LaunchedEffect(viewModel.success) {
                if (viewModel.success) {
                    viewModel.logout()
                    val intent = Intent(this@OtpActivity, LoginActivity::class.java)
                    intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
                    startActivity(intent)
                    finish()
                }
            }

            OtpBody(
                phone = phone,
                loading = viewModel.loading,
                codesSent = viewModel.codesSent,
                onBack = { finish() },
                onResend = { viewModel.sendCode(this) },
                onVerify = viewModel::verifyOtp
            )
        }
    }
}

@Composable
fun OtpBody(
    phone: String = "9841234567",
    loading: Boolean = false,
    codesSent: Int = 0,
    onBack: () -> Unit = {},
    onResend: () -> Unit = {},
    onVerify: (String) -> Unit = {}
) {
    var code by rememberSaveable { mutableStateOf("") }
    var seconds by rememberSaveable { mutableStateOf(60) }
    var timedFor by rememberSaveable { mutableStateOf(0) }


    LaunchedEffect(codesSent) {
        if (codesSent != timedFor) {
            timedFor = codesSent
            seconds = 60
        }
        while (seconds > 0) {
            delay(1000)
            seconds--
        }
    }

    Column(
        Modifier.fillMaxSize().background(Cream).safeDrawingPadding().imePadding()
            .padding(horizontal = 20.dp)
    ) {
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

        Spacer(Modifier.height(32.dp))
        Box(
            Modifier.size(48.dp).background(Beige, RoundedCornerShape(8.dp)),
            contentAlignment = Alignment.Center
        ) { Icon(Icons.Outlined.Sms, contentDescription = null, tint = Maroon) }

        Spacer(Modifier.height(10.dp))
        Text("Verify your number", fontSize = 26.sp, fontWeight = FontWeight.Light, color = Maroon)
        Text("Enter the 6-digit code sent via SMS to", fontSize = 14.sp, color = Muted)
        Spacer(Modifier.height(6.dp))
        Text("+977 ${phone.take(3)}-${phone.drop(3)}", fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(32.dp))


        BasicTextField(
            value = code,
            onValueChange = { input -> code = input.filter { it.isDigit() }.take(6) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
            decorationBox = {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    repeat(6) { index ->
                        val active = index == code.length      // box being typed
                        Box(
                            Modifier.weight(1f).height(56.dp)
                                .background(Color.White, RoundedCornerShape(6.dp))
                                .border(
                                    if (active) 2.dp else 1.dp,
                                    if (active) Maroon else FieldBorder,
                                    RoundedCornerShape(6.dp)
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(code.getOrNull(index)?.toString() ?: "",
                                fontSize = 20.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        )

        Spacer(Modifier.height(8.dp))
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            if (seconds > 0) {
                Text("Resend code in %02d:%02d".format(seconds / 60, seconds % 60),
                    fontSize = 12.sp, color = Muted)
            }
            Spacer(Modifier.weight(1f))
            TextButton(onClick = onResend, enabled = seconds == 0 && !loading) {
                Text("Resend OTP", fontSize = 12.sp,
                    color = if (seconds == 0) Maroon else Muted)
            }
        }

        Spacer(Modifier.weight(1f))
        Button(
            onClick = { onVerify(code) },
            enabled = !loading && code.length == 6,
            shape = RoundedCornerShape(6.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Maroon),
            modifier = Modifier.fillMaxWidth().height(48.dp)
        ) {
            Text(if (loading) "Please wait..." else "Verify & continue", fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.height(24.dp))
    }
}

@Preview
@Composable
fun OtpPreview() {
    OtpBody()
}