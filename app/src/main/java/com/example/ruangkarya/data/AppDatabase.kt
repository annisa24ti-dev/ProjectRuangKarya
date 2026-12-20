package com.example.ruangkarya.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.ruangkarya.data.dao.CartDao
import com.example.ruangkarya.data.dao.KaryaDao
import com.example.ruangkarya.data.dao.OrderDao
import com.example.ruangkarya.data.dao.OrderItemDao
import com.example.ruangkarya.data.dao.ReviewDao
import com.example.ruangkarya.data.entity.CartEntity
import com.example.ruangkarya.data.entity.KaryaEntity
import com.example.ruangkarya.data.entity.OrderEntity
import com.example.ruangkarya.data.entity.OrderItemEntity
import com.example.ruangkarya.data.entity.ReviewEntity

@Database(
    entities = [
        KaryaEntity::class,
        CartEntity::class,
        OrderEntity::class,
        OrderItemEntity::class,
        ReviewEntity::class
    ],
    version = 3,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun karyaDao(): KaryaDao
    abstract fun cartDao(): CartDao
    abstract fun orderDao(): OrderDao
    abstract fun orderItemDao(): OrderItemDao
    abstract fun reviewDao(): ReviewDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "ruangkarya_database"
                )
                    .fallbackToDestructiveMigration(true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
