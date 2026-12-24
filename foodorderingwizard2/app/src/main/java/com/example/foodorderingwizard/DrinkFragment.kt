package com.example.foodorderingwizard

import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.RadioButton
import android.widget.RadioGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.viewpager2.widget.ViewPager2

class DrinkFragment : Fragment(R.layout.fragment_drink) {
    private val vm: OrderViewModel by activityViewModels()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val rg = view.findViewById<RadioGroup>(R.id.rgDrink)
        val btnDone = view.findViewById<Button>(R.id.btnDrinkDone)

        btnDone.setOnClickListener {
            val selectedId = rg.checkedRadioButtonId
            if (selectedId != -1) {
                val rb = view.findViewById<RadioButton>(selectedId)
                vm.setDrink(rb.text.toString())
            }
            // 自動切換到下一頁 (確認)
            activity?.findViewById<ViewPager2>(R.id.viewPager)?.currentItem = 3
        }
    }
}