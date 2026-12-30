package com.example.rodova_mobileapp.repo

import android.app.Activity
import com.example.rodova_mobileapp.model.UserModel
import com.google.firebase.auth.PhoneAuthCredential


interface UserRepo {
    fun login(identifier: String, password: String, callback: (Boolean, String) -> Unit)
    fun loginWithGoogle(idToken: String, callback: (Boolean, String) -> Unit)
    fun forgotPassword(identifier: String, callback: (Boolean, String) -> Unit)

    fun sendOtp(
        phone: String,
        activity: Activity,
        onCodeSent: (String) -> Unit,
        onAutoVerified: (PhoneAuthCredential) -> Unit,
        onError: (String) -> Unit
    )

    fun register(
        user: UserModel,
        password: String,
        credential: PhoneAuthCredential,
        callback: (Boolean, String) -> Unit
    )

    fun isLoggedIn(): Boolean
    fun logout()
}