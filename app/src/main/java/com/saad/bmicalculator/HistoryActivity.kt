package com.saad.bmicalculator

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.firebase.crashlytics.buildtools.reloc.com.google.common.reflect.TypeToken
import com.google.gson.Gson
import com.saad.bmicalculator.databinding.ActivityHistoryBinding

class HistoryActivity : AppCompatActivity() {
    private lateinit var binding: ActivityHistoryBinding
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
//        setContentView(R.layout.activity_history)
//        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
//            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
//            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
//            insets
//        }
        binding = ActivityHistoryBinding.inflate(layoutInflater)
        setContentView(binding.root)

        loadHistory()
    }
    override fun onResume() {
        super.onResume()
        loadHistory()  // Refresh when coming back
    }

    private fun loadHistory() {
        val sharedPref = getSharedPreferences("bmi_history", MODE_PRIVATE)
        val json = sharedPref.getString("history_list", null)
        val gson = Gson()

        if (json == null || json.isEmpty()) {
            binding.tvEmpty.visibility = android.view.View.VISIBLE
            binding.historyContainer.removeAllViews()
            return
        }

        binding.tvEmpty.visibility = android.view.View.GONE

        val type = object : TypeToken<List<BmiRecord>>() {}.type
        val historyList: List<BmiRecord> = gson.fromJson(json, type)

        binding.historyContainer.removeAllViews()

        // Add in reverse order (newest first)
        historyList.reversed().forEach { record ->
            val itemView = layoutInflater.inflate(R.layout.item_bmi_history, binding.historyContainer, false)

            itemView.findViewById<TextView>(R.id.tv_bmi_value).text = record.bmi
            itemView.findViewById<TextView>(R.id.tv_category).apply {
                text = record.category
                setTextColor(when (record.category) {
                    "Underweight" -> 0xFF8AB4F8.toInt()
                    "Normal" -> 0xFF34D399.toInt()
                    "Overweight" -> 0xFFFBBF24.toInt()
                    "Obese" -> 0xFFF87171.toInt()
                    else -> 0xFFFFFFFF.toInt()
                })
            }
            itemView.findViewById<TextView>(R.id.tv_date).text = record.date

            binding.historyContainer.addView(itemView)
        }
    }override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.menu_main, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.action_history -> {
                startActivity(Intent(this, HistoryActivity::class.java))
                true
            }
            R.id.action_rate_us -> {
                openPlayStore()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }private fun openPlayStore() {
        val packageName = "com.saad.bmicalculator"  // CHANGE THIS TO YOUR ACTUAL PACKAGE NAME IF DIFFERENT

        val rateIntent = Intent(Intent.ACTION_VIEW).apply {
            data = Uri.parse("market://details?id=$packageName")
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_NO_HISTORY)
        }

        try {
            startActivity(rateIntent)
        } catch (e: ActivityNotFoundException) {
            // If Play Store app not installed, open in browser
            val webIntent = Intent(Intent.ACTION_VIEW).apply {
                data = Uri.parse("https://play.google.com/store/apps/details?id=$packageName")
            }
            startActivity(webIntent)
        }
    }
}