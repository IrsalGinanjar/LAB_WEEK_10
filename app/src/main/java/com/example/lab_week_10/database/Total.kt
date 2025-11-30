package com.example.lab_week_10.database

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "total")
data class Total(
    @PrimaryKey
    @ColumnInfo(name = "id")
    val id: Long = 1,

    @ColumnInfo(name = "value")
    val value: Int = 0,

    @ColumnInfo(name = "last_updated")
    val lastUpdated: String = ""
)