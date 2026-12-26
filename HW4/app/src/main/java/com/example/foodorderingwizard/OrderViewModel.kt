package com.example.foodorderingwizard

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel

class OrderViewModel : ViewModel() {
    private val _order = MutableLiveData(Order())
    val order: LiveData<Order> = _order

    private val _submittedOrder = MutableLiveData<Order?>(null)
    val submittedOrder: LiveData<Order?> = _submittedOrder

    fun setMainMeal(meal: String) {
        _order.value = (_order.value ?: Order()).copy(mainMeal = meal)
    }

    fun toggleSideDish(side: String, isChecked: Boolean) {
        val current = _order.value ?: Order()
        val updatedSides = current.sideDishes.toMutableSet().apply {
            if (isChecked) add(side) else remove(side)
        }
        _order.value = current.copy(sideDishes = updatedSides)
    }

    fun setDrink(drink: String) {
        _order.value = (_order.value ?: Order()).copy(drink = drink)
    }

    fun submitOrder() {
        val current = _order.value ?: return
        if (current.isComplete()) {
            _submittedOrder.value = current
        }
    }
}
