package sam.model

import scalafx.beans.property.{StringProperty, DoubleProperty, IntegerProperty}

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
                 portionSize: String
               ) {
  val nameProperty: StringProperty = StringProperty(name)
  val priceProperty: DoubleProperty = DoubleProperty(price)
  val descriptionProperty: StringProperty = StringProperty(description)
  val caloriesProperty: IntegerProperty = IntegerProperty(calories)
  val proteinProperty: IntegerProperty = IntegerProperty(protein)
  val fatProperty: IntegerProperty = IntegerProperty(fat)
  val carbsProperty: IntegerProperty = IntegerProperty(carbs)

  def hasTag(tag: String): Boolean = tags.contains(tag)
  def hasAllergen(allergen: String): Boolean = allergens.contains(allergen)
  def matchesCalorieRange(min: Int, max: Int): Boolean = calories >= min && calories <= max
}

object Meal {
  val sampleMeals: List[Meal] = List(
    Meal("M001", "Grilled Chicken Salad", 18.50,
      "Fresh mixed greens with grilled chicken breast, cherry tomatoes, and vinaigrette",
      "/images/chicken_salad.jpg", 450, 35, 12, 25,
      List("Chicken", "Mixed Greens", "Tomatoes", "Olive Oil"),
      Set("High Protein", "Gluten-Free"), Set("None"), "250g"),

    Meal("M002", "Vegetarian Buddha Bowl", 16.00,
      "Quinoa bowl with roasted vegetables, avocado, and tahini dressing",
      "/images/buddha_bowl.jpg", 520, 18, 22, 65,
      List("Quinoa", "Sweet Potato", "Broccoli", "Avocado", "Tahini"),
      Set("Vegetarian", "Vegan", "Gluten-Free"), Set("Sesame"), "300g"),

    Meal("M003", "Beef Burger Deluxe", 22.00,
      "Grass-fed beef patty with lettuce, tomato, cheese, and our special sauce",
      "/images/beef_burger.jpg", 680, 32, 38, 45,
      List("Beef Patty", "Brioche Bun", "Cheddar Cheese", "Lettuce", "Tomato"),
      Set("High Protein"), Set("Dairy", "Gluten"), "350g"),

    Meal("M004", "Salmon Teriyaki", 24.50,
      "Pan-seared salmon with teriyaki glaze, steamed rice, and vegetables",
      "/images/teriyaki_salmon.jpg", 590, 42, 18, 35,
      List("Salmon Fillet", "Jasmine Rice", "Broccoli", "Carrots", "Teriyaki Sauce"),
      Set("High Protein", "Gluten-Free"), Set("Fish", "Soy"), "320g"),

    Meal("M005", "Vegan Pasta Primavera", 19.00,
      "Whole wheat pasta with seasonal vegetables in a light herb sauce",
      "/images/vegan_pasta.jpg", 480, 16, 8, 78,
      List("Whole Wheat Pasta", "Zucchini", "Bell Peppers", "Cherry Tomatoes", "Basil"),
      Set("Vegan", "Vegetarian"), Set("Gluten"), "280g")
  )
}
