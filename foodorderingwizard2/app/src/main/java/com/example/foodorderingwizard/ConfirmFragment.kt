package com.example.foodorderingwizard

import android.app.AlertDialog
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.viewpager2.widget.ViewPager2

class ConfirmFragment : Fragment(R.layout.fragment_confirm) {
    private val vm: OrderViewModel by activityViewModels()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val tvSummary = view.findViewById<TextView>(R.id.tvOrderSummary)
        val btnConfirm = view.findViewById<Button>(R.id.btnConfirm)

        // 觀察訂單變化，即時更新摘要
        vm.order.observe(viewLifecycleOwner) { order ->
            val main = order.mainMeal ?: "Not selected"
            val sides = if (order.sideDishes.isEmpty()) "Not selected" else order.sideDishes.joinToString(", ")
            val drink = order.drink ?: "Not selected"
            tvSummary.text = "Main: $main\nSides: $sides\nDrink: $drink"
        }

        btnConfirm.setOnClickListener {
            val order = vm.order.value
            if (order?.isComplete() != true) {
                Toast.makeText(
                    requireContext(),
                    "Please select a main meal, at least one side dish, and a drink.",
                    Toast.LENGTH_LONG
                ).show()
                return@setOnClickListener
            }

            AlertDialog.Builder(requireContext())
                .setTitle("Submit Order")
                .setMessage(
                    "Main: ${order.mainMeal}\n" +
                            "Sides: ${order.sideDishes.joinToString(", ")}\n" +
                            "Drink: ${order.drink}\n\nSubmit this order?"
                )
                .setPositiveButton("Submit") { d, _ ->
                    d.dismiss()
                    Toast.makeText(requireContext(), "Order submitted!", Toast.LENGTH_SHORT).show()
                    // 提交後跳回主畫面第一頁 (主餐)
                    activity?.findViewById<ViewPager2>(R.id.viewPager)?.currentItem = 0
                }
                .setNegativeButton("Cancel", null)
                .show()
        }
    }
}