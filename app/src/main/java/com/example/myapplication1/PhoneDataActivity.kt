package com.example.myapplication1

import android.Manifest
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationManager
import android.os.Bundle
import android.view.ContextMenu
import android.view.MenuItem
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import kotlin.random.Random

class PhoneDataActivity : AppCompatActivity() {

    private lateinit var adapter: PhoneDataAdapter
    private lateinit var rv: RecyclerView
    private val items = mutableListOf<PhoneData>() //изменякемый список

    override fun onCreate(savedInstanceState: Bundle?) {
        ///////
        if (ActivityCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            ActivityCompat.requestPermissions(
                this,
                arrayOf(Manifest.permission.ACCESS_FINE_LOCATION),
                1
            )
        }

        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_phone_data)

        //находим рекуклер и dthnbrfkmyj
        rv = findViewById(R.id.rvPhoneData)
        rv.layoutManager = LinearLayoutManager(this)

        //стартовые 15 записей
        repeat(15) { items.add(generateRandomPhoneData()) }

        adapter = PhoneDataAdapter(items)
        rv.adapter = adapter

        //регистрируем контекстное меню для долгого нажатия
        registerForContextMenu(rv)

        val swipeCallback = object :
            ItemTouchHelper.SimpleCallback(0, ItemTouchHelper.LEFT or ItemTouchHelper.RIGHT) {

            override fun onMove(
                rv: RecyclerView,
                vh: RecyclerView.ViewHolder,
                target: RecyclerView.ViewHolder
            ) = false

            override fun onSwiped(vh: RecyclerView.ViewHolder, direction: Int) {
                val pos = vh.adapterPosition
                items[pos] = generateRandomPhoneData()
                adapter.notifyItemChanged(pos)
            }
        }
        /////
        ItemTouchHelper(swipeCallback).attachToRecyclerView(rv)
    }

    override fun onCreateContextMenu(menu: ContextMenu, v: View, menuInfo: ContextMenu.ContextMenuInfo?) {
        super.onCreateContextMenu(menu, v, menuInfo)
        menuInflater.inflate(R.menu.phone_context_menu, menu)
    }

    override fun onContextItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.menu_add -> {
                items.add(0, generateRandomPhoneData())
                adapter.notifyItemInserted(0)
                true
            }

            R.id.menu_delete -> {
                val pos = adapter.longClickPosition
                if (pos in items.indices) {
                    items.removeAt(pos)
                    adapter.notifyItemRemoved(pos)
                }
                true
            }

            else -> super.onContextItemSelected(item)
        }
    }

    private fun generateRandomPhoneData(): PhoneData {
        return PhoneData(
            id = System.currentTimeMillis(),
            location = generateRandomLocation(),
            battery = Random.nextInt(5, 101),
            screenHours = Random.nextInt(0, 15)
        )
    }

    private fun generateRandomLocation(): String {
        val base = getUserLocation() ?: return "Нет данных"

        val deltaLat = Random.nextDouble(-0.002, 0.002)
        val deltaLon = Random.nextDouble(-0.002, 0.002)

        val newLat = base.latitude + deltaLat
        val newLon = base.longitude + deltaLon

        return "(${String.format("%.5f", newLat)}, ${String.format("%.5f", newLon)})"
    }

    private fun getUserLocation(): Location? {
        //////
        val lm = getSystemService(LOCATION_SERVICE) as LocationManager

        if (ActivityCompat.checkSelfPermission(
                this, Manifest.permission.ACCESS_FINE_LOCATION
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            ActivityCompat.requestPermissions(
                this, arrayOf(Manifest.permission.ACCESS_FINE_LOCATION), 1
            )
            return null
        }

        return lm.getLastKnownLocation(LocationManager.GPS_PROVIDER)
            ?: lm.getLastKnownLocation(LocationManager.NETWORK_PROVIDER)
    }
}
