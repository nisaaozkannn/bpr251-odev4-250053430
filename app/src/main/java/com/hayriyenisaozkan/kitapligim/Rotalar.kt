package com.hayriyenisaozkan.kitapligim

import kotlinx.serialization.Serializable

@Serializable
data object ListeRota

@Serializable
data class DetayRota(val kitapId: Int)

@Serializable
data object EkleRota

@Serializable
data object KitapBulRota
