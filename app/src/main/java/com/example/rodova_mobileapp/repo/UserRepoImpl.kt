package com.example.rodova_mobileapp.repo

import android.app.Activity
import com.example.rodova_mobileapp.model.UserModel
import com.google.firebase.FirebaseException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.PhoneAuthCredential
import com.google.firebase.auth.PhoneAuthOptions
import com.google.firebase.auth.PhoneAuthProvider
import com.google.firebase.database.FirebaseDatabase
import java.util.concurrent.TimeUnit

class UserRepoImpl : UserRepo {

    private val auth = FirebaseAuth.getInstance()
    private val root = FirebaseDatabase.getInstance().reference
    private var resendToken: PhoneAuthProvider.ForceResendingToken? = null


    private fun resolveEmail(identifier: String, onResult: (String?, String) -> Unit) {
        val input = identifier.trim()
        if ("@" in input) return onResult(input, "")

        val phone = input.filter { it.isDigit() }.takeLast(10)
        if (phone.length != 10) return onResult(null, "Enter a valid email or mobile number")

        root.child("phones").child(phone).child("email").get()
            .addOnSuccessListener { snap ->
                onResult(snap.getValue(String::class.java), "No account with this number")
            }
            .addOnFailureListener { onResult(null, it.message ?: "Could not check number") }
    }

    override fun login(identifier: String, password: String, callback: (Boolean, String) -> Unit) {
        resolveEmail(identifier) { email, error ->
            if (email == null) return@resolveEmail callback(false, error)
            auth.signInWithEmailAndPassword(email, password)
                .addOnSuccessListener { callback(true, "Welcome back") }
                .addOnFailureListener { callback(false, "Wrong email/number or password") }
        }
    }

    override fun loginWithGoogle(idToken: String, callback: (Boolean, String) -> Unit) {
        val credential = GoogleAuthProvider.getCredential(idToken, null)
        auth.signInWithCredential(credential)
            .addOnSuccessListener { result ->
                val u = result.user ?: return@addOnSuccessListener callback(false, "Google sign-in failed")

                if (result.additionalUserInfo?.isNewUser == true) {
                    val profile = UserModel(u.uid, u.displayName ?: "", "", u.email ?: "")
                    root.child("users").child(u.uid).setValue(profile)
                }
                callback(true, "Signed in with Google")
            }
            .addOnFailureListener { callback(false, it.message ?: "Google sign-in failed") }
    }

    override fun forgotPassword(identifier: String, callback: (Boolean, String) -> Unit) {
        resolveEmail(identifier) { email, error ->
            if (email == null) return@resolveEmail callback(false, error)
            auth.sendPasswordResetEmail(email)
                .addOnSuccessListener { callback(true, "If the account exists, a reset link was emailed") }
                .addOnFailureListener { callback(false, it.message ?: "Could not send reset link") }
        }
    }

    override fun sendOtp(
        phone: String,
        activity: Activity,
        onCodeSent: (String) -> Unit,
        onAutoVerified: (PhoneAuthCredential) -> Unit,
        onError: (String) -> Unit
    ) {
        val callbacks = object : PhoneAuthProvider.OnVerificationStateChangedCallbacks() {
            override fun onVerificationCompleted(credential: PhoneAuthCredential) =
                onAutoVerified(credential)

            override fun onVerificationFailed(e: FirebaseException) {
                android.util.Log.e("RODOVA", "OTP failed", e)
                onError(e.message ?: "Could not send OTP")
            }

            override fun onCodeSent(id: String, token: PhoneAuthProvider.ForceResendingToken) {
                resendToken = token
                onCodeSent(id)
            }
        }

        val options = PhoneAuthOptions.newBuilder(auth)
            .setPhoneNumber("+977$phone")
            .setTimeout(60L, TimeUnit.SECONDS)
            .setActivity(activity)
            .setCallbacks(callbacks)
        resendToken?.let { options.setForceResendingToken(it) }
        PhoneAuthProvider.verifyPhoneNumber(options.build())
    }


    override fun register(
        user: UserModel,
        password: String,
        credential: PhoneAuthCredential,
        callback: (Boolean, String) -> Unit
    ) {
        auth.createUserWithEmailAndPassword(user.email, password)
            .addOnSuccessListener { result ->
                val account = result.user ?: return@addOnSuccessListener callback(false, "Sign up failed")


                fun rollback(message: String) {
                    account.delete().addOnCompleteListener { callback(false, message) }
                }

                account.linkWithCredential(credential)
                    .addOnSuccessListener {
                        val saved = user.copy(uid = account.uid)
                        val updates = mapOf<String, Any>(
                            "users/${account.uid}" to saved,
                            "phones/${user.phone}" to mapOf("uid" to account.uid, "email" to user.email)
                        )
                        root.updateChildren(updates)
                            .addOnSuccessListener { callback(true, "Account created") }
                            .addOnFailureListener { rollback(it.message ?: "Could not save profile") }
                    }
                    .addOnFailureListener { rollback(it.message ?: "Wrong OTP") }
            }
            .addOnFailureListener { callback(false, it.message ?: "Sign up failed") }
    }

    override fun isLoggedIn() = auth.currentUser != null

    override fun logout() = auth.signOut()
}