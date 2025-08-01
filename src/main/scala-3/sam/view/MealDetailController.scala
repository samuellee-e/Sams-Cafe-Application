package sam.view

import javafx.event.ActionEvent
import javafx.fxml.FXML
import javafx.scene.control.{Label, Button, Spinner, SpinnerValueFactory}
import javafx.scene.image.{Image, ImageView}
import sam.MainApp
import sam.model.Meal

class MealDetailController {
  @FXML private var mealImageView: ImageView = _
  @FXML private var mealNameLabel: Label = _
  @FXML private var mealPriceLabel: Label = _
  @FXML private var mealDescriptionLabel: Label = _
  @FXML private var caloriesLabel: Label = _
  @FXML private var proteinLabel: Label = _
  @FXML private var fatLabel: Label = _
  @FXML private var carbsLabel: Label = _
  @FXML private var ingredientsLabel: Label = _
  @FXML private var portionLabel: Label = _
  @FXML private var allergensLabel: Label = _
  @FXML private var tagsLabel: Label = _
  @FXML private var quantitySpinner: Spinner[Integer] = _

  private var currentMeal: Option[Meal] = None

  @FXML
  def initialize(): Unit = {
    quantitySpinner.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(1, 10, 1))
    loadPlaceholderImage()
  }

  def setMeal(meal: Meal): Unit = {
    currentMeal = Some(meal)
    updateDisplay()
  }

  private def updateDisplay(): Unit = {
    currentMeal.foreach { meal =>
      mealNameLabel.setText(meal.name)
      mealPriceLabel.setText(f"$$${meal.price}%.2f")
      mealDescriptionLabel.setText(meal.description)
      caloriesLabel.setText(s"${meal.calories}")
      proteinLabel.setText(s"${meal.protein}g")
      fatLabel.setText(s"${meal.fat}g")
      carbsLabel.setText(s"${meal.carbs}g")
      ingredientsLabel.setText(meal.ingredients.mkString(", "))
      portionLabel.setText(meal.portionSize)
      allergensLabel.setText(if (meal.allergens.nonEmpty) meal.allergens.mkString(", ") else "None")
      tagsLabel.setText(meal.tags.mkString(", "))

      // Load meal image
      loadMealImage(meal.imagePath)
    }
  }

  private def loadMealImage(imagePath: String): Unit = {
    try {
      // Try to load from resources first
      val resourceStream = getClass.getResourceAsStream(imagePath)
      if (resourceStream != null) {
        val image = new Image(resourceStream)
        mealImageView.setImage(image)
      } else {
        // Try to load as external file
        val image = new Image(s"file:$imagePath")
        if (!image.isError) {
          mealImageView.setImage(image)
        } else {
          loadPlaceholderImage()
        }
      }
    } catch {
      case _: Exception => loadPlaceholderImage()
    }
  }

  private def loadPlaceholderImage(): Unit = {
    try {
      // Try to load a placeholder image
      val placeholderStream = getClass.getResourceAsStream("/images/placeholder.jpg")
      if (placeholderStream != null) {
        val image = new Image(placeholderStream)
        mealImageView.setImage(image)
      } else {
        // If no placeholder exists, we'll leave it empty
        mealImageView.setImage(null)
      }
    } catch {
      case _: Exception =>
        mealImageView.setImage(null)
    }
  }

  @FXML
  def handleAddToCart(action: ActionEvent): Unit = {
    currentMeal.foreach { meal =>
      val quantity = quantitySpinner.getValue
      MainApp.addToCart(meal, quantity)
      MainApp.showCart()
    }
  }

  @FXML
  def handleBack(action: ActionEvent): Unit = {
    MainApp.showFoodCatalog()
  }
}