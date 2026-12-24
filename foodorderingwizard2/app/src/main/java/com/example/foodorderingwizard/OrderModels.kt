package com.example.foodorderingwizard

data class Order(
    var mainMeal: String? = null,
    val sideDishes: MutableSet<String> = mutableSetOf(),
    var drink: String? = null
) {
    // 檢查主餐、副餐(至少一樣)、飲料是否都已選擇
    fun isComplete(): Boolean {
        return !mainMeal.isNullOrBlank() && sideDishes.isNotEmpty() && !drink.isNullOrBlank()
    }
}