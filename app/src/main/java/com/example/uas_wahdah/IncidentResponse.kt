package com.example.uas_wahdah.network

import com.example.uas_wahdah.model.Incident

data class IncidentResponse(
    val status: Boolean,
    val data: List<Incident>
)
