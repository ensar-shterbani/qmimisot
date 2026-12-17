package com.ensar.qmimisot.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.ensar.qmimisot.data.local.entity.CategoryEntity
import com.ensar.qmimisot.data.local.entity.ProductEntity
import com.ensar.qmimisot.data.local.entity.PurchaseRecordEntity
import com.ensar.qmimisot.data.local.entity.StoreEntity

@Database(
    entities = [
        CategoryEntity::class,
        ProductEntity::class,
        StoreEntity::class,
        PurchaseRecordEntity::class,
    ],
    version = 1,
    exportSchema = true
)
abstract class QmimiSotDatabase : RoomDatabase() {

    // TODO: Add abstract DAO accessors here (e.g., abstract fun productDao(): ProductDao)

    companion object {
        private const val DATABASE_NAME = "qmimi_sot.db"

        @Volatile
        private var instance: QmimiSotDatabase? = null

        fun getInstance(context: Context): QmimiSotDatabase {
            return instance ?: synchronized(this) {
                instance ?: buildDatabase(context).also { instance = it }
            }
        }

        private fun buildDatabase(context: Context): QmimiSotDatabase {
            return Room.databaseBuilder(
                context.applicationContext,
                QmimiSotDatabase::class.java,
                DATABASE_NAME
            ).build()
        }
    }
}
