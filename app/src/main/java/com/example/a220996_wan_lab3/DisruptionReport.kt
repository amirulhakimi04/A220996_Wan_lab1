package com.example.a220996_wan_lab3

import com.google.firebase.firestore.DocumentId

// ── Firestore Data Class ───────────────────────────────────────────────────
data class DisruptionReport(
    @DocumentId
    val id:           String = "",
    val title:        String = "",
    val location:     String = "",
    val description:  String = "",
    val reportedBy:   String = "",
    val timestamp:    Long   = System.currentTimeMillis()
)