package com.example.mealo.features.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.android.gms.auth.api.signin.GoogleSignInAccount
import com.google.firebase.FirebaseException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.PhoneAuthCredential
import com.google.firebase.auth.PhoneAuthOptions
import com.google.firebase.auth.PhoneAuthProvider
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import java.util.concurrent.TimeUnit
import javax.inject.Inject

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val firebaseAuth: FirebaseAuth
) : ViewModel() {

    private val _authState = MutableStateFlow<AuthState>(AuthState.Initial)
    val authState: StateFlow<AuthState> = _authState.asStateFlow()

    init {
        checkAuthState()
    }

    private fun checkAuthState() {
        val currentUser = firebaseAuth.currentUser
        if (currentUser != null) {
            val userInfo = UserInfo(
                uid = currentUser.uid,
                email = currentUser.email,
                phoneNumber = currentUser.phoneNumber,
                displayName = currentUser.displayName
            )
            _authState.value = AuthState.Authenticated(userInfo)
        } else {
            _authState.value = AuthState.Unauthenticated
        }
    }

    fun signInWithGoogle(account: GoogleSignInAccount) {
        viewModelScope.launch {
            try {
                _authState.value = AuthState.Loading
                val credential = GoogleAuthProvider.getCredential(account.idToken, null)
                val result = firebaseAuth.signInWithCredential(credential).await()
                val user = result.user
                val userInfo = UserInfo(
                    uid = user?.uid ?: "",
                    email = user?.email,
                    phoneNumber = user?.phoneNumber,
                    displayName = user?.displayName
                )
                _authState.value = AuthState.Authenticated(userInfo)
            } catch (e: Exception) {
                _authState.value = AuthState.Error(e.message ?: "Authentication failed")
            }
        }
    }

    fun sendVerificationCode(phoneNumber: String, onVerificationComplete: (String) -> Unit, onError: (String) -> Unit) {
        viewModelScope.launch {
            try {
                _authState.value = AuthState.Loading
                val callbacks = object : PhoneAuthProvider.OnVerificationStateChangedCallbacks() {
                    override fun onVerificationCompleted(credential: PhoneAuthCredential) {
                        signInWithPhoneCredential(credential)
                    }

                    override fun onVerificationFailed(e: FirebaseException) {
                        _authState.value = AuthState.Error(e.message ?: "Verification failed")
                        onError(e.message ?: "Verification failed")
                    }

                    override fun onCodeSent(verificationId: String, token: PhoneAuthProvider.ForceResendingToken) {
                        onVerificationComplete(verificationId)
                    }
                }

                val options = PhoneAuthOptions.newBuilder(firebaseAuth)
                    .setPhoneNumber(phoneNumber)
                    .setTimeout(60L, TimeUnit.SECONDS)
                    .setCallbacks(callbacks)
                    .build()

                PhoneAuthProvider.verifyPhoneNumber(options)
            } catch (e: Exception) {
                _authState.value = AuthState.Error(e.message ?: "Failed to send verification code")
                onError(e.message ?: "Failed to send verification code")
            }
        }
    }

    fun verifyPhoneNumber(verificationId: String, code: String) {
        viewModelScope.launch {
            try {
                _authState.value = AuthState.Loading
                val credential = PhoneAuthProvider.getCredential(verificationId, code)
                signInWithPhoneCredential(credential)
            } catch (e: Exception) {
                _authState.value = AuthState.Error(e.message ?: "Verification failed")
            }
        }
    }

    private fun signInWithPhoneCredential(credential: PhoneAuthCredential) {
        viewModelScope.launch {
            try {
                val result = firebaseAuth.signInWithCredential(credential).await()
                val user = result.user
                val userInfo = UserInfo(
                    uid = user?.uid ?: "",
                    email = user?.email,
                    phoneNumber = user?.phoneNumber,
                    displayName = user?.displayName
                )
                _authState.value = AuthState.Authenticated(userInfo)
            } catch (e: Exception) {
                _authState.value = AuthState.Error(e.message ?: "Authentication failed")
            }
        }
    }

    fun signOut() {
        viewModelScope.launch {
            try {
                firebaseAuth.signOut()
                _authState.value = AuthState.Unauthenticated
            } catch (e: Exception) {
                _authState.value = AuthState.Error(e.message ?: "Sign out failed")
            }
        }
    }

    fun getCurrentUserInfo(): UserInfo? {
        val user = firebaseAuth.currentUser
        return if (user != null) {
            UserInfo(
                uid = user.uid,
                email = user.email,
                phoneNumber = user.phoneNumber,
                displayName = user.displayName
            )
        } else {
            null
        }
    }
}

data class UserInfo(
    val uid: String,
    val email: String?,
    val phoneNumber: String?,
    val displayName: String?
)

sealed class AuthState {
    object Initial : AuthState()
    object Loading : AuthState()
    object Unauthenticated : AuthState()
    data class Authenticated(val userInfo: UserInfo) : AuthState()
    data class Error(val message: String) : AuthState()
}

