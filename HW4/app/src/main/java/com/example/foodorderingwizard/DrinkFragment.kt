package com.example.foodorderingwizard

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.RadioGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels

class DrinkFragment : Fragment() {
    private val vm: OrderViewModel by activityViewModels()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View =
        inflater.inflate(R.layout.fragment_drink, container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val radioGroup = view.findViewById<RadioGroup>(R.id.rgDrink)
        val options = mapOf(
            R.id.rbCola to "Cola",
            R.id.rbIcedTea to "Iced Tea",
            R.id.rbWater to "Water"
        )
        vm.order.observe(viewLifecycleOwner) { order ->
            val targetId = options.entries.firstOrNull { it.value == order.drink }?.key
            if (targetId != null && radioGroup.checkedRadioButtonId != targetId) radioGroup.check(targetId)
        }
        radioGroup.setOnCheckedChangeListener { _, checkedId ->
            options[checkedId]?.let { vm.setDrink(it) }
        }
        view.findViewById<Button>(R.id.btnDrinkDone).setOnClickListener {
            (activity as? MainActivity)?.moveToNextStep(3)
        }
    }
}
