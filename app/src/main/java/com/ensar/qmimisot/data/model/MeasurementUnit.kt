package com.ensar.qmimisot.data.model

enum class UnitFamily(val baseUnitSymbol: String) {
    WEIGHT("kg"),
    VOLUME("L"),
    COUNT("copë"),
}

enum class PurchaseUnit(
    val family: UnitFamily,
    val symbol: String,
    val toBaseFactor: Double
) {
    GRAM(
        family = UnitFamily.WEIGHT,
        symbol = "g",
        toBaseFactor = 0.001,
    ),
    KILOGRAM(
        family = UnitFamily.WEIGHT,
        symbol = "kg",
        toBaseFactor = 1.0,
    ),
    MILLILITER(
        family = UnitFamily.VOLUME,
        symbol = "ml",
        toBaseFactor = 0.001,
    ),
    LITER(
        family = UnitFamily.VOLUME,
        symbol = "L",
        toBaseFactor = 1.0,
    ),
    PIECE(
        family = UnitFamily.COUNT,
        symbol = "copë",
        toBaseFactor = 1.0,
    ),
}