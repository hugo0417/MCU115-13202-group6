package com.example.foodorderingwizard

data class Order(
    val mainMeal: String? = null,
    val sideDishes: Set<String> = emptySet(),
    val drink: String? = null
) {
    fun isComplete(): Boolean =
        !mainMeal.isNullOrBlank() && sideDishes.isNotEmpty() && !drink.isNullOrBlank()

    fun toSummaryText(): String {
        val mainText = mainMeal ?: "Not selected"
        val sidesText = if (sideDishes.isEmpty()) "None" else sideDishes.joinToString(", ")
        val drinkText = drink ?: "Not selected"
        return "Main: $mainText\nSides: $sidesText\nDrink: $drinkText"
    }
}
