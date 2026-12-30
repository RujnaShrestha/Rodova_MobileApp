package com.example.rodova_mobileapp.view

import androidx.compose.material3.Button
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.rodova_mobileapp.viewmodel.UserViewModel

class MainActivity : ComponentActivity() {

    private val viewModel: UserViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            Column(
                Modifier.fillMaxSize().padding(20.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("You are signed in to Rodova")
                Spacer(Modifier.height(16.dp))
                Button(onClick = {
                    viewModel.logout()
                    startActivity(Intent(this@MainActivity, LoginActivity::class.java))
                    finish()
                }) {
                    Text("Log out")
                }
            }
        }
    }
}