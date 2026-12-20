package com.example.extragum

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

// Holds everything the user submitted, so we can send it to the second Activity.
// @Parcelize writes the Parcelable code for us (notes 2.5.1).
@Parcelize
data class GumOrder(
    val name: String,
    val phone: String,
    val flavor: String,
    val packSize: Int,
    val extras: String,
    val homeDelivery: Boolean,
    val deliveryDate: String,
    val notes: String,
    val photoUri: String?,
    val basket: String
) : Parcelable
