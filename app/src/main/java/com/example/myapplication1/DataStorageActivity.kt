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
import jxl.Workbook
import jxl.write.Label
import jxl.write.WritableWorkbook
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.ObjectInputStream
import java.io.ObjectOutputStream

class DataStorageActivity : AppCompatActivity() {

    private val PARENT_BIN_FILE = "parent_data.bin"
    private val CHILDREN_CSV_FILE = "parent_csv_data.csv"
    private val PHONE_XLS_FILE = "child_data.xls"

    //инициализируем, но говорим, что не нулл
    private lateinit var db: AppDatabase
    private lateinit var dao: ParentChildDao

    @SuppressLint("SetTextI18n")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_data_storage)

        db = AppDatabase.getInstance(this)
        dao = db.parentChildDao()

        //менюшка
        val bottomNav = findViewById<BottomNavigationView>(R.id.bottomNav)
        bottomNav.selectedItemId = R.id.nav_storage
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
                R.id.nav_child -> {
                    startActivity(Intent(this, ChildInfoActivity::class.java))
                    true
                }
                R.id.nav_storage -> true
                else -> false
            }
        }

        //кнопочки ии статус
        val btnSaveParentBin = findViewById<Button>(R.id.btnSaveParentBin)
        val btnLoadParentBin = findViewById<Button>(R.id.btnLoadParentBin)
        val btnDeleteParentBin = findViewById<Button>(R.id.btnDeleteParentBin)
        val tvParentBinInfo = findViewById<TextView>(R.id.tvParentBinInfo)

        val btnSaveChildrenCsv = findViewById<Button>(R.id.btnSaveChildrenCsv)
        val btnLoadChildrenCsv = findViewById<Button>(R.id.btnLoadChildrenCsv)
        val btnDeleteChildrenCsv = findViewById<Button>(R.id.btnDeleteChildrenCsv)
        val tvChildrenCsvInfo = findViewById<TextView>(R.id.tvChildrenCsvInfo)

        val btnSavePhoneXls = findViewById<Button>(R.id.btnSavePhoneXls)
        val btnLoadPhoneXls = findViewById<Button>(R.id.btnLoadPhoneXls)
        val btnDeletePhoneXls = findViewById<Button>(R.id.btnDeletePhoneXls)
        val tvPhoneXlsInfo = findViewById<TextView>(R.id.tvPhoneXlsInfo)

        btnSaveParentBin.setOnClickListener {
            //закрываем экран прекращаем работу
            lifecycleScope.launch {
                //из-за работы с данными, не в юай делаем, а в фон идём
                val parent = withContext(Dispatchers.IO) { dao.getParentById(1) }
                if (parent == null) {
                    Toast.makeText(this@DataStorageActivity, "В базе нет данных родителя", Toast.LENGTH_SHORT).show()
                    return@launch
                }

                //упаковываем данные в перентдата, чтобы этот объект можно было преобразовать в байты
                val parentData = ParentData(parent.name, parent.login, parent.password)

                try {
                    withContext(Dispatchers.IO) {
                        //поток офаем после выполнения
                        ObjectOutputStream(openFileOutput(PARENT_BIN_FILE, MODE_PRIVATE)).use { oos ->
                            oos.writeObject(parentData)
                        }
                    }
                    Toast.makeText(this@DataStorageActivity, "Родитель сохранён в BIN", Toast.LENGTH_SHORT).show()
                    tvParentBinInfo.text = "Родитель записан в файл BIN"
                } catch (e: Exception) {
                    e.printStackTrace()
                    tvParentBinInfo.text = "Ошибка записи BIN"
                }
            }
        }

        btnLoadParentBin.setOnClickListener {
            lifecycleScope.launch {
                try {
                    val file = getFileStreamPath(PARENT_BIN_FILE)
                    if (!file.exists()) {
                        tvParentBinInfo.text = "Файл BIN не найден"
                        return@launch
                    }

                    val parentData: ParentData = withContext(Dispatchers.IO) {
                        ObjectInputStream(openFileInput(PARENT_BIN_FILE)).use { ois ->
                            ois.readObject() as ParentData
                        }
                    }

                    withContext(Dispatchers.IO) {

                        dao.upsertParent(
                            ParentEntity(
                                id = 1,
                                name = parentData.name,
                                login = parentData.login,
                                password = parentData.password
                            )
                        )
                    }

                    tvParentBinInfo.text = """
                        Данные родителя загружены в SQLite:
                        Имя: ${parentData.name}
                        Логин: ${parentData.login}
                        Пароль: ${parentData.password}
                    """.trimIndent()

                    Toast.makeText(this@DataStorageActivity, "Родитель загружен из BIN в SQLite", Toast.LENGTH_SHORT).show()
                } catch (e: Exception) {
                    e.printStackTrace()
                    tvParentBinInfo.text = "Ошибка чтения BIN"
                }
            }
        }

        btnDeleteParentBin.setOnClickListener {
            val file = getFileStreamPath(PARENT_BIN_FILE)
            if (file.exists() && file.delete()) {
                tvParentBinInfo.text = "Файл BIN удалён"
                Toast.makeText(this, "BIN удалён", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(this, "BIN не найден", Toast.LENGTH_SHORT).show()
            }
        }

        btnSaveChildrenCsv.setOnClickListener {
            lifecycleScope.launch {
                val parent = withContext(Dispatchers.IO) { dao.getParentById(1) }
                if (parent == null) {
                    Toast.makeText(this@DataStorageActivity, "В базе нет данных родителя", Toast.LENGTH_SHORT).show()
                    return@launch
                }
                //собираем строку по частям
                val csv = buildString {
                    append("name;login;password\n")
                    append(parent.name).append(";")
                        .append(parent.login).append(";")
                        .append(parent.password).append("\n")
                }

                try {
                    withContext(Dispatchers.IO) {
                        openFileOutput(CHILDREN_CSV_FILE, MODE_PRIVATE).use { fos ->
                            fos.write(csv.toByteArray(Charsets.UTF_8))
                        }
                    }
                    Toast.makeText(this@DataStorageActivity, "Родитель сохранён в CSV", Toast.LENGTH_SHORT).show()
                    tvChildrenCsvInfo.text = "Данные родителя записаны в CSV"
                } catch (e: Exception) {
                    e.printStackTrace()
                    tvChildrenCsvInfo.text = "Ошибка записи CSV"
                }
            }
        }

        btnLoadChildrenCsv.setOnClickListener {
            lifecycleScope.launch {
                try {
                    val file = getFileStreamPath(CHILDREN_CSV_FILE)
                    if (!file.exists()) {
                        tvChildrenCsvInfo.text = "CSV файл не найден"
                        return@launch
                    }

                    val text = withContext(Dispatchers.IO) { file.readText(Charsets.UTF_8) }

                    //разюиваем строку на две
                    val lines = text.lines().filter { it.isNotBlank() }
                    if (lines.size < 2) {
                        tvChildrenCsvInfo.text = "CSV пустой или повреждён"
                        return@launch
                    }

                    //а эту строку уже на три
                    val dataLine = lines[1]
                    val parts = dataLine.split(";")
                    if (parts.size < 3) {
                        tvChildrenCsvInfo.text = "Неверный формат CSV"
                        return@launch
                    }

                    val parentName = parts[0]
                    val login = parts[1]
                    val password = parts[2]

                    withContext(Dispatchers.IO) {

                        dao.upsertParent(
                            ParentEntity(
                                id = 1,
                                name = parentName,
                                login = login,
                                password = password
                            )
                        )
                    }

                    tvChildrenCsvInfo.text = """
                        Родитель загружен из CSV в SQLite:
                        Имя: $parentName
                        Логин: $login
                        Пароль: $password
                    """.trimIndent()

                    Toast.makeText(this@DataStorageActivity, "Родитель загружен из CSV в SQLite", Toast.LENGTH_SHORT).show()
                } catch (e: Exception) {
                    e.printStackTrace()
                    tvChildrenCsvInfo.text = "Ошибка чтения CSV"
                }
            }
        }

        btnDeleteChildrenCsv.setOnClickListener {
            val file = getFileStreamPath(CHILDREN_CSV_FILE)
            if (file.exists() && file.delete()) {
                tvChildrenCsvInfo.text = "CSV удалён"
                Toast.makeText(this, "CSV удалён", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(this, "CSV не найден", Toast.LENGTH_SHORT).show()
            }
        }

        btnSavePhoneXls.setOnClickListener {
            lifecycleScope.launch {
                val child = withContext(Dispatchers.IO) { dao.getChildByParent(1) }
                if (child == null) {
                    Toast.makeText(this@DataStorageActivity, "В базе нет данных ребёнка", Toast.LENGTH_SHORT).show()
                    return@launch
                }

                try {
                    withContext(Dispatchers.IO) {
                        //filesDir росто папка, потому что библиотека просит объект файл
                        val xlsFile = File(filesDir, PHONE_XLS_FILE)
                        val workbook: WritableWorkbook = Workbook.createWorkbook(xlsFile)
                        val sheet = workbook.createSheet("ChildData", 0)

                        sheet.addCell(Label(0, 0, "Name"))
                        sheet.addCell(Label(1, 0, "BirthDate"))
                        sheet.addCell(Label(2, 0, "AgeText"))

                        sheet.addCell(Label(0, 1, child.name))
                        sheet.addCell(Label(1, 1, child.dob))
                        sheet.addCell(Label(2, 1, child.ageText))

                        workbook.write()
                        workbook.close()
                    }

                    Toast.makeText(this@DataStorageActivity, "Ребёнок сохранён в XLS", Toast.LENGTH_SHORT).show()
                    tvPhoneXlsInfo.text = "Данные ребёнка записаны в XLS"
                } catch (e: Exception) {
                    e.printStackTrace()
                    tvPhoneXlsInfo.text = "Ошибка записи XLS"
                }
            }
        }

        btnLoadPhoneXls.setOnClickListener {
            lifecycleScope.launch {
                try {
                    val xlsFile = File(filesDir, PHONE_XLS_FILE)
                    if (!xlsFile.exists()) {
                        tvPhoneXlsInfo.text = "XLS файл не найден"
                        return@launch
                    }

                    val data = withContext(Dispatchers.IO) {
                        val workbook = Workbook.getWorkbook(xlsFile)
                        val sheet = workbook.getSheet(0)

                        if (sheet.rows < 2) {
                            workbook.close()
                            return@withContext null
                        }

                        val childName = sheet.getCell(0, 1).contents
                        val dob = sheet.getCell(1, 1).contents
                        val ageText = sheet.getCell(2, 1).contents

                        workbook.close()
                        //пакет из трёх значений
                        Triple(childName, dob, ageText)
                    }

                    if (data == null) {
                        tvPhoneXlsInfo.text = "В XLS нет данных ребёнка"
                        return@launch
                    }

                    //распаковываем трипл
                    val (childName, dob, ageText) = data

                    withContext(Dispatchers.IO) {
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

                    tvPhoneXlsInfo.text = """
                        Ребёнок загружен из XLS в SQLite:
                        Имя: $childName
                        Дата рождения: $dob
                        $ageText
                    """.trimIndent()

                    Toast.makeText(this@DataStorageActivity, "Ребёнок загружен из XLS в SQLite", Toast.LENGTH_SHORT).show()
                } catch (e: Exception) {
                    e.printStackTrace()
                    tvPhoneXlsInfo.text = "Ошибка чтения XLS"
                }
            }
        }

        btnDeletePhoneXls.setOnClickListener {
            val xlsFile = File(filesDir, PHONE_XLS_FILE)
            if (xlsFile.exists() && xlsFile.delete()) {
                tvPhoneXlsInfo.text = "XLS удалён"
                Toast.makeText(this, "XLS удалён", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(this, "XLS не найден", Toast.LENGTH_SHORT).show()
            }
        }
    }
}
