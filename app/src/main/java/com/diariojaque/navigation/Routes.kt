package com.diariojaque.navigation

import kotlinx.serialization.Serializable

/** Rotas tipadas (contracts/navigation.md). Datas vão como texto ISO. */
@Serializable data object Welcome
@Serializable data object Home
@Serializable data object Settings
@Serializable data object Credits
@Serializable data class Medications(val date: String? = null)
@Serializable data class MedicationEdit(val id: Long? = null)
@Serializable data class Water(val date: String? = null)
@Serializable data object WaterHistory
@Serializable data class Meals(val day: String? = null)
@Serializable data class MealEdit(val id: Long? = null)
@Serializable data object Media
@Serializable data class MediaEdit(val id: Long? = null)
@Serializable data class Music(val section: String = "PLAYED")
@Serializable data class Diary(val day: String? = null, val filter: String? = null)
@Serializable data class DiaryEntryEdit(val id: Long? = null, val type: String = "NOTE")
@Serializable data object House
@Serializable data object PetCollection
@Serializable data object Decorate
// Conta e amizades (spec 004, contracts/ui-and-navigation.md). A conta fica dentro de Configurações.
@Serializable data object Friends
@Serializable data class Friend(val uid: String)
@Serializable data object Sharing
@Serializable data object CloudBackup
