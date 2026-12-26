package com.example.foodorderingwizard

import android.os.Bundle
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.viewpager2.widget.ViewPager2
import com.google.android.material.tabs.TabLayout
import com.google.android.material.tabs.TabLayoutMediator

class MainActivity : AppCompatActivity() {
    private val vm: OrderViewModel by viewModels()
    private lateinit var homeLayout: LinearLayout
    private lateinit var wizardLayout: LinearLayout
    private lateinit var tvCurrentSelection: TextView
    private lateinit var viewPager: ViewPager2

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        homeLayout = findViewById(R.id.homeLayout)
        wizardLayout = findViewById(R.id.wizardLayout)
        tvCurrentSelection = findViewById(R.id.tvCurrentSelection)
        viewPager = findViewById(R.id.viewPager)

        val tabLayout = findViewById<TabLayout>(R.id.tabLayout)
        viewPager.adapter = WizardPagerAdapter(this)
        val titles = listOf("主餐", "副餐", "飲料", "確認")
        TabLayoutMediator(tabLayout, viewPager) { tab, position -> tab.text = titles[position] }.attach()

        findViewById<Button>(R.id.btnStartMain).setOnClickListener { openWizard(0) }
        findViewById<Button>(R.id.btnStartSides).setOnClickListener { openWizard(1) }
        findViewById<Button>(R.id.btnStartDrink).setOnClickListener { openWizard(2) }
        findViewById<Button>(R.id.btnBackHome).setOnClickListener { returnToMainSummary() }

        vm.submittedOrder.observe(this) { submitted ->
            tvCurrentSelection.text = submitted?.toSummaryText() ?: "Your order summary will appear here."
        }
    }

    private fun openWizard(stepIndex: Int) {
        homeLayout.visibility = LinearLayout.GONE
        wizardLayout.visibility = LinearLayout.VISIBLE
        viewPager.currentItem = stepIndex
    }

    fun moveToNextStep(stepIndex: Int) { viewPager.currentItem = stepIndex }

    fun returnToMainSummary() {
        wizardLayout.visibility = LinearLayout.GONE
        homeLayout.visibility = LinearLayout.VISIBLE
    }
}
