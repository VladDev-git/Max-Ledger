package com.maxledger.strengthlog.ui.theme.navigation

import androidx.annotation.Keep
import com.maxledger.strengthlog.domain.model.ExerciseType
import kotlinx.serialization.Serializable

@Keep
@Serializable
sealed interface Route {
    @Serializable
    data object Splash : Route

    @Serializable
    data object Home : Route

    @Serializable
    data class Exercise(val type: ExerciseType) : Route

    @Serializable
    data object Settings : Route
}