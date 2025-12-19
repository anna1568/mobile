package com.example.myapplication1

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.google.android.material.bottomnavigation.BottomNavigationView
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class ParentInfoActivity : AppCompatActivity() {

    private lateinit var db: AppDatabase
    private lateinit var dao: ParentChildDao

    private lateinit var tv: TextView

    @SuppressLint("SetTextI18n")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_parent_info)

        db = AppDatabase.getInstance(this)
        dao = db.parentChildDao()

        tv = findViewById(R.id.tvParentInfo)
        val btnDeleteParent = findViewById<Button>(R.id.btnDeleteParent)
        val bottomNav = findViewById<BottomNavigationView>(R.id.bottomNav)

        //первичная загрузка на экран
        loadParentToScreen()

        //кнопка удаления родителя
        btnDeleteParent.setOnClickListener {
            lifecycleScope.launch {
                val parent = withContext(Dispatchers.IO) { dao.getParentById(1) }

                if (parent == null) {
                    Toast.makeText(this@ParentInfoActivity, "Родитель не найден", Toast.LENGTH_SHORT).show()
                    return@launch
                }

                withContext(Dispatchers.IO) {
                    //удаляем родителя -> из-за CASCADE автоматически удалится ребёнок
                    dao.deleteParent(parent)
                }

                Toast.makeText(this@ParentInfoActivity, "Родитель удалён", Toast.LENGTH_SHORT).show()
                loadParentToScreen()
            }
        }

        bottomNav.selectedItemId = R.id.nav_parent
        bottomNav.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_home -> {
                    startActivity(Intent(this, MainActivity::class.java))
                    true
                }
                R.id.nav_parent -> true
                R.id.nav_child -> {
                    startActivity(Intent(this, ChildInfoActivity::class.java))
                    true
                }
                R.id.nav_storage -> {
                    startActivity(Intent(this, DataStorageActivity::class.java))
                    true
                }
                else -> false
            }
        }
    }

    private fun loadParentToScreen() {
        lifecycleScope.launch {
            val parent = withContext(Dispatchers.IO) { dao.getParentById(1) }

            val name = parent?.name ?: "—"
            val login = parent?.login ?: "—"
            val password = parent?.password ?: "—"

            tv.text = """
                Имя родителя: $name
                Логин: $login
                Пароль: $password
            """.trimIndent()
        }
    }
}
