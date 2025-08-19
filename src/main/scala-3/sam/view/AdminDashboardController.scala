package sam.view
import javafx.event.ActionEvent
import javafx.fxml.FXML
import javafx.scene.control._
import javafx.scene.layout.VBox
import sam.MainApp
import sam.model.{Meal, User, Order}
import scalafx.Includes._

class AdminDashboardController {
  @FXML private var adminNameLabel: Label = _
  @FXML private var totalUsersLabel: Label = _
  @FXML private var totalMealsLabel: Label = _
  @FXML private var totalOrdersLabel: Label = _
  @FXML private var manageMealsTab: Tab = _
  @FXML private var mealsListView: ListView[String] = _
  @FXML private var mealNameField: TextField = _
  @FXML private var mealPriceField: TextField = _
  @FXML private var mealDescField: TextArea = _
  @FXML private var mealCaloriesField: TextField = _
  @FXML private var mealProteinField: TextField = _
  @FXML private var mealFatField: TextField = _
  @FXML private var mealCarbsField: TextField = _
  @FXML private var mealTagsField: TextField = _
  @FXML private var mealBMIField: TextField = _

  @FXML
  def initialize(): Unit = {
    MainApp.currentAdmin.foreach { admin =>
      adminNameLabel.setText(s"Welcome, ${admin.name}")
    }
    updateDashboardStats()
    loadMealsList()
    // Add meal selection listener
    mealsListView.getSelectionModel.selectedItemProperty().addListener((_, _, newValue) => {
      if (newValue != null) {
        loadMealForEditing(newValue.split(" - ")(0))
      }
    })
  }

  // FIXED: Load statistics from database instead of in-memory collections
  private def updateDashboardStats(): Unit = {
    // Load user count from database
    val userCount = User.getAllUsers.length
    totalUsersLabel.setText(userCount.toString)

    // Load meal count from database
    val mealCount = Meal.getAllMeals.length
    totalMealsLabel.setText(mealCount.toString)

    // Load order count from database instead of MainApp.orders
    val orderCount = Order.getTotalOrderCount
    totalOrdersLabel.setText(orderCount.toString)
  }

  private def loadMealsList(): Unit = {
    mealsListView.getItems.clear()
    // Load meals from database to ensure fresh data
    val mealsFromDB = Meal.getAllMeals
    MainApp.meals.clear()
    MainApp.meals.addAll(mealsFromDB)

    MainApp.meals.foreach { meal =>
      mealsListView.getItems.add(s"${meal.id} - ${meal.name} - $$${meal.price}")
    }
  }

  private def loadMealForEditing(mealId: String): Unit = {
    MainApp.meals.find(_.id == mealId).foreach { meal =>
      mealNameField.setText(meal.name)
      mealPriceField.setText(meal.price.toString)
      mealDescField.setText(meal.description)
      mealCaloriesField.setText(meal.calories.toString)
      mealProteinField.setText(meal.protein.toString)
      mealFatField.setText(meal.fat.toString)
      mealCarbsField.setText(meal.carbs.toString)
      mealTagsField.setText(meal.tags.mkString(","))
      mealBMIField.setText(meal.bmiRecommendation.mkString(","))
    }
  }

  @FXML
  def handleAddMeal(action: ActionEvent): Unit = {
    saveMeal(isNew = true)
  }

  @FXML
  def handleUpdateMeal(action: ActionEvent): Unit = {
    val selectedItem = mealsListView.getSelectionModel.getSelectedItem
    if (selectedItem != null) {
      saveMeal(isNew = false)
    } else {
      showAlert("Warning", "Please select a meal to update.")
    }
  }

