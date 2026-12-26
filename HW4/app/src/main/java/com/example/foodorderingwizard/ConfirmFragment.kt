package com.example.foodorderingwizard

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels

class ConfirmFragment : Fragment() {
    private val vm: OrderViewModel by activityViewModels()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View =
        inflater.inflate(R.layout.fragment_confirm, container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val tvSummary = view.findViewById<TextView>(R.id.tvConfirmSummary)
        vm.order.observe(viewLifecycleOwner) { tvSummary.text = it.toSummaryText() }

        view.findViewById<Button>(R.id.btnConfirm).setOnClickListener {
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
                .setPositiveButton("Submit") { dialog, _ ->
                    vm.submitOrder()
                    dialog.dismiss()
                    Toast.makeText(requireContext(), "Order submitted!", Toast.LENGTH_SHORT).show()
                    (activity as? MainActivity)?.returnToMainSummary()
                }
                .setNegativeButton("Cancel", null)
                .show()
        }
    }
}
