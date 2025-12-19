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

class ChildInfoActivity : AppCompatActivity() {

    private lateinit var db: AppDatabase
    private lateinit var dao: ParentChildDao

    private lateinit var tv: TextView

    @SuppressLint("SetTextI18n")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_child_info)

        db = AppDatabase.getInstance(this)
        dao = db.parentChildDao()

        tv = findViewById(R.id.tvChildInfo)
        val btnPhoneData = findViewById<Button>(R.id.btnPhoneData)
        val btnDeleteChild = findViewById<Button>(R.id.btnDeleteChild)
        val bottomNav = findViewById<BottomNavigationView>(R.id.bottomNav)

        //первичная загрузка на экран
        loadChildToScreen()

        btnPhoneData.setOnClickListener {
            startActivity(Intent(this, PhoneDataActivity::class.java))
        }

        //кнопка удаления ребёнка
        btnDeleteChild.setOnClickListener {
            lifecycleScope.launch {
                val child = withContext(Dispatchers.IO) { dao.getChildByParent(1) }

                if (child == null) {
                    Toast.makeText(this@ChildInfoActivity, "Ребёнок не найден", Toast.LENGTH_SHORT).show()
                    return@launch
                }

                withContext(Dispatchers.IO) {
                    dao.deleteChild(child)
                }

                Toast.makeText(this@ChildInfoActivity, "Ребёнок удалён", Toast.LENGTH_SHORT).show()
                loadChildToScreen()
            }
        }

        bottomNav.selectedItemId = R.id.nav_child
        bottomNav.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_home -> {
                    startActivity(Intent(this, MainActivity::class.java))
                    true
                }
                R.id.nav_parent -> {
                    startActivity(Intent(this, ParentInfoActivity::class.java))
                    true
                }
                R.id.nav_child -> true
                R.id.nav_storage -> {
                    startActivity(Intent(this, DataStorageActivity::class.java))
                    true
                }
                else -> false
            }
        }
    }

    private fun loadChildToScreen() {
        lifecycleScope.launch {
            val child = withContext(Dispatchers.IO) { dao.getChildByParent(1) }

            //если ребёнок ноль, то мы подставляем это
            val childName = child?.name ?: "—"
            val dob = child?.dob ?: "—"
            val ageText = child?.ageText ?: "Возраст: —"

            tv.text = """
                Имя ребёнка: $childName
                Дата рождения: $dob
                $ageText
            """.trimIndent()
        }
    }
}
