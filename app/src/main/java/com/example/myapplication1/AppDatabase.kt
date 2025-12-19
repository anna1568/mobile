package com.example.myapplication1

import android.content.Context
import android.util.Log
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [ParentEntity::class, ChildEntity::class],
    version = 2,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun parentChildDao(): ParentChildDao

    companion object {
        private const val TAG = "MIGRATION"
        private const val DB_NAME = "parents_children.db" // <-- Поставь тут своё старое имя, если было другое

        @Volatile
        private var INSTANCE: AppDatabase? = null

        // Миграция v1 на v2: добавляем колонку phone в parents
        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(database: SupportSQLiteDatabase) {
                Log.d(TAG, "Старт миграции 1 -> 2")

                database.query("SELECT COUNT(*) FROM parents").use { c ->
                    c.moveToFirst()
                    Log.d(TAG, "parents до миграции: ${c.getInt(0)}")
                }

                database.execSQL(
                    "ALTER TABLE parents ADD COLUMN phone TEXT NOT NULL DEFAULT ''"
                )
                Log.d(TAG, "Добавили колонку parents.phone")

                database.query("SELECT id, name, login, password, phone FROM parents LIMIT 5").use { c ->
                    while (c.moveToNext()) {
                        val id = c.getLong(c.getColumnIndexOrThrow("id"))
                        val name = c.getString(c.getColumnIndexOrThrow("name"))
                        val login = c.getString(c.getColumnIndexOrThrow("login"))
                        val password = c.getString(c.getColumnIndexOrThrow("password"))
                        val phone = c.getString(c.getColumnIndexOrThrow("phone"))
                        Log.d(TAG, "Parent#$id: $name, $login, $password, phone='$phone'")
                    }
                }

                Log.d(TAG, "Миграция 1 -> 2 завершена")
            }
        }

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    DB_NAME
                )
                    // Для проверки миграций лучше НЕ включать destructive:
                    // .fallbackToDestructiveMigration()

                    .addMigrations(MIGRATION_1_2)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
