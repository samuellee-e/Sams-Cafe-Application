package sam.model

import java.time.LocalDateTime

case class Order(
                  id: String,
                  user: User,
                  items: List[CartItem],
                  tableNumber: String,
                  timestamp: LocalDateTime,
                  status: String
                ) {
  def totalPrice: Double = items.map(_.totalPrice).sum
  def totalCalories: Int = items.map(_.totalCalories).sum
  def totalProtein: Int = items.map(_.totalProtein).sum
  def totalFat: Int = items.map(_.totalFat).sum
  def totalCarbs: Int = items.map(_.totalCarbs).sum
  def estimatedPrepTime: Int = items.length * 5 + 10 // Simple estimation
}
