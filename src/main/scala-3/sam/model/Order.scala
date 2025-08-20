package sam.model

import java.time.LocalDateTime
import scalikejdbc.*
import sam.util.Database
import sam.util.DateUtil.*
import scala.util.{Try, Success, Failure}

case class Order(
                  id: String,
                  user: User,
                  items: List[CartItem],
                  tableNumber: String,
                  timestamp: LocalDateTime,
                  status: String
                ) extends Database {

  def totalPrice: Double = items.map(_.totalPrice).sum
  def totalCalories: Int = items.map(_.totalCalories).sum
  def totalProtein: Int = items.map(_.totalProtein).sum
  def totalFat: Int = items.map(_.totalFat).sum
  def totalCarbs: Int = items.map(_.totalCarbs).sum
  def estimatedPrepTime: Int = items.length * 5 + 10

  def save(): Try[Int] =
    Try(DB autoCommit { implicit session =>
      // Save order header
      val orderResult = sql"""
      insert into orders (id, userId, tableNumber, totalPrice, totalCalories, totalProtein, totalFat, totalCarbs, status, orderDate)
      values (${id}, ${user.id.getOrElse(0)}, ${tableNumber}, ${totalPrice}, ${totalCalories}, ${totalProtein}, ${totalFat}, ${totalCarbs}, ${status}, ${timestamp.asString})
      """.update.apply()

      // Save order items
      items.foreach { item =>
        sql"""
        insert into order_items (orderId, mealId, quantity, unitPrice, totalPrice)
        values (${id}, ${item.meal.id}, ${item.quantity.value}, ${item.meal.price}, ${item.totalPrice})
        """.update.apply()
      }

      orderResult // Return the result from the order insert
    })
}

object Order extends Database:

  def getTotalOrderCount: Int =
    DB readOnly { implicit session =>
      sql"select count(*) as count from orders".map(_.int("count")).single.apply().getOrElse(0)
    }

  def getUserOrders(userId: Int): List[Order] =
    DB readOnly { implicit session =>
      sql"""
      select o.*, u.name, u.email
      from orders o
      join users u on o.userId = u.id
      where o.userId = ${userId}
      order by o.orderDate desc
      """.map(rs => {
        val orderId = rs.string("id")
        val user = User(Some(userId), rs.string("email"), "", rs.string("name"), 0, 0.0, 0.0, Set.empty, Set.empty, "", LocalDateTime.now(), None)

        // Load order items
        val items = getOrderItems(orderId)

        Order(
          orderId,
          user,
          items,
          rs.string("tableNumber"),
          rs.string("orderDate").parseLocalDateTime,
          rs.string("status")
        )
      }).list.apply()
    }

  private def getOrderItems(orderId: String): List[CartItem] =
    DB readOnly { implicit session =>
      sql"""
      select oi.*, m.*
      from order_items oi
      join meals m on oi.mealId = m.id
      where oi.orderId = ${orderId}
      """.map(rs => {
        val meal = Meal(
          rs.string("id"),
          rs.string("name"),
          rs.double("price"),
          rs.string("description"),
          rs.string("imagePath"),
          rs.int("calories"),
          rs.int("protein"),
          rs.int("fat"),
          rs.int("carbs"),
          rs.string("ingredients").split(",").filter(_.nonEmpty).toList,
          rs.string("tags").split(",").filter(_.nonEmpty).toSet,
          rs.string("allergens").split(",").filter(_.nonEmpty).toSet,
          rs.string("portionSize"),
          rs.boolean("isActive"),
          rs.string("createdDate").parseLocalDateTime,
          rs.string("bmiRecommendation").split(",").filter(_.nonEmpty).toSet
        )
        CartItem(meal, rs.int("quantity"))
      }).list.apply()
    }