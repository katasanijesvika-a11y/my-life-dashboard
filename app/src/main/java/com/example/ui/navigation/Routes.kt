package com.example.ui.navigation

import kotlinx.serialization.Serializable

@Serializable
sealed interface AppRoute {
    @Serializable
    data object Home : AppRoute

    @Serializable
    data object Habits : AppRoute

    @Serializable
    data object Fitness : AppRoute

    @Serializable
    data object Study : AppRoute

    @Serializable
    data object Nutrition : AppRoute

    @Serializable
    data object Progress : AppRoute

    @Serializable
    data object Settings : AppRoute
}
