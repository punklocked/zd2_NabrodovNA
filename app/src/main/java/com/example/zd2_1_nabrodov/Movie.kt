package com.example.zd2_1_nabrodov

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity (tableName = "Movies")
data class Movie(
    @PrimaryKey(autoGenerate = true)
    var id: Int? = null,
    @ColumnInfo(name = "title")
    val title : String,
    @ColumnInfo(name = "image")
    val image : String,
    @ColumnInfo(name = "favorite")
    var favorite : Boolean
)