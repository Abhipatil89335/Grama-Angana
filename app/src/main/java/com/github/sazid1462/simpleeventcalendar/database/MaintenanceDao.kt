package com.github.sazid1462.simpleeventcalendar.database

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface MaintenanceDao {
    @Query("SELECT * FROM maintenance_items ORDER BY id DESC")
    fun getAllItems(): LiveData<List<MaintenanceItem>>

    @Query("SELECT * FROM maintenance_items")
    fun getAllItemsList(): List<MaintenanceItem>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insert(item: MaintenanceItem)

    @Query("UPDATE maintenance_items SET currentAmount = currentAmount + :amount WHERE id = :id")
    fun pledgeAmount(id: Int, amount: Int)
}
