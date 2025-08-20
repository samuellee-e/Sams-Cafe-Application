package sam.model

import scalafx.beans.property.{StringProperty, DoubleProperty, IntegerProperty, BooleanProperty}
import scalikejdbc.*
import sam.util.Database
import sam.util.DateUtil.*
import scala.util.{Try, Success, Failure}
import java.time.LocalDateTime

case class Meal(
                 id: String,
                 name: String,
                 price: Double,
                 description: String,
                 imagePath: String,
                 calories: Int,
                 protein: Int,
                 fat: Int,
                 carbs: Int,
                 ingredients: List[String],
                 tags: Set[String],
                 allergens: Set[String],
                 portionSize: String,
                 isActive: Boolean = true,
                 createdDate: LocalDateTime = LocalDateTime.now(),
                 bmiRecommendation: Set[String] = Set("all")
               ) extends Database:

  val nameProperty: StringProperty = StringProperty(name)
  val priceProperty: DoubleProperty = DoubleProperty(price)
  val descriptionProperty: StringProperty = StringProperty(description)
  val caloriesProperty: IntegerProperty = IntegerProperty(calories)
  val proteinProperty: IntegerProperty = IntegerProperty(protein)
  val fatProperty: IntegerProperty = IntegerProperty(fat)
  val carbsProperty: IntegerProperty = IntegerProperty(carbs)
  val isActiveProperty: BooleanProperty = BooleanProperty(isActive)

  def hasTag(tag: String): Boolean = tags.contains(tag)

  def hasAllergen(allergen: String): Boolean = allergens.contains(allergen)

  def matchesCalorieRange(min: Int, max: Int): Boolean = calories >= min && calories <= max

  def isRecommendedForBMI(bmiCategory: String): Boolean =
    bmiRecommendation.contains("all") || bmiRecommendation.contains(bmiCategory)

  def save(): Try[Int] = {
    Try {
      DB autoCommit { implicit session =>
        // Check if meal already exists
        val existingMeal = sql"select id from meals where id = ${id}".map(_.string("id")).single.apply()

        existingMeal match {
          case Some(_) =>
            // Update existing meal
            sql"""
            update meals set
              name = ${name},
              price = ${price},
              description = ${description},
              imagePath = ${imagePath},
              calories = ${calories},
              protein = ${protein},
              fat = ${fat},
              carbs = ${carbs},
              ingredients = ${ingredients.mkString(",")},
              tags = ${tags.mkString(",")},
              allergens = ${allergens.mkString(",")},
              portionSize = ${portionSize},
              isActive = ${isActive},
              bmiRecommendation = ${bmiRecommendation.mkString(",")}
            where id = ${id}
            """.update.apply()

          case None =>
            // Insert new meal
            sql"""
            insert into meals (id, name, price, description, imagePath, calories, protein, fat, carbs,
                             ingredients, tags, allergens, portionSize, isActive, createdDate, bmiRecommendation)
            values (${id}, ${name}, ${price}, ${description}, ${imagePath}, ${calories}, ${protein}, ${fat}, ${carbs},
                    ${ingredients.mkString(",")}, ${tags.mkString(",")}, ${allergens.mkString(",")}, ${portionSize},
                    ${isActive}, ${createdDate.asString}, ${bmiRecommendation.mkString(",")})
            """.update.apply()
        }
      }
    }
  }

  def delete(): Try[Int] =
    Try(DB autoCommit { implicit session =>
      sql"update meals set isActive = false where id = ${id}".update.apply()
    })

object Meal extends Database:

  def getAllMeals: List[Meal] =
    DB readOnly { implicit session =>
      sql"select * from meals where isActive = true".map(createMealFromResultSet).list.apply()
    }

  def getMealById(id: String): Option[Meal] =
    DB readOnly { implicit session =>
      sql"select * from meals where id = ${id} and isActive = true".map(createMealFromResultSet).single.apply()
    }

  def getMealsByBMIRecommendation(bmiCategory: String): List[Meal] =
    DB readOnly { implicit session =>
      sql"""
      select * from meals
      where isActive = true
      and (bmiRecommendation like ${'%' + bmiCategory + '%'} or bmiRecommendation like '%all%')
      """.map(createMealFromResultSet).list.apply()
    }

  def searchMeals(query: String): List[Meal] =
    DB readOnly { implicit session =>
      sql"""
      select * from meals
      where isActive = true
      and (lower(name) like ${s"%${query.toLowerCase}%"} or lower(ingredients) like ${s"%${query.toLowerCase}%"})
      """.map(createMealFromResultSet).list.apply()
    }

  // Helper method to check if meal exists
  def exists(id: String): Boolean =
    DB readOnly { implicit session =>
      sql"select count(*) as count from meals where id = ${id}".map(_.int("count")).single.apply().getOrElse(0) > 0
    }

  // Create meal with validation
  def create(id: String, name: String, price: Double, description: String, imagePath: String,
             calories: Int, protein: Int, fat: Int, carbs: Int, ingredients: List[String],
             tags: Set[String], allergens: Set[String], portionSize: String,
             bmiRecommendation: Set[String]): Try[Meal] = {

    // Validate input
    if (name.trim.isEmpty) {
      return Failure(new IllegalArgumentException("Meal name cannot be empty"))
    }
    if (price < 0) {
      return Failure(new IllegalArgumentException("Price cannot be negative"))
    }
    if (calories < 0) {
      return Failure(new IllegalArgumentException("Calories cannot be negative"))
    }

    val meal = Meal(
      id = id,
      name = name.trim,
      price = price,
      description = if (description.trim.isEmpty) "No description available" else description.trim,
      imagePath = imagePath,
      calories = calories,
      protein = protein,
      fat = fat,
      carbs = carbs,
      ingredients = ingredients,
      tags = tags,
      allergens = allergens,
      portionSize = portionSize,
      bmiRecommendation = if (bmiRecommendation.isEmpty) Set("all") else bmiRecommendation
    )

    meal.save().map(_ => meal)
  }

  private def createMealFromResultSet(rs: WrappedResultSet): Meal =
    Meal(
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