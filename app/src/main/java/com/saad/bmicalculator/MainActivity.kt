package com.saad.bmicalculator

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.widget.addTextChangedListener
import com.google.android.material.slider.Slider
import com.saad.bmicalculator.databinding.ActivityMainBinding
import kotlin.math.pow

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private var isMaleSelected = true  // Default: Male selected
    private var currentHeight = 191  // Default height in cm
    private var currentWeight = 65   // Default weight in kg
    private var currentAge = 27

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
//        setContentView(R.layout.activity_main)
//        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
//            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
//            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
//            insets
//        }
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setupGenderSelection()
        setupHeightSlider()
        setupWeightButtons()
        setupAgeButtons()
        setupCalculateButton()
    }
    private fun setupGenderSelection() {
        binding.cardMale.setOnClickListener {
            if (!isMaleSelected) {
                selectMale()
            }
        }

        binding.cardFemale.setOnClickListener {
            if (isMaleSelected) {
                selectFemale()
            }
        }

        // Initial state: Male selected
        selectMale()
    }
    private fun selectMale() {
        isMaleSelected = true

        // Male card: highlighted
        binding.cardMale.apply {
            strokeWidth = 3
            strokeColor = ContextCompat.getColor(this@MainActivity, com.google.android.material.R.color.material_dynamic_primary60) // or #8AB4F8
        }

        // Female card: normal
        binding.cardFemale.apply {
            strokeWidth = 0
        }

        // Update text colors
        binding.tvMale.setTextColor(ContextCompat.getColor(this, android.R.color.white))
        binding.tvFemale.setTextColor(ContextCompat.getColor(this, android.R.color.darker_gray))
    }

    private fun selectFemale() {
        isMaleSelected = false

        // Female card: highlighted
        binding.cardFemale.apply {
            strokeWidth = 3
            strokeColor = ContextCompat.getColor(this@MainActivity, com.google.android.material.R.color.material_dynamic_primary60)
        }

        // Male card: normal
        binding.cardMale.apply {
            strokeWidth = 0
        }

        // Update text colors
        binding.tvFemale.setTextColor(ContextCompat.getColor(this, android.R.color.white))
        binding.tvMale.setTextColor(ContextCompat.getColor(this, android.R.color.darker_gray))
    }
    private fun setupHeightSlider() {

        // Slider → EditText
        binding.sliderHeight.addOnChangeListener { _, value, fromUser ->
            if (fromUser) {
                currentHeight = value.toInt()
                binding.etHeight.setText(currentHeight.toString())
            }
        }

        // EditText → Slider
        binding.etHeight.addTextChangedListener {
            val height = it.toString().toIntOrNull()
            if (height != null && height in 100..250) {
                currentHeight = height
                binding.sliderHeight.value = height.toFloat()
            }
        }
    }

    private fun setupWeightButtons() {

        binding.btnWeightMinus.setOnClickListener {
            val weight = binding.etWeight.text.toString().toIntOrNull() ?: currentWeight
            if (weight > 30) {
                currentWeight = weight - 1
                binding.etWeight.setText(currentWeight.toString())
            }
        }

        binding.btnWeightPlus.setOnClickListener {
            val weight = binding.etWeight.text.toString().toIntOrNull() ?: currentWeight
            if (weight < 200) {
                currentWeight = weight + 1
                binding.etWeight.setText(currentWeight.toString())
            }
        }

        binding.etWeight.addTextChangedListener {
            val value = it.toString().toIntOrNull()
            if (value != null && value in 30..200) {
                currentWeight = value
            }
        }
    }

    private fun setupAgeButtons() {

        binding.btnAgeMinus.setOnClickListener {
            val age = binding.etAge.text.toString().toIntOrNull() ?: currentAge
            if (age > 10) {
                currentAge = age - 1
                binding.etAge.setText(currentAge.toString())
            }
        }

        binding.btnAgePlus.setOnClickListener {
            val age = binding.etAge.text.toString().toIntOrNull() ?: currentAge
            if (age < 120) {
                currentAge = age + 1
                binding.etAge.setText(currentAge.toString())
            }
        }

        binding.etAge.addTextChangedListener {
            val value = it.toString().toIntOrNull()
            if (value != null && value in 10..120) {
                currentAge = value
            }
        }
    }

    private fun setupCalculateButton() {
        binding.btnCalculate.setOnClickListener {
            val bmi = calculateBMI(currentHeight, currentWeight)
            val bmiCategory = getBMICategory(bmi)
            val bmiFormatted = String.format("%.1f", bmi)

            val intent = Intent(this, ResultActivity::class.java).apply {
                putExtra("BMI_VALUE", bmiFormatted)
                putExtra("BMI_CATEGORY", bmiCategory)
                putExtra("BMI_RAW", bmi)  // For progress bar positioning
            }
            startActivity(intent)
        }
    }

    private fun calculateBMI(heightCm: Int, weightKg: Int): Double {
        val heightInMeters = heightCm / 100.0
        return weightKg / (heightInMeters.pow(2))
    }

    private fun getBMICategory(bmi: Double): String {
        return when {
            bmi < 18.5 -> "Underweight"
            bmi < 25 -> "Normal"
            bmi < 30 -> "Overweight"
            else -> "Obese"
        }
    }
    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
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
    }

    private fun openPlayStore() {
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