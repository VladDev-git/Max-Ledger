package com.maxledger.strengthlog.domain.model

import androidx.annotation.Keep
import kotlinx.serialization.Serializable

@Keep
@Serializable
enum class WeightUnit {
    KG,
    LB
}