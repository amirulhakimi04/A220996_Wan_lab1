package com.example.a220996_wan_lab3

import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

class FirestoreRepository {

    private val db = FirebaseFirestore.getInstance()
    private val collection = db.collection("disruption_reports")

    // ── Add a new report to Firestore ──────────────────────────────────────
    suspend fun addReport(report: DisruptionReport) {
        collection.add(report).await()
    }

    // ── Get all reports as Flow (auto updates) ─────────────────────────────
    fun getReports(): Flow<List<DisruptionReport>> = callbackFlow {
        val listener = collection
            .orderBy("timestamp", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                val reports = snapshot?.documents?.mapNotNull {
                    it.toObject(DisruptionReport::class.java)
                } ?: emptyList()
                trySend(reports)
            }
        awaitClose { listener.remove() }
    }

    // ── Delete a report ────────────────────────────────────────────────────
    suspend fun deleteReport(id: String) {
        collection.document(id).delete().await()
    }
}