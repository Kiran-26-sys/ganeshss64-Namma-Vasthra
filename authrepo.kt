package com.mindmatrix.nammovastra.data.repository

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.PhoneAuthCredential
import com.google.firebase.auth.PhoneAuthOptions
import com.google.firebase.auth.PhoneAuthProvider
import com.google.firebase.firestore.FirebaseFirestore
import com.mindmatrix.nammovastra.data.firebase.FirestoreCollections
import com.mindmatrix.nammovastra.data.model.WeaverProfile
import com.mindmatrix.nammovastra.data.model.UiState
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AuthRepository @Inject constructor(
    private val auth: FirebaseAuth,
    private val firestore: FirebaseFirestore
) {
    val currentUser: FirebaseUser? get() = auth.currentUser
    val isLoggedIn: Boolean get() = auth.currentUser != null

    fun authStateFlow(): Flow<FirebaseUser?> = callbackFlow {
        val listener = FirebaseAuth.AuthStateListener { trySend(it.currentUser) }
        auth.addAuthStateListener(listener)
        awaitClose { auth.removeAuthStateListener(listener) }
    }

    fun signInWithCredential(credential: PhoneAuthCredential): Flow<UiState<FirebaseUser>> = flow {
        emit(UiState.Loading)
        try {
            val result = auth.signInWithCredential(credential).await()
            result.user?.let { emit(UiState.Success(it)) }
                ?: emit(UiState.Error("Authentication failed"))
        } catch (e: Exception) {
            emit(UiState.Error(e.message ?: "Unknown error"))
        }
    }

    fun saveWeaverProfile(profile: WeaverProfile): Flow<UiState<Unit>> = flow {
        emit(UiState.Loading)
        try {
            firestore.collection(FirestoreCollections.USERS)
                .document(profile.uid)
                .set(profile)
                .await()
            emit(UiState.Success(Unit))
        } catch (e: Exception) {
            emit(UiState.Error(e.message ?: "Failed to save profile"))
        }
    }

    fun getWeaverProfile(uid: String): Flow<UiState<WeaverProfile>> = flow {
        emit(UiState.Loading)
        try {
            val doc = firestore.collection(FirestoreCollections.USERS)
                .document(uid)
                .get()
                .await()
            val profile = doc.toObject(WeaverProfile::class.java)
            if (profile != null) emit(UiState.Success(profile))
            else emit(UiState.Error("Profile not found"))
        } catch (e: Exception) {
            emit(UiState.Error(e.message ?: "Failed to fetch profile"))
        }
    }

    fun signOut() = auth.signOut()
}