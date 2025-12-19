package com.example.myapplication1

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "parents")
data class ParentEntity(
    @PrimaryKey val id: Long = 1,
    val name: String,
    val login: String,
    val password: String,

    // V2: новый столбец (для теста миграции)
    val phone: String = ""
)
