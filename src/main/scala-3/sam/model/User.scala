package sam.model

import scalafx.beans.property.{StringProperty, IntegerProperty}

case class User(
                 email: String,
                 password: String,
                 name: String,
                 age: Int,
                 dietaryPreferences: Set[String],
                 allergens: Set[String],
                 mealPreferences: String
               ) {
  val nameProperty: StringProperty = StringProperty(name)
  val emailProperty: StringProperty = StringProperty(email)
  val ageProperty: IntegerProperty = IntegerProperty(age)
}

object User {
  val sampleUsers: List[User] = List(
    User("sam@gmail.com", "123", "Samuel Lee", 21, Set("Vegetarian"), Set("Nuts"), "High Protein"),
    User("jane@example.com", "pass456", "Jane Smith", 30, Set("Vegan"), Set("Dairy", "Gluten"), "Low Carb")
  )
}
