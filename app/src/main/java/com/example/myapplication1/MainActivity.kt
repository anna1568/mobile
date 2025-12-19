package com.example.myapplication1

import android.app.DatePickerDialog
import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.google.android.material.bottomnavigation.BottomNavigationView
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Calendar

class MainActivity : AppCompatActivity() {

    private lateinit var db: AppDatabase
    private lateinit var dao: ParentChildDao

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val sys = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(sys.left, sys.top, sys.right, sys.bottom)
            insets
        }

        db = AppDatabase.getInstance(this)
        dao = db.parentChildDao()

        val etParentName = findViewById<EditText>(R.id.etParentName)
        val etLogin = findViewById<EditText>(R.id.etLogin)
        val etPassword = findViewById<EditText>(R.id.etPassword)
        val etChildName = findViewById<EditText>(R.id.etChildName)
        val etChildDob = findViewById<EditText>(R.id.etChildDob)
        val tvAge = findViewById<TextView>(R.id.tvAge)
        val btnSubmit = findViewById<Button>(R.id.btnSubmit)
        val bottomNav = findViewById<BottomNavigationView>(R.id.bottomNav)

        lifecycleScope.launch {
            val parent = withContext(Dispatchers.IO) { dao.getParentById(1) }
            val child = withContext(Dispatchers.IO) { dao.getChildByParent(1) }

            if (parent != null) {
                etParentName.setText(parent.name)
                etLogin.setText(parent.login)
                etPassword.setText(parent.password)
            }

            if (child != null) {
                etChildName.setText(child.name)
                etChildDob.setText(child.dob)
                tvAge.text = child.ageText
            } else {
                tvAge.text = "Возраст: —"
            }
        }

        etChildDob.setOnClickListener {
            val now = Calendar.getInstance()
            val year = now.get(Calendar.YEAR)
            val month = now.get(Calendar.MONTH)
            val day = now.get(Calendar.DAY_OF_MONTH)

            val dlg = DatePickerDialog(this, { _, y, m, d ->
                val dd = String.format("%02d", d)
                val mm = String.format("%02d", m + 1)
                etChildDob.setText("$dd.$mm.$y")

                val age = calculateAge(y, m, d)
                tvAge.text = "Возраст: $age"
            }, year, month, day)

            dlg.show()
        }

        btnSubmit.setOnClickListener {
            val parentName = etParentName.text.toString().trim()
            val login = etLogin.text.toString().trim()
            val password = etPassword.text.toString()
            val childName = etChildName.text.toString().trim()
            val dob = etChildDob.text.toString().trim()
            val ageText = tvAge.text.toString()

            if (parentName.isEmpty() || login.isEmpty() || password.isEmpty()
                || childName.isEmpty() || dob.isEmpty()
            ) {
                Toast.makeText(this, "Заполните все поля", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            lifecycleScope.launch {
                withContext(Dispatchers.IO) {
                    //апсерт родителя без удаления (чтобы ребёнок не удалялся по CASCADE)
                    dao.upsertParent(
                        ParentEntity(
                            id = 1,
                            name = parentName,
                            login = login,
                            password = password
                        )
                    )

                    dao.insertOrReplaceChild(
                        ChildEntity(
                            id = 1,
                            parentId = 1,
                            name = childName,
                            dob = dob,
                            ageText = ageText
                        )
                    )
                }

                Toast.makeText(
                    this@MainActivity,
                    "Данные сохранены в SQLite (Room)",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }

        bottomNav.selectedItemId = R.id.nav_home
        bottomNav.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_home -> true
                R.id.nav_parent -> {
                    startActivity(Intent(this, ParentInfoActivity::class.java))
                    true
                }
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

    private fun calculateAge(year: Int, monthZeroBased: Int, day: Int): Int {
        val today = Calendar.getInstance()
        var age = today.get(Calendar.YEAR) - year
        val mNow = today.get(Calendar.MONTH)
        val dNow = today.get(Calendar.DAY_OF_MONTH)
        if (mNow < monthZeroBased || (mNow == monthZeroBased && dNow < day)) {
            age--
        }
        return age
    }
}
