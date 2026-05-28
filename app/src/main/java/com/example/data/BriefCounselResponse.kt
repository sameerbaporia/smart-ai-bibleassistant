package com.example.data

// Standalone DTO for Gemini search comfort response to prevent Room/KSP collision
data class BriefCounselResponse(
    val comfortText: String,
    val verseText: String,
    val verseReference: String,
    val explanation: String
)
