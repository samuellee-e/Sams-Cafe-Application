package sam.model

import scalafx.beans.property.{StringProperty, IntegerProperty, DoubleProperty}
import sam.util.Database
import sam.util.DateUtil.*
import scalikejdbc.*
import scala.util.{Try, Success, Failure}
import java.time.LocalDateTime

case class User(
                 override val id: Option[Int],
                 override val email: String,
                 override val password: String,
                 override val name: String,
                 val age: Int,
                 val height: Double,
                 val weight: Double,
                 val dietaryPreferences: Set[String],
                 val allergens: Set[String],
                 val mealPreferences: String,
                 val registrationDate: LocalDateTime,
                 val lastLogin: Option[LocalDateTime],
                 override val isActive: Boolean = true
               ) extends Account(id, email, password, name, isActive):

  val nameProperty: StringProperty = StringProperty(name)
  val emailProperty: StringProperty = StringProperty(email)
  val ageProperty: IntegerProperty = IntegerProperty(age)
  val heightProperty: DoubleProperty = DoubleProperty(height)
  val weightProperty: DoubleProperty = DoubleProperty(weight)

  def calculateBMI: Double =
    val heightInM = height / 100
    weight / (heightInM * heightInM)

  def getBMICategory: String =
    val bmi = calculateBMI
    if (bmi < 18.5) "underweight"
    else if (bmi < 25) "normal"
    else if (bmi < 30) "overweight"
    else "obese"

  def getRecommendedMeals: List[Meal] =
    val bmiCategory = getBMICategory
    Meal.getMealsByBMIRecommendation(bmiCategory)

  def save(): Try[Int] =
    id match
      case None => // Insert new user
        Try(DB autoCommit { implicit session =>
          sql"""
          insert into users (email, password, name, age, height, weight, dietaryPreferences, allergens, mealPreferences, registrationDate, lastLogin, isActive)
          values (${email}, ${password}, ${name}, ${age}, ${height}, ${weight},
                  ${dietaryPreferences.mkString(",")}, ${allergens.mkString(",")}, ${mealPreferences},
                  ${registrationDate.asString}, ${lastLogin.map(_.asString).getOrElse("")}, ${isActive})
          """.update.apply()
        })
      case Some(userId) => // Update existing user
        Try(DB autoCommit { implicit session =>
          sql"""
          update users set
            name = ${name}, age = ${age}, height = ${height}, weight = ${weight},
            dietaryPreferences = ${dietaryPreferences.mkString(",")},
            allergens = ${allergens.mkString(",")},
            mealPreferences = ${mealPreferences},
            lastLogin = ${lastLogin.map(_.asString).getOrElse("")}
          where id = ${userId}
          """.update.apply()
        })

  def saveBMIRecord(notes: String = ""): Try[Int] =
    Try(DB autoCommit { implicit session =>
      sql"""
      insert into bmi_records (userId, height, weight, bmi, category, recordDate, notes)
      values (${id.getOrElse(0)}, ${height}, ${weight}, ${calculateBMI}, ${getBMICategory}, ${LocalDateTime.now().asString}, ${notes})
      """.update.apply()
    })

object User extends Database:
  def authenticate(email: String, password: String): Option[User] =
    DB readOnly { implicit session =>
      sql"""
      select * from users where email = ${email} and password = ${password} and isActive = true
      """.map(rs =>
        User(
          Some(rs.int("id")),
          rs.string("email"),
          rs.string("password"),
          rs.string("name"),
          rs.int("age"),
          rs.double("height"),
          rs.double("weight"),
          rs.string("dietaryPreferences").split(",").filter(_.nonEmpty).toSet,
          rs.string("allergens").split(",").filter(_.nonEmpty).toSet,
          rs.string("mealPreferences"),
          rs.string("registrationDate").parseLocalDateTime,
          Option(rs.string("lastLogin")).filter(_.nonEmpty).map(_.parseLocalDateTime),
          rs.boolean("isActive")
        )
      ).single.apply()
    }

  def register(email: String, password: String, name: String, age: Int, height: Double, weight: Double): Try[User] =
    val newUser = User(
      None, email, password, name, age, height, weight,
      Set.empty, Set.empty, "", LocalDateTime.now(), None, true
    )
    newUser.save() match
      case Success(_) =>
        // Save initial BMI record
        newUser.copy(id = getUserIdByEmail(email)).saveBMIRecord("Initial registration")
        Success(newUser)
      case Failure(e) => Failure(e)

  private def getUserIdByEmail(email: String): Option[Int] =
    DB readOnly { implicit session =>
      sql"select id from users where email = ${email}".map(_.int("id")).single.apply()
    }

  def getAllUsers: List[User] =
    DB readOnly { implicit session =>
      sql"select * from users where isActive = true".map(rs =>
        User(
          Some(rs.int("id")),
          rs.string("email"),
          rs.string("password"),
          rs.string("name"),
          rs.int("age"),
          rs.double("height"),
          rs.double("weight"),
          rs.string("dietaryPreferences").split(",").filter(_.nonEmpty).toSet,
          rs.string("allergens").split(",").filter(_.nonEmpty).toSet,
          rs.string("mealPreferences"),
          rs.string("registrationDate").parseLocalDateTime,
          Option(rs.string("lastLogin")).filter(_.nonEmpty).map(_.parseLocalDateTime),
          rs.boolean("isActive")
        )
      ).list.apply()
    }