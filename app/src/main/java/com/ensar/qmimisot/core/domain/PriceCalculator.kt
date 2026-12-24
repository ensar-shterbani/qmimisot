package com.ensar.qmimisot.core.domain

import com.ensar.qmimisot.data.model.PurchaseRecord
import com.ensar.qmimisot.data.model.PurchaseUnit
import com.ensar.qmimisot.data.model.Store

data class ProductPriceAnalysis(
    val latestUnitPrice: Double,
    val latestPurchase: PurchaseRecord,
    val minUnitPrice: Double,
    val cheapestPurchase: PurchaseRecord,
    val maxUnitPrice: Double,
    val averageUnitPrice: Double,
    val percentChangeVsPrevious: Double?,
    val percentChangeVsAverage: Double?,
)

data class StorePriceComparison(
    val store: Store,
    val bestUnitPrice: Double,
    val averageUnitPrice: Double,
    val latestUnitPrice: Double,
    val purchaseCount: Int,
)

object PriceCalculator {

    /**
     * Returns the normalized unit price in major currency units (e.g., 1.40 for €1.40/kg),
     * or null if any input is invalid (<= 0).
     */
    fun calculateUnitPrice(
        priceMinorUnits: Long,
        quantity: Double,
        unit: PurchaseUnit,
        packMultiplier: Long = 1L,
    ): Double? {
        if(priceMinorUnits <= 0L || quantity <= 0.0 || packMultiplier < 1L) return null
        val normalizedQuantity = quantity * packMultiplier * unit.toBaseFactor
        if(normalizedQuantity <= 0.0) return null
        val priceMajor = priceMinorUnits / 100.0
        val ratio = priceMajor / normalizedQuantity
        return ratio
    }

    fun calculateUnitPrice(record: PurchaseRecord): Double? =
        calculateUnitPrice(
            priceMinorUnits = record.priceMinorUnits,
            quantity = record.quantity,
            unit = record.purchaseUnit,
            packMultiplier = record.packMultiplier,
        )

    /**
     * Computes summary KPIs for a product's purchase history, or null if no valid records exist.
     */
    fun analyzeProduct(records: List<PurchaseRecord>): ProductPriceAnalysis? {
        val priced = records.sortedWith(
            compareByDescending<PurchaseRecord> { it.purchaseDate }
                .thenByDescending { it.createdAt }
        ).mapNotNull { record ->
            calculateUnitPrice(record)?.let { record to it }
        }
        if(priced.isEmpty()) return null

        val (latestRecord, latestPrice) = priced.first()
        val cheapest = priced.minBy { it.second }
        val maxPrice = priced.maxOf { it.second }
        val averagePrice = priced.map { it.second }.average()

        val previousPrice = priced.getOrNull(1)?.second
        val percentVsPrevious = if(previousPrice != null && previousPrice > 0.0) {
            ((latestPrice - previousPrice) / previousPrice) * 100.0
        } else null
        val percentVsAverage = if(priced.size >= 2 && averagePrice > 0.0) {
            ((latestPrice - averagePrice) / averagePrice) * 100.0
        } else null

        return ProductPriceAnalysis(
            latestUnitPrice = latestPrice,
            latestPurchase = latestRecord,
            minUnitPrice = cheapest.second,
            cheapestPurchase = cheapest.first,
            maxUnitPrice = maxPrice,
            averageUnitPrice = averagePrice,
            percentChangeVsPrevious = percentVsPrevious,
            percentChangeVsAverage = percentVsAverage,
        )
    }

    /**
     * Aggregates and sorts store comparisons ascending by best (lowest) unit price.
     */
    fun compareByStore(records: List<PurchaseRecord>): List<StorePriceComparison> {
        return records.mapNotNull { record ->
            calculateUnitPrice(record)?.let { record to it }
        }.groupBy { (record, _) -> record.store.storeId}
            .values
            .map { storeEntries ->
                val sorted = storeEntries.sortedWith(
                    compareByDescending<Pair<PurchaseRecord, Double>> { it.first.purchaseDate }
                        .thenByDescending { it.first.createdAt }
                )
                val store = sorted.first().first.store
                val prices = sorted.map { it.second }
                StorePriceComparison(
                    store = store,
                    bestUnitPrice = prices.min(),
                    averageUnitPrice = prices.average(),
                    latestUnitPrice = prices.first(),
                    purchaseCount = sorted.size,
                )
            }.sortedBy { it.bestUnitPrice }
    }
}