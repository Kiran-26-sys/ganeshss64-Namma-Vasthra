package com.mindmatrix.nammovastra.data.repository

import android.net.Uri
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.google.firebase.storage.FirebaseStorage
import com.mindmatrix.nammovastra.data.firebase.FirestoreCollections
import com.mindmatrix.nammovastra.data.model.LoomProduct
import com.mindmatrix.nammovastra.data.model.ProductCategory
import com.mindmatrix.nammovastra.data.model.UiState
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.tasks.await
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ProductRepository @Inject constructor(
    private val firestore: FirebaseFirestore,
    private val storage: FirebaseStorage
) {
    fun getAllProducts(category: ProductCategory? = null): Flow<UiState<List<LoomProduct>>> =
        callbackFlow {
            trySend(UiState.Loading)
            val query = if (category != null) {
                firestore.collection(FirestoreCollections.PRODUCTS)
                    .whereEqualTo("category", category.name)
                    .orderBy("createdAt", Query.Direction.DESCENDING)
            } else {
                firestore.collection(FirestoreCollections.PRODUCTS)
                    .orderBy("createdAt", Query.Direction.DESCENDING)
            }
            val listener = query.addSnapshotListener { snapshot, error ->
                if (error != null) {
                    trySend(UiState.Error(error.message ?: "Failed to fetch products"))
                    return@addSnapshotListener
                }
                val products = snapshot?.documents?.mapNotNull {
                    it.toObject(LoomProduct::class.java)
                } ?: emptyList()
                trySend(UiState.Success(products))
            }
            awaitClose { listener.remove() }
        }

    fun getProductsByWeaver(weaverId: String): Flow<UiState<List<LoomProduct>>> = callbackFlow {
        trySend(UiState.Loading)
        val listener = firestore.collection(FirestoreCollections.PRODUCTS)
            .whereEqualTo("weaverId", weaverId)
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    trySend(UiState.Error(error.message ?: "Failed"))
                    return@addSnapshotListener
                }
                val products = snapshot?.documents?.mapNotNull {
                    it.toObject(LoomProduct::class.java)
                } ?: emptyList()
                trySend(UiState.Success(products))
            }
        awaitClose { listener.remove() }
    }

    fun uploadProductImage(uri: Uri, weaverId: String): Flow<UiState<String>> = flow {
        emit(UiState.Loading)
        try {
            val fileName = "products/${weaverId}/${UUID.randomUUID()}.jpg"
            val ref = storage.reference.child(fileName)
            ref.putFile(uri).await()
            val downloadUrl = ref.downloadUrl.await().toString()
            emit(UiState.Success(downloadUrl))
        } catch (e: Exception) {
            emit(UiState.Error(e.message ?: "Failed to upload image"))
        }
    }

    fun addProduct(product: LoomProduct): Flow<UiState<String>> = flow {
        emit(UiState.Loading)
        try {
            val ref = firestore.collection(FirestoreCollections.PRODUCTS).document()
            firestore.collection(FirestoreCollections.PRODUCTS)
                .document(ref.id)
                .set(product.copy())
                .await()
            emit(UiState.Success(ref.id))
        } catch (e: Exception) {
            emit(UiState.Error(e.message ?: "Failed to add product"))
        }
    }

    fun deleteProduct(productId: String): Flow<UiState<Unit>> = flow {
        emit(UiState.Loading)
        try {
            firestore.collection(FirestoreCollections.PRODUCTS)
                .document(productId)
                .delete()
                .await()
            emit(UiState.Success(Unit))
        } catch (e: Exception) {
            emit(UiState.Error(e.message ?: "Failed to delete product"))
        }
    }

    fun toggleAvailability(productId: String, available: Boolean): Flow<UiState<Unit>> = flow {
        emit(UiState.Loading)
        try {
            firestore.collection(FirestoreCollections.PRODUCTS)
                .document(productId)
                .update("isAvailable", available)
                .await()
            emit(UiState.Success(Unit))
        } catch (e: Exception) {
            emit(UiState.Error(e.message ?: "Failed to update"))
        }
    }
}