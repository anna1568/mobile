package com.example.myapplication1

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "children",
    foreignKeys = [
        ForeignKey(
            entity = ParentEntity::class,
            parentColumns = ["id"],
            childColumns = ["parentId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("parentId")]
)
data class ChildEntity(
    @PrimaryKey val id: Long = 1,
    val parentId: Long = 1,
    val name: String,
    val dob: String,
    val ageText: String
)
