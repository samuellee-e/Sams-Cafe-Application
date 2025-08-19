package sam.model

import scalikejdbc.*
import sam.util.Database
import sam.util.DateUtil.*
import java.time.LocalDateTime

case class NutritionStats(
                           totalOrders: Int,
                           totalCalories: Int,
                           totalProtein: Int,
                           totalFat: Int,
                           totalCarbs: Int,
                           averageCaloriesPerMeal: Double,
                           mostOrderedMeal: String,
                           healthScore: Double
                         )

case class BMIHistory(
                       date: LocalDateTime,
                       bmi: Double,
                       category: String,
                       weight: Double
                     )

object StatsCalculator extends Database:
  def calculateUserNutritionStats(userId: Int): NutritionStats =
    DB readOnly { implicit session =>
      val orders = sql"""
        select totalCalories, totalProtein, totalFat, totalCarbs
        from orders where userId = ${userId}
      """.map(rs => (rs.int("totalCalories"), rs.int("totalProtein"), rs.int("totalFat"), rs.int("totalCarbs"))).list.apply()

      if (orders.isEmpty) {
        NutritionStats(0, 0, 0, 0, 0, 0.0, "N/A", 0.0)
      } else {
        val totalCalories = orders.map(_._1).sum
        val totalProtein = orders.map(_._2).sum
        val totalFat = orders.map(_._3).sum
        val totalCarbs = orders.map(_._4).sum
        val avgCalories = totalCalories.toDouble / orders.length

        // Calculate health score based on balanced nutrition
        val healthScore = calculateHealthScore(avgCalories, totalProtein.toDouble / orders.length,
          totalFat.toDouble / orders.length, totalCarbs.toDouble / orders.length)

        NutritionStats(orders.length, totalCalories, totalProtein, totalFat, totalCarbs, avgCalories, "TBD", healthScore)
      }
    }

  def getUserBMIHistory(userId: Int): List[BMIHistory] =
    DB readOnly { implicit session =>
      sql"""
      select bmi, category, weight, recordDate
      from bmi_records where userId = ${userId}
      order by recordDate desc
      """.map(rs =>
        BMIHistory(
          rs.string("recordDate").parseLocalDateTime,
          rs.double("bmi"),
          rs.string("category"),
          rs.double("weight")
        )
      ).list.apply()
    }

  private def calculateHealthScore(avgCalories: Double, avgProtein: Double, avgFat: Double, avgCarbs: Double): Double =
    // Simple health score calculation (0-100)
    val calorieScore = if (avgCalories >= 1800 && avgCalories <= 2200) 30 else if (avgCalories < 1800) 20 else 15
    val proteinScore = if (avgProtein >= 50 && avgProtein <= 100) 25 else if (avgProtein < 50) 15 else 20
    val fatScore = if (avgFat >= 20 && avgFat <= 40) 20 else if (avgFat < 20) 15 else 10
    val carbScore = if (avgCarbs >= 100 && avgCarbs <= 200) 25 else if (avgCarbs < 100) 20 else 15

    (calorieScore + proteinScore + fatScore + carbScore).toDouble