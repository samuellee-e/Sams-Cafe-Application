package sam.view

import javafx.event.ActionEvent
import javafx.fxml.{FXML, FXMLLoader}
import javafx.scene.control.*
import javafx.scene.layout.{GridPane, VBox}
import sam.MainApp
import sam.model.Meal
import scalafx.Includes.*
import scalafx.collections.ObservableBuffer

class FoodCatalogController {
  @FXML private var searchField: TextField = _
  @FXML private var tagFilterCombo: ComboBox[String] = _
  @FXML private var minCaloriesSlider: Slider = _
  @FXML private var maxCaloriesSlider: Slider = _
  @FXML private var calorieRangeLabel: Label = _
  @FXML private var mealsGrid: GridPane = _
  @FXML private var cartCountLabel: Button = _

  private var filteredMeals: ObservableBuffer[Meal] = ObservableBuffer()

  @FXML
  def initialize(): Unit = {
    setupFilters()
    filteredMeals.setAll(MainApp.meals.toArray: _*)
    updateMealsDisplay()
    updateCartCount()
  }

  private def setupFilters(): Unit = {
    // Setup tag filter
    val allTags = Set("All") ++ MainApp.meals.flatMap(_.tags).toSet
    tagFilterCombo.getItems.setAll(allTags.toSeq.sorted*)
    tagFilterCombo.setValue("All")

    // Setup calorie sliders
    minCaloriesSlider.setMin(0)
    minCaloriesSlider.setMax(1000)
    minCaloriesSlider.setValue(0)
    maxCaloriesSlider.setMin(0)
    maxCaloriesSlider.setMax(1000)
    maxCaloriesSlider.setValue(1000)
    updateCalorieRangeLabel()

    // Add listeners
    searchField.textProperty().addListener((_, _, _) => applyFilters())
    tagFilterCombo.valueProperty().addListener((_, _, _) => applyFilters())
    minCaloriesSlider.valueProperty().addListener((_, _, _) => {
      updateCalorieRangeLabel()
      applyFilters()
    })
    maxCaloriesSlider.valueProperty().addListener((_, _, _) => {
      updateCalorieRangeLabel()
      applyFilters()
    })
  }

  private def updateCalorieRangeLabel(): Unit = {
    calorieRangeLabel.setText(s"${minCaloriesSlider.getValue.toInt} - ${maxCaloriesSlider.getValue.toInt} cal")
  }

  private def applyFilters(): Unit = {
    val searchText = searchField.getText.toLowerCase
    val selectedTag = tagFilterCombo.getValue
    val minCal = minCaloriesSlider.getValue.toInt
    val maxCal = maxCaloriesSlider.getValue.toInt

    val filtered = MainApp.meals.filter { meal =>
      val matchesSearch = searchText.isEmpty ||
        meal.name.toLowerCase.contains(searchText) ||
        meal.ingredients.exists(_.toLowerCase.contains(searchText))
      val matchesTag = selectedTag == "All" || meal.hasTag(selectedTag)
      val matchesCalories = meal.matchesCalorieRange(minCal, maxCal)

      matchesSearch && matchesTag && matchesCalories
    }

    filteredMeals.setAll(filtered.toArray: _*)
    updateMealsDisplay()
  }

  private def updateMealsDisplay(): Unit = {
    mealsGrid.getChildren.clear()

    // Set column constraints for exactly 2 columns
    mealsGrid.getColumnConstraints.clear()
    val maxCols = 2
    for (_ <- 0 until maxCols) {
      val colConstraint = new javafx.scene.layout.ColumnConstraints()
      colConstraint.setHgrow(javafx.scene.layout.Priority.ALWAYS)
      colConstraint.setPercentWidth(50) // This ensures 2 equal-width columns
      mealsGrid.getColumnConstraints.add(colConstraint)
    }

    var col = 0
    var row = 0

    filteredMeals.foreach { meal =>
      val mealCard = createMealCard(meal)

      // Center the card within its grid cell
      javafx.scene.layout.GridPane.setHalignment(mealCard, javafx.geometry.HPos.CENTER)
      javafx.scene.layout.GridPane.setValignment(mealCard, javafx.geometry.VPos.TOP)

      mealsGrid.add(mealCard, col, row)
      col += 1
      if (col >= maxCols) {
        col = 0
        row += 1
      }
    }
  }

  private def createMealCard(meal: Meal): VBox = {
    try {
      val resource = getClass.getResource("/sam/view/MealCard.fxml")
      val loader = new FXMLLoader(resource)
      val mealCard = loader.load[VBox]()
      val controller = loader.getController[MealCardController]()

      // Set the meal data and cart update callback
      controller.setMeal(meal, () => updateCartCount())

      mealCard
    } catch {
      case e: Exception =>
        e.printStackTrace()
        // Fallback to creating card programmatically if FXML loading fails
        createFallbackMealCard(meal)
    }
  }

  private def createFallbackMealCard(meal: Meal): VBox = {
    // This is the original card creation code as a fallback
    val card = new VBox()
    card.setSpacing(10)
    card.setPadding(new javafx.geometry.Insets(15))
    card.getStyleClass.add("meal-card")
    card.setAlignment(javafx.geometry.Pos.CENTER)
    card.setPrefWidth(300)

    val nameLabel = new Label(meal.name)
    nameLabel.getStyleClass.add("meal-name")

    val priceLabel = new Label(f"$$${meal.price}%.2f")
    priceLabel.getStyleClass.add("meal-price")

    val descLabel = new Label(meal.description)
    descLabel.setWrapText(true)
    descLabel.getStyleClass.add("meal-description")

    val nutritionLabel = new Label(s"${meal.calories} cal | ${meal.protein}g protein")
    nutritionLabel.getStyleClass.add("meal-nutrition")

    val tagsLabel = new Label(meal.tags.mkString(", "))
    tagsLabel.getStyleClass.add("meal-tags")

    val addButton = new Button("Add to Cart")
    addButton.getStyleClass.add("add-to-cart-btn")
    addButton.setOnAction(_ => {
      MainApp.addToCart(meal)
      updateCartCount()
    })

    val detailButton = new Button("View Details")
    detailButton.getStyleClass.add("detail-btn")
    detailButton.setOnAction(_ => MainApp.showMealDetail(meal))

    card.getChildren.addAll(nameLabel, priceLabel, descLabel, nutritionLabel, tagsLabel, addButton, detailButton)
    card
  }

  private def updateCartCount(): Unit = {
    val count = MainApp.cart.map(_.quantity.value).sum
    cartCountLabel.setText(s"Cart ($count)")
  }

  @FXML
  def handleViewCart(action: ActionEvent): Unit = {
    MainApp.showCart()
  }

  @FXML
  def handleProfile(action: ActionEvent): Unit = {
    MainApp.showProfile()
  }

  @FXML
  def handleLogout(action: ActionEvent): Unit = {
    MainApp.logout()
  }
}