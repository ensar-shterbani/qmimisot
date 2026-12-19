package com.ensar.qmimisot.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.ensar.qmimisot.data.local.dao.CategoryDao
import com.ensar.qmimisot.data.local.dao.ProductDao
import com.ensar.qmimisot.data.local.dao.PurchaseRecordDao
import com.ensar.qmimisot.data.local.dao.StoreDao
import com.ensar.qmimisot.data.local.entities.CategoryEntity
import com.ensar.qmimisot.data.local.entities.ProductEntity
import com.ensar.qmimisot.data.local.entities.PurchaseRecordEntity
import com.ensar.qmimisot.data.local.entities.StoreEntity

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
@TypeConverters(Converters::class)
abstract class QmimiSotDatabase : RoomDatabase() {

    abstract fun productDao(): ProductDao
    abstract fun categoryDao(): CategoryDao
    abstract fun storeDao(): StoreDao
    abstract fun purchaseRecordDao(): PurchaseRecordDao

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
