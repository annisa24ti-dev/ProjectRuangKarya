package com.example.ruangkarya.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.ruangkarya.data.entity.CartEntity

@Dao
interface CartDao {

    @Query("SELECT * FROM cart ORDER BY namaKarya ASC")
    suspend fun getAll(): List<CartEntity>

    @Query("SELECT * FROM cart WHERE productId = :id LIMIT 1")
    suspend fun getById(id: Long): CartEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(item: CartEntity)

    @Query("DELETE FROM cart WHERE productId = :id")
    suspend fun delete(id: Long)

    @Query("DELETE FROM cart")
    suspend fun clear()

    @Query("SELECT COALESCE(SUM(harga * jumlah), 0) FROM cart")
    suspend fun getTotal(): Double
}
