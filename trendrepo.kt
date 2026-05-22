package com.mindmatrix.nammovastra.data.repository

import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.mindmatrix.nammovastra.data.firebase.FirestoreCollections
import com.mindmatrix.nammovastra.data.model.TrendItem
import com.mindmatrix.nammovastra.data.model.UiState
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TrendRepository @Inject constructor(
    private val firestore: FirebaseFirestore
) {
    fun getTrends(): Flow<UiState<List<TrendItem>>> = callbackFlow {
        trySend(UiState.Loading)
        val listener = firestore.collection(FirestoreCollections.TRENDS)
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    trySend(UiState.Error(error.message ?: "Failed to fetch trends"))
                    return@addSnapshotListener
                }
                val items = snapshot?.documents?.mapNotNull {
                    it.toObject(TrendItem::class.java)
                } ?: emptyList()
                trySend(UiState.Success(items))
            }
        awaitClose { listener.remove() }
    }

    fun getFeaturedTrends(): Flow<UiState<List<TrendItem>>> = callbackFlow {
        trySend(UiState.Loading)
        val listener = firestore.collection(FirestoreCollections.TRENDS)
            .whereEqualTo("isFeatured", true)
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .limit(6)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    trySend(UiState.Error(error.message ?: "Failed to fetch trends"))
                    return@addSnapshotListener
                }
                val items = snapshot?.documents?.mapNotNull {
                    it.toObject(TrendItem::class.java)
                } ?: emptyList()
                trySend(UiState.Success(items))
            }
        awaitClose { listener.remove() }
    }

    fun seedSampleTrends(): Flow<UiState<Unit>> = flow {
        emit(UiState.Loading)
        try {
            val sampleTrends = listOf(
                TrendItem(
                    title = "Pastel Silk Revival",
                    description = "Soft pastels dominating urban bridal markets this season",
                    colors = listOf("#F8BBD9", "#E1BEE7", "#BBDEFB", "#C8E6C9"),
                    patterns = listOf("Floral", "Geometric"),
                    season = "Summer 2024",
                    tags = listOf("bridal", "silk", "pastel"),
                    isFeatured = true
                ),
                TrendItem(
                    title = "Traditional Checks Comeback",
                    description = "Molakalmuru checks trending heavily in urban fashion weeks",
                    colors = listOf("#8B1A1A", "#D4A017", "#1B5E20", "#0D47A1"),
                    patterns = listOf("Checks", "Stripes"),
                    season = "Autumn 2024",
                    tags = listOf("traditional", "checks", "cotton"),
                    isFeatured = true
                ),
                TrendItem(
                    title = "Earth Tones Collection",
                    description = "Sustainable earthy tones for eco-conscious buyers",
                    colors = listOf("#795548", "#A1887F", "#D7CCC8", "#4E342E"),
                    patterns = listOf("Plain", "Subtle Zari"),
                    season = "Winter 2024",
                    tags = listOf("sustainable", "earthy", "minimalist"),
                    isFeatured = false
                )
            )
            val batch = firestore.batch()
            sampleTrends.forEach { trend ->
                val ref = firestore.collection(FirestoreCollections.TRENDS).document()
                batch.set(ref, trend)
            }
            batch.commit().await()
            emit(UiState.Success(Unit))
        } catch (e: Exception) {
            emit(UiState.Error(e.message ?: "Failed to seed trends"))
        }
    }
}