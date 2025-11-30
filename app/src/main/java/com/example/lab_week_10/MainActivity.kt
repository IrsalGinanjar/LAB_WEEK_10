package com.example.lab_week_10

import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.lifecycle.ViewModelProvider
import com.example.lab_week_10.database.Total
import com.example.lab_week_10.database.TotalDatabase
import com.example.lab_week_10.viewmodels.TotalViewModel
import java.util.Date
import kotlinx.coroutines.*
import java.text.SimpleDateFormat
import java.util.Locale

class MainActivity : AppCompatActivity() {
    private lateinit var db: TotalDatabase
    private val viewModel by lazy {
        ViewModelProvider(this)[TotalViewModel::class.java]
    }

    private val coroutineScope = CoroutineScope(Dispatchers.Main)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        db = TotalDatabase.getInstance(this)
        initializeValueFromDatabase()
        prepareViewModel()

        // Tampilkan popup timestamp saat app mulai
        showLastUpdatedToast()
    }

    private fun initializeValueFromDatabase() {
        coroutineScope.launch {
            try {
                val totalData = withContext(Dispatchers.IO) {
                    db.totalDao().getTotal()
                }

                if (totalData == null) {
                    // Insert data baru jika tidak ada
                    val currentDate = getCurrentDateTime()
                    val newTotal = Total(id = 1, value = 0, lastUpdated = currentDate)
                    withContext(Dispatchers.IO) {
                        db.totalDao().insert(newTotal)
                    }
                    viewModel.setTotal(0)
                    viewModel.setLastUpdated(currentDate)
                } else {
                    // Gunakan data yang sudah ada
                    viewModel.setTotal(totalData.value)
                    viewModel.setLastUpdated(totalData.lastUpdated)
                }
            } catch (e: Exception) {
                // Handle error
                val currentDate = getCurrentDateTime()
                viewModel.setTotal(0)
                viewModel.setLastUpdated(currentDate)
                Toast.makeText(this@MainActivity, "Database initialized with default values", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun prepareViewModel() {
        viewModel.totalValue.observe(this) { total ->
            updateText(total ?: 0)
        }

        findViewById<Button>(R.id.button_increment).setOnClickListener {
            viewModel.incrementTotal()

            // Update timestamp setiap kali tombol ditekan
            val currentDate = getCurrentDateTime()
            viewModel.setLastUpdated(currentDate)

            // Simpan ke database
            coroutineScope.launch {
                withContext(Dispatchers.IO) {
                    db.totalDao().update(
                        Total(
                            id = 1,
                            value = viewModel.getCurrentTotal(),
                            lastUpdated = currentDate
                        )
                    )
                }
            }

            // Tampilkan popup dengan timestamp baru
            showUpdateToast(currentDate)
        }
    }

    private fun updateText(total: Int) {
        findViewById<TextView>(R.id.text_total).text = getString(R.string.text_total, total)
    }

    private fun getCurrentDateTime(): String {
        val dateFormat = SimpleDateFormat("EEE, d MMM yyyy HH:mm:ss", Locale.getDefault())
        return dateFormat.format(Date())
    }

    private fun showLastUpdatedToast() {
        viewModel.lastUpdated.value?.let { date ->
            if (date.isNotEmpty()) {
                Toast.makeText(this, "Last updated: $date", Toast.LENGTH_LONG).show()
            }
        }
    }

    private fun showUpdateToast(timestamp: String) {
        val message = "Updated at: $timestamp"
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }

    override fun onStart() {
        super.onStart()
        // Tampilkan popup timestamp setiap kali activity dimulai
        showLastUpdatedToast()
    }

    override fun onPause() {
        super.onPause()
        // Backup data saat pause
        viewModel.totalValue.value?.let { currentTotal ->
            val currentDate = getCurrentDateTime()
            coroutineScope.launch {
                withContext(Dispatchers.IO) {
                    db.totalDao().update(
                        Total(
                            id = 1,
                            value = currentTotal,
                            lastUpdated = currentDate
                        )
                    )
                }
            }
            viewModel.setLastUpdated(currentDate)
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        coroutineScope.cancel()
    }
}