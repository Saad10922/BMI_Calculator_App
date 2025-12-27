package com.saad.bmicalculator

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import android.widget.Toast
import com.google.gson.Gson
import androidx.core.content.ContextCompat
import com.google.firebase.crashlytics.buildtools.reloc.com.google.common.reflect.TypeToken
import com.saad.bmicalculator.databinding.ActivityResultBinding

class ResultActivity : AppCompatActivity() {

    private lateinit var binding: ActivityResultBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
//        setContentView(R.layout.activity_result)
//        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.result)) { v, insets ->
//            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
//            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
//            insets
//        }

        binding = ActivityResultBinding.inflate(layoutInflater)

        setContentView(binding.root)
        // Receive data from MainActivity
        val bmiValue = intent.getStringExtra("BMI_VALUE") ?: "0.0"
        val bmiCategory = intent.getStringExtra("BMI_CATEGORY") ?: "Normal"
        val bmiRaw = intent.getDoubleExtra("BMI_RAW", 18.5)

        // Set BMI value and category
        binding.tvBmiValue.text = bmiValue
        binding.tvBmiCategory.text = bmiCategory
        binding.tvBmiCategoryHeader.text = bmiCategory

        // Set category color
        val categoryColor = when (bmiCategory) {
            "Underweight" -> R.color.underweight_color   // Blue
            "Normal" -> R.color.normal_color        // Green
            "Overweight" -> R.color.overweight_color    // Yellow/Orange
            "Obese" -> R.color.obese_color         // Red
            else -> R.color.normal_color
        }
        val color = ContextCompat.getColor(this, categoryColor)
        binding.tvBmiCategory.setTextColor(color)
        binding.tvBmiCategoryHeader.setTextColor(color)

        // Update advice text based on category
        updateAdviceText(bmiCategory)

        // Update progress bar and thumb position
//        updateProgressBar(bmiRaw)

        // Re-Calculate button - goes back to MainActivity
        binding.btnRecalculate.setOnClickListener {
            finish()  // Closes ResultActivity and returns to MainActivity
        }
        binding.btnSave.setOnClickListener {
            saveBmiToHistory(bmiValue, bmiCategory)
            Toast.makeText(this, "BMI Saved to History!", Toast.LENGTH_SHORT).show()
        }

        binding.btnRecalculate.setOnClickListener {
            finish()
        }
    }
    private fun updateAdviceText(category: String) {
        val eatMoreText = binding.tvEatMoreAdvice
        val nutrientText = binding.tvNutrientAdvice

        when (category) {
            "Underweight" -> {
                eatMoreText.text = "Eat More Calories:\n" +
                        "• Consume more high-calorie foods like nuts, avocados, and healthy oils.\n" +
                        "• Increase portion sizes during meals.\n" +
                        "• Add healthy snacks between meals."

                nutrientText.text = "Choose Nutrient-Rich Foods:\n" +
                        "• Focus on foods rich in protein (lean meats, fish, eggs, legumes).\n" +
                        "• Include complex carbohydrates (whole grains, sweet potatoes).\n" +
                        "• Eat plenty of fruits and vegetables for vitamins and minerals."
            }
            "Normal" -> {
                eatMoreText.text = "Maintain Balanced Diet:\n" +
                        "• Continue eating a variety of nutritious foods.\n" +
                        "• Keep portion sizes moderate.\n" +
                        "• Stay active to maintain your healthy weight."

                nutrientText.text = "Keep Up the Great Work:\n" +
                        "• Focus on whole foods: vegetables, fruits, lean proteins, and whole grains.\n" +
                        "• Stay hydrated and get regular exercise.\n" +
                        "• Monitor your weight periodically."
            }
            "Overweight" -> {
                eatMoreText.text = "Reduce Calorie Intake:\n" +
                        "• Choose lower-calorie, nutrient-dense foods.\n" +
                        "• Reduce portion sizes gradually.\n" +
                        "• Limit processed foods and sugary drinks."

                nutrientText.text = "Focus on Healthy Choices:\n" +
                        "• Increase vegetables and fiber-rich foods.\n" +
                        "• Choose lean proteins and whole grains.\n" +
                        "• Incorporate regular physical activity."
            }
            "Obese" -> {
                eatMoreText.text = "Significant Calorie Reduction:\n" +
                        "• Work with a doctor or nutritionist for a safe plan.\n" +
                        "• Focus on sustainable portion control.\n" +
                        "• Avoid crash diets."

                nutrientText.text = "Prioritize Health:\n" +
                        "• Emphasize vegetables, lean proteins, and whole foods.\n" +
                        "• Consider professional guidance for weight management.\n" +
                        "• Combine diet with regular exercise."
            }
        }
    }

    private fun updateProgressBar(bmi: Double) {
        val maxBmi = 40.0
        val progress = ((bmi.coerceAtMost(maxBmi) - 10) / (maxBmi - 10)).coerceIn(0.0, 1.0)

        binding.progressBackground.viewTreeObserver.addOnGlobalLayoutListener(object :
            android.view.ViewTreeObserver.OnGlobalLayoutListener {
            override fun onGlobalLayout() {
                binding.progressBackground.viewTreeObserver.removeOnGlobalLayoutListener(this)
                val parentWidth = binding.progressBackground.width
                if (parentWidth > 0) {
                    val fillWidth = (parentWidth * progress).toInt()

                    // Update fill
                    binding.progressFill.layoutParams.width = fillWidth
                    binding.progressFill.requestLayout()

                    // Update thumb position
//                    val thumbWidth = binding.thumbIndicator.width
//                    binding.thumbIndicator.translationX = (fillWidth - thumbWidth / 2).toFloat()
                }
            }
        })
    }
    private fun saveBmiToHistory(bmi: String, category: String) {
        val sharedPref = getSharedPreferences("bmi_history", MODE_PRIVATE)
        val editor = sharedPref.edit()
        val gson = Gson()

        // Get existing list or empty
        val json = sharedPref.getString("history_list", null)
        val type = object : TypeToken<MutableList<BmiRecord>>() {}.type
        val historyList: MutableList<BmiRecord> = if (json == null) {
            mutableListOf()
        } else {
            gson.fromJson(json, type)
        }

        // Add new record
        historyList.add(BmiRecord(bmi, category))

        // Save back
        editor.putString("history_list", gson.toJson(historyList))
        editor.apply()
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