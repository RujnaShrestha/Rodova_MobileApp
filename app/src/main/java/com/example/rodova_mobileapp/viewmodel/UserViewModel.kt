package com.example.rodova_mobileapp.viewmodel

import android.app.Activity
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.example.rodova_mobileapp.model.UserModel
import com.example.rodova_mobileapp.repo.UserRepo
import com.example.rodova_mobileapp.repo.UserRepoImpl
import com.google.firebase.auth.PhoneAuthCredential
import com.google.firebase.auth.PhoneAuthProvider


class UserViewModel(private val repo: UserRepo = UserRepoImpl()) : ViewModel() {

    var loading by mutableStateOf(false)
        private set
    var codesSent by mutableStateOf(0)
        private set
    var message by mutableStateOf<String?>(null)
        private set
    var success by mutableStateOf(false)
        private set

    private var verificationId = ""
    private var pendingUser = UserModel()
    private var pendingPassword = ""

    fun isLoggedIn() = repo.isLoggedIn()
    fun logout() = repo.logout()
    fun messageShown() { message = null }
    fun showError(text: String) { loading = false; message = text }


    private fun done(ok: Boolean, text: String) {
        loading = false
        message = text
        if (ok) success = true
    }

    fun login(identifier: String, password: String) {
        if (identifier.isBlank() || password.isEmpty()) return showError("Fill in both fields")
        loading = true
        repo.login(identifier, password, ::done)
    }

    fun loginWithGoogle(idToken: String) {
        loading = true
        repo.loginWithGoogle(idToken, ::done)
    }

    fun forgotPassword(identifier: String) {
        if (identifier.isBlank()) return showError("Type your email or number first")
        repo.forgotPassword(identifier) { _, text -> message = text }
    }


    fun validate(user: UserModel, password: String, agreed: Boolean): Boolean {
        val error = when {
            user.fullName.isBlank() -> "Enter your full name"
            !user.phone.matches(Regex("9\\d{9}")) -> "Enter a 10-digit mobile number"
            !android.util.Patterns.EMAIL_ADDRESS.matcher(user.email).matches() -> "Enter a valid email"
            password.length < 8 -> "Password needs at least 8 characters"
            !agreed -> "Please accept the rental policy"
            else -> null
        }
        if (error != null) showError(error)
        return error == null
    }


    fun startOtp(user: UserModel, password: String, activity: Activity) {
        if (pendingUser.phone.isNotEmpty()) return
        pendingUser = user
        pendingPassword = password
        sendCode(activity)
    }


    fun sendCode(activity: Activity) {
        loading = true
        repo.sendOtp(
            pendingUser.phone, activity,
            onCodeSent = { verificationId = it; loading = false; codesSent++ },
            onAutoVerified = { finishRegister(it) },
            onError = { showError(it) }
        )
    }


    fun verifyOtp(code: String) {
        if (verificationId.isEmpty()) return showError("Code not sent yet. Tap Resend OTP")
        if (code.length != 6) return showError("Enter the 6-digit code")
        finishRegister(PhoneAuthProvider.getCredential(verificationId, code))
    }

    private fun finishRegister(credential: PhoneAuthCredential) {
        loading = true
        repo.register(pendingUser, pendingPassword, credential, ::done)
    }
}