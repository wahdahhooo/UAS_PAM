package com.example.uas_wahdah.model

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class Incident(
    var id: Int = 0,
    var title: String = "",
    var description: String = "",
    var category: String = "",
    var gender: String = "",
    var date: String = "",
    var imagePath: String = ""
) : Parcelable
