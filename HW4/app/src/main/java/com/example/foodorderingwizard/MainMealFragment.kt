package com.example.foodorderingwizard

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.RadioGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels

class MainMealFragment : Fragment() {
    private val vm: OrderViewModel by activityViewModels()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View =
        inflater.inflate(R.layout.fragment_main_meal, container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val radioGroup = view.findViewById<RadioGroup>(R.id.rgMainMeal)
        val options = mapOf(
            R.id.rbBurger to "Burger",
            R.id.rbFriedChicken to "Fried Chicken",
            R.id.rbNuggets to "Chicken Nuggets"
        )
        vm.order.observe(viewLifecycleOwner) { order ->
            val targetId = options.entries.firstOrNull { it.value == order.mainMeal }?.key
            if (targetId != null && radioGroup.checkedRadioButtonId != targetId) radioGroup.check(targetId)
        }
        radioGroup.setOnCheckedChangeListener { _, checkedId ->
            options[checkedId]?.let { vm.setMainMeal(it) }
        }
        view.findViewById<Button>(R.id.btnMainDone).setOnClickListener {
            (activity as? MainActivity)?.moveToNextStep(1)
        }
    }
}
