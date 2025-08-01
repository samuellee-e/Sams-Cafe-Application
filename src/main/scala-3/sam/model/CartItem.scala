package sam.model

import scalafx.beans.property.IntegerProperty

case class CartItem(meal: Meal, initialQuantity: Int) {
  val quantity: IntegerProperty = IntegerProperty(initialQuantity)

  def totalPrice: Double = meal.price * quantity.value
  def totalCalories: Int = meal.calories * quantity.value
  def totalProtein: Int = meal.protein * quantity.value
  def totalFat: Int = meal.fat * quantity.value
  def totalCarbs: Int = meal.carbs * quantity.value
}