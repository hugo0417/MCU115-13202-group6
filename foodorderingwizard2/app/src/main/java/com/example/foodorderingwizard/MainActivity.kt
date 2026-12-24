package com.example.foodorderingwizard

import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.viewpager2.widget.ViewPager2

class MainActivity : AppCompatActivity() {
    private val vm: OrderViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val viewPager = findViewById<ViewPager2>(R.id.viewPager)
        viewPager.adapter = WizardPagerAdapter(this)

        val btnMainMeal = findViewById<Button>(R.id.btnMainMeal)
        val btnSideDishes = findViewById<Button>(R.id.btnSideDishes)
        val btnDrink = findViewById<Button>(R.id.btnDrink)
        val tvCurrentSelection = findViewById<TextView>(R.id.tvCurrentSelection)

        btnMainMeal.setOnClickListener { viewPager.currentItem = 0 }
        btnSideDishes.setOnClickListener { viewPager.currentItem = 1 }
        btnDrink.setOnClickListener { viewPager.currentItem = 2 }

        // 觀察訂單變化，隨時更新上方 Current Selection
        vm.order.observe(this) { order ->
            val main = order.mainMeal ?: "None"
            val sides = if (order.sideDishes.isEmpty()) "None" else order.sideDishes.joinToString(", ")
            val drink = order.drink ?: "None"
            tvCurrentSelection.text = "Current Selection:\nMain: $main\nSides: $sides\nDrink: $drink"
        }
    }
}