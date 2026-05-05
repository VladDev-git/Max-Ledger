package com.maxledger.strengthlog.domain.model

import kotlin.math.round

fun Float.toUnit(unit: WeightUnit): Float {
    return when (unit) {
        WeightUnit.KG -> this
        WeightUnit.LB -> this * 2.20462f
    }
}

fun Float.formatWeight(unit: WeightUnit): String {
    val converted = this.toUnit(unit)
    val rounded = round(converted * 10f) / 10f
    return "$rounded ${unit.name.lowercase()}"
}