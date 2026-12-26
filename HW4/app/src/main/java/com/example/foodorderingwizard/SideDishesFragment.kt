package com.example.foodorderingwizard

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.CheckBox
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels

class SideDishesFragment : Fragment() {
    private val vm: OrderViewModel by activityViewModels()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View =
        inflater.inflate(R.layout.fragment_side_dishes, container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val boxes = listOf(
            view.findViewById<CheckBox>(R.id.cbFries) to "Fries",
            view.findViewById<CheckBox>(R.id.cbSalad) to "Salad",
            view.findViewById<CheckBox>(R.id.cbCornCup) to "Corn Cup"
        )
        vm.order.observe(viewLifecycleOwner) { order ->
            boxes.forEach { (cb, name) ->
                val shouldCheck = order.sideDishes.contains(name)
                if (cb.isChecked != shouldCheck) cb.isChecked = shouldCheck
            }
        }
        boxes.forEach { (cb, name) ->
            cb.setOnCheckedChangeListener { _, isChecked -> vm.toggleSideDish(name, isChecked) }
        }
        view.findViewById<Button>(R.id.btnSidesDone).setOnClickListener {
            (activity as? MainActivity)?.moveToNextStep(2)
        }
    }
}