  private def saveMeal(isNew: Boolean): Unit = {
    try {
      // Validate required fields
      if (mealNameField.getText.trim.isEmpty) {
        showAlert("Error", "Meal name is required.")
        return
      }

      val id = if (isNew) s"M${System.currentTimeMillis()}" else {
        val selectedItem = mealsListView.getSelectionModel.getSelectedItem
        if (selectedItem != null) selectedItem.split(" - ")(0)
        else {
          showAlert("Error", "No meal selected for update.")
          return
        }
      }

      val name = mealNameField.getText.trim
      val priceText = mealPriceField.getText.trim
      val descriptionText = mealDescField.getText.trim
      val caloriesText = mealCaloriesField.getText.trim
      val proteinText = mealProteinField.getText.trim
      val fatText = mealFatField.getText.trim
      val carbsText = mealCarbsField.getText.trim

      // Validate numeric fields
      val price = try {
        if (priceText.isEmpty) {
          showAlert("Error", "Price is required.")
          return
        }
        priceText.toDouble
      } catch {
        case _: NumberFormatException =>
          showAlert("Error", "Price must be a valid number.")
          return
      }

      val calories = try {
        if (caloriesText.isEmpty) 0 else caloriesText.toInt
      } catch {
        case _: NumberFormatException =>
          showAlert("Error", "Calories must be a valid number.")
          return
      }

      val protein = try {
        if (proteinText.isEmpty) 0 else proteinText.toInt
      } catch {
        case _: NumberFormatException =>
          showAlert("Error", "Protein must be a valid number.")
          return
      }

      val fat = try {
        if (fatText.isEmpty) 0 else fatText.toInt
      } catch {
        case _: NumberFormatException =>
          showAlert("Error", "Fat must be a valid number.")
          return
      }

      val carbs = try {
        if (carbsText.isEmpty) 0 else carbsText.toInt
      } catch {
        case _: NumberFormatException =>
          showAlert("Error", "Carbs must be a valid number.")
          return
      }

      val description = if (descriptionText.isEmpty) "No description available" else descriptionText
      val tags = if (mealTagsField.getText.trim.isEmpty) Set.empty[String]
      else mealTagsField.getText.split(",").map(_.trim).filter(_.nonEmpty).toSet
      val bmiRec = if (mealBMIField.getText.trim.isEmpty) Set("all")
      else mealBMIField.getText.split(",").map(_.trim).filter(_.nonEmpty).toSet

      if (isNew) {
        // Create new meal using the factory method
        Meal.create(
          id = id,
          name = name,
          price = price,
          description = description,
          imagePath = s"/images/${name.toLowerCase.replace(" ", "_")}.jpg",
          calories = calories,
          protein = protein,
          fat = fat,
          carbs = carbs,
          ingredients = List("Various ingredients"),
          tags = tags,
          allergens = Set.empty,
          portionSize = "Standard",
          bmiRecommendation = bmiRec
        ) match {
          case scala.util.Success(meal) =>
            MainApp.meals.add(meal)
            loadMealsList()
            clearMealFields()
            updateDashboardStats() // Refresh stats after adding
            showAlert("Success", "Meal added successfully!")
          case scala.util.Failure(e) =>
            showAlert("Error", s"Failed to create meal: ${e.getMessage}")
        }
      } else {
        // Update existing meal
        val existingMeal = MainApp.meals.find(_.id == id)

        val meal = Meal(
          id = id,
          name = name,
          price = price,
          description = description,
          imagePath = existingMeal.map(_.imagePath).getOrElse(
            s"/images/${name.toLowerCase.replace(" ", "_")}.jpg"
          ),
          calories = calories,
          protein = protein,
          fat = fat,
          carbs = carbs,
          ingredients = List("Various ingredients"),
          tags = tags,
          allergens = Set.empty,
          portionSize = "Standard",
          bmiRecommendation = bmiRec
        )


        meal.save() match {
          case scala.util.Success(_) =>
            // Update the meal in the ObservableBuffer
            val index = MainApp.meals.indexWhere(_.id == id)
            if (index >= 0) {
              MainApp.meals.set(index, meal)
            }
            loadMealsList()
            clearMealFields()
            updateDashboardStats() // Refresh stats after updating
            showAlert("Success", "Meal updated successfully!")
          case scala.util.Failure(e) =>
            showAlert("Error", s"Failed to update meal: ${e.getMessage}")
        }
      }
    } catch {
      case e: Exception =>
        showAlert("Error", s"Please check all fields: ${e.getMessage}")
        e.printStackTrace() // For debugging
    }
  }

  @FXML
  def handleDeleteMeal(action: ActionEvent): Unit = {
    val selectedItem = mealsListView.getSelectionModel.getSelectedItem
    if (selectedItem != null) {
      val mealId = selectedItem.split(" - ")(0)
      MainApp.meals.find(_.id == mealId).foreach { meal =>
        // Show confirmation dialog
        val alert = new Alert(Alert.AlertType.CONFIRMATION)
        alert.setTitle("Confirm Delete")
        alert.setHeaderText("Delete Meal")
        alert.setContentText(s"Are you sure you want to delete '${meal.name}'?")
        val result = alert.showAndWait()
        if (result.isPresent && result.get() == ButtonType.OK) {
          meal.delete() match {
            case scala.util.Success(_) =>
              // Remove meal from ObservableBuffer using the object itself
              MainApp.meals.remove(meal)
              loadMealsList()
              clearMealFields()
              updateDashboardStats() // Refresh stats after deleting
              showAlert("Success", "Meal deleted successfully!")
            case scala.util.Failure(e) =>
              showAlert("Error", s"Failed to delete meal: ${e.getMessage}")
          }
        }
      }
    } else {
      showAlert("Warning", "Please select a meal to delete.")
    }
  }

  private def clearMealFields(): Unit = {
    mealNameField.clear()
    mealPriceField.clear()
    mealDescField.clear()
    mealCaloriesField.clear()
    mealProteinField.clear()
    mealFatField.clear()
    mealCarbsField.clear()
    mealTagsField.clear()
    mealBMIField.clear()
    mealsListView.getSelectionModel.clearSelection()
  }

  private def showAlert(title: String, message: String): Unit = {
    val alertType = title match {
      case "Error" => Alert.AlertType.ERROR
      case "Warning" => Alert.AlertType.WARNING
      case _ => Alert.AlertType.INFORMATION
    }
    val alert = new Alert(alertType)
    alert.setTitle(title)
    alert.setHeaderText(null)
    alert.setContentText(message)
    alert.showAndWait()
  }

  @FXML
  def handleLogout(action: ActionEvent): Unit = {
    MainApp.logout()
  }
}