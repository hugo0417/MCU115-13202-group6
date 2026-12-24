package com.example.foodorderingwizard

import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.CheckBox
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.viewpager2.widget.ViewPager2

class SideDishesFragment : Fragment(R.layout.fragment_side_dishes) {
    private val vm: OrderViewModel by activityViewModels()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val cbFries = view.findViewById<CheckBox>(R.id.cbFries)
        val cbSalad = view.findViewById<CheckBox>(R.id.cbSalad)
        val cbCornCup = view.findViewById<CheckBox>(R.id.cbCornCup)
        val btnDone = view.findViewById<Button>(R.id.btnSideDone)

        btnDone.setOnClickListener {
            val selected = mutableSetOf<String>()
            if (cbFries.isChecked) selected.add(cbFries.text.toString())
            if (cbSalad.isChecked) selected.add(cbSalad.text.toString())
            if (cbCornCup.isChecked) selected.add(cbCornCup.text.toString())

            vm.setSideDishes(selected)
            // 自動切換到下一頁 (飲料)
            activity?.findViewById<ViewPager2>(R.id.viewPager)?.currentItem = 2
        }
    }
}