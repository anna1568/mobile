package com.example.myapplication1

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update

@Dao
interface ParentChildDao {
    //может быть присвоена позже, не блокируя выполн потока


    //CREATE
    //Родитель без реплейсов, чтобы не удалялся ребёнок по CASCADE
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertParentIgnore(parent: ParentEntity): Long

    //Ребёнок можно REPLACE
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrReplaceChild(child: ChildEntity)

    //READ
    @Query("SELECT * FROM parents WHERE id = :id LIMIT 1")
    suspend fun getParentById(id: Long = 1): ParentEntity?

    @Query("SELECT * FROM children WHERE parentId = :parentId LIMIT 1")
    suspend fun getChildByParent(parentId: Long = 1): ChildEntity?

    //UPDATE
    @Update
    suspend fun updateParent(parent: ParentEntity)

    @Update
    suspend fun updateChild(child: ChildEntity)

    //UPSERT (INSERT если нет, иначе UPDATE)
    @Transaction
    suspend fun upsertParent(parent: ParentEntity) {
        val rowId = insertParentIgnore(parent)
        if (rowId == -1L) updateParent(parent)
    }

    //DELETE
    @Delete
    suspend fun deleteParent(parent: ParentEntity)

    @Delete
    suspend fun deleteChild(child: ChildEntity)


}
