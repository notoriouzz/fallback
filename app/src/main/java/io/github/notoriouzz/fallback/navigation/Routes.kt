package io.github.notoriouzz.fallback.navigation

import kotlinx.serialization.Serializable

@Serializable
data object HomeRoute

@Serializable
data object LocationRoute

@Serializable
data object MetronomeRoute

@Serializable
data object FlashlightRoute

@Serializable
data object PreparednessRoute

@Serializable
data object SearchRoute

@Serializable
data object AboutRoute

@Serializable
data object SettingsRoute

@Serializable
data object DisclaimerRoute

@Serializable
data class CategoryRoute(val categoryId: String)

@Serializable
data class CardRoute(val cardId: String)

@Serializable
data class ChecklistRoute(val checklistId: String)

@Serializable
data class InfoCardRoute(val infoId: String)
