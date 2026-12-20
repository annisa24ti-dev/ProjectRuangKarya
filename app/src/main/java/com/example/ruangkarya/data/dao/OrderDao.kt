package com.example.ruangkarya.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.example.ruangkarya.data.entity.OrderEntity

@Dao
interface OrderDao {

    @Insert
    suspend fun insert(order: OrderEntity): Long

    @Query("SELECT * FROM orders ORDER BY tanggal DESC")
    suspend fun getAll(): List<OrderEntity>
}
