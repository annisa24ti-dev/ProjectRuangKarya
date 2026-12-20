package com.example.ruangkarya.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.example.ruangkarya.data.entity.OrderItemEntity

@Dao
interface OrderItemDao {

    @Insert
    suspend fun insertAll(items: List<OrderItemEntity>)

    @Query("SELECT * FROM order_items WHERE orderId = :orderId")
    suspend fun getByOrder(orderId: Long): List<OrderItemEntity>

    @Query("SELECT EXISTS(SELECT 1 FROM order_items WHERE productId = :productId)")
    suspend fun hasPurchased(productId: Long): Boolean
}
