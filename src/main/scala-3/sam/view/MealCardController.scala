package sam.view

import javafx.event.ActionEvent
import javafx.fxml.FXML
import javafx.scene.control.{Button, Label}
import javafx.scene.image.{Image, ImageView}
import sam.MainApp
import sam.model.Meal

class MealCardController {
  @FXML private var mealImageView: ImageView = _
  @FXML private var mealNameLabel: Label = _
  @FXML private var mealPriceLabel: Label = _
  @FXML private var mealDescriptionLabel: Label = _
  @FXML private var nutritionLabel: Label = _
  @FXML private var tagsLabel: Label = _
  @FXML private var addToCartButton: Button = _
  @FXML private var viewDetailsButton: Button = _

  private var meal: Option[Meal] = None
  private var onCartUpdated: () => Unit = () => {}

  @FXML
  def initialize(): Unit = {
    // Initialize with placeholder image
    loadPlaceholderImage()
  }

  def setMeal(meal: Meal, onCartUpdated: () => Unit = () => {}): Unit = {
    this.meal = Some(meal)
    this.onCartUpdated = onCartUpdated
    updateDisplay()
  }

  private def updateDisplay(): Unit = {
    meal.foreach { m =>
      // Update labels
      mealNameLabel.setText(m.name)
      mealPriceLabel.setText(f"$$${m.price}%.2f")
      mealDescriptionLabel.setText(m.description)
      nutritionLabel.setText(s"${m.calories} cal | ${m.protein}g protein")
      tagsLabel.setText(m.tags.mkString(", "))

      // Load meal image
      loadMealImage(m.imagePath)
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
      // Create a simple placeholder image URL or use a default one
      val placeholderStream = getClass.getResourceAsStream("/images/placeholder.jpg")
      if (placeholderStream != null) {
        val image = new Image(placeholderStream)
        mealImageView.setImage(image)
      } else {
        // If no placeholder exists, we'll leave it empty
        // You could also generate a simple colored rectangle here
        mealImageView.setImage(null)
      }
    } catch {
      case _: Exception =>
        mealImageView.setImage(null)
    }
  }

  @FXML
  def handleAddToCart(action: ActionEvent): Unit = {
    meal.foreach { m =>
      MainApp.addToCart(m)
      onCartUpdated()
    }
  }

  @FXML
  def handleViewDetails(action: ActionEvent): Unit = {
    meal.foreach { m =>
      MainApp.showMealDetail(m)
    }
  }
}