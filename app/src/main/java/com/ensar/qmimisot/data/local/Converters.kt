package com.ensar.qmimisot.data.local

import androidx.room.TypeConverter
import com.ensar.qmimisot.core.model.PurchaseUnit
import com.ensar.qmimisot.core.model.UnitFamily

class Converters {
    @TypeConverter
    fun fromUnitFamily(value: UnitFamily): String = value.name

    @TypeConverter
    fun toUnitFamily(value: String): UnitFamily = UnitFamily.valueOf(value)

    @TypeConverter
    fun fromPurchaseUnit(value: PurchaseUnit): String = value.name

    @TypeConverter
    fun toPurchaseUnit(value: String): PurchaseUnit = PurchaseUnit.valueOf(value)
}