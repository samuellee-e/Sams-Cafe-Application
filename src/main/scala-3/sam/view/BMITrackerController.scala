package sam.view
import javafx.event.ActionEvent
import javafx.fxml.{FXML, FXMLLoader}
import javafx.geometry.*
import javafx.scene.control.*
import javafx.scene.layout.*
import javafx.scene.Node
import sam.MainApp
import sam.model.{BMIHistory, Meal, StatsCalculator}
import scalafx.Includes.*

import java.time.format.DateTimeFormatter
import scala.util.Random

class BMITrackerController {
  @FXML private var currentBMILabel: Label = _
  @FXML private var currentCategoryLabel: Label = _
  @FXML private var heightField: TextField = _
  @FXML private var weightField: TextField = _
  @FXML private var bmiHistoryList: ListView[String] = _
  @FXML private var recommendationsContainer: VBox = _
  @FXML private var recommendedMealsFlow: GridPane = _
  @FXML private var insightsContainer: VBox = _

  @FXML
  def initialize(): Unit = {
    MainApp.currentUser.foreach { user =>
      heightField.setText(user.height.toString)
      weightField.setText(user.weight.toString)
      updateCurrentBMI()
      loadBMIHistory()
      loadRecommendedMealCards()
      updateRecommendations()
      updateInsights()
    }
  }

  private def updateCurrentBMI(): Unit = {
    MainApp.currentUser.foreach { user =>
      val bmi = user.calculateBMI
      val category = user.getBMICategory
      currentBMILabel.setText(f"$bmi%.1f")
      currentCategoryLabel.setText(category.toUpperCase)

      // Color coding
      currentCategoryLabel.getStyleClass.removeAll("underweight", "normal", "overweight", "obese")
      currentCategoryLabel.getStyleClass.add(category)
    }
  }

  private def loadBMIHistory(): Unit = {
    MainApp.currentUser.foreach { user =>
      user.id.foreach { userId =>
        val history = StatsCalculator.getUserBMIHistory(userId)
        bmiHistoryList.getItems.clear()
        val formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd")
        history.foreach { record =>
          val item = f"${record.date.format(formatter)} - BMI: ${record.bmi}%.1f (${record.category}) - Weight: ${record.weight}kg"
          bmiHistoryList.getItems.add(item)
        }
      }
    }
  }

  private def loadRecommendedMealCards(): Unit = {
    MainApp.currentUser.foreach { user =>
      val recommendedMeals = user.getRecommendedMeals
      recommendedMealsFlow.getChildren.clear()

      // Set up GridPane column constraints for exactly 2 columns
      recommendedMealsFlow.getColumnConstraints.clear()
      val maxCols = 2
      for (_ <- 0 until maxCols) {
        val colConstraint = new ColumnConstraints()
        colConstraint.setHgrow(Priority.ALWAYS)
        colConstraint.setPercentWidth(50) // 2 equal-width columns
        recommendedMealsFlow.getColumnConstraints.add(colConstraint)
      }

      // Ensure GridPane aligns content to center
      recommendedMealsFlow.setAlignment(Pos.TOP_CENTER)

      var col = 0
      var row = 0

      recommendedMeals.foreach { meal =>
        try {
          val loader = new FXMLLoader(getClass.getResource("/sam/view/MealCard.fxml"))
          val mealCardNode: Node = loader.load()
          val controller: MealCardController = loader.getController

          // Just set the meal without debug printing
          controller.setMeal(meal, () => {
            // action when added to cart
          })

          mealCardNode match {
            case region: Region =>
              region.setMaxWidth(235)
              region.setPrefWidth(235)
              region.setMinWidth(235)
            case _ =>
          }

          GridPane.setHalignment(mealCardNode, HPos.CENTER)
          GridPane.setValignment(mealCardNode, VPos.TOP)

          recommendedMealsFlow.add(mealCardNode, col, row)

          col += 1
          if (col >= maxCols) {
            col = 0
            row += 1
          }
        } catch {
          case e: Exception =>
            println(s"Error loading meal card for ${meal.name}: ${e.getMessage}")
        }
      }
    }
  }



  private def updateRecommendations(): Unit = {
    MainApp.currentUser.foreach { user =>
      val bmiCategory = user.getBMICategory
      val bmi = user.calculateBMI

      recommendationsContainer.getChildren.clear()

      // Create visual recommendation cards based on BMI category
      bmiCategory match {
        case "underweight" =>
          createRecommendationCards(
            "Weight Gain Focus",
            List(
              ("🍽️", "Increase Calories", "Add 300-500 calories daily with nutrient-dense foods"),
              ("💪", "Build Muscle", "Focus on protein-rich meals and strength training"),
              ("🥑", "Healthy Fats", "Include nuts, avocados, and olive oil in your diet"),
              ("⏰", "Frequent Meals", "Eat 5-6 smaller meals throughout the day"),
              ("👩‍", "Professional Help", "Consider consulting with a nutritionist")
            ),
            "#CD853F"
          )
        case "normal" =>
          createRecommendationCards(
            "Maintain Healthy Weight",
            List(
              ("✅", "Keep It Up", "Continue your current healthy eating patterns"),
              ("🏃", "Stay Active", "Maintain regular exercise routine"),
              ("⚖️", "Monitor Portions", "Keep portion sizes consistent"),
              ("🌈", "Variety", "Include foods from all food groups"),
              ("📊", "Track Progress", "Monitor your weight regularly")
            ),
            "#DAA520"
          )
        case "overweight" =>
          createRecommendationCards(
            "Weight Management",
            List(
              ("📉", "Caloric Deficit", "Reduce daily calories by 300-500"),
              ("🥬", "More Vegetables", "Fill half your plate with vegetables"),
              ("🍗", "Lean Protein", "Choose lean meats, fish, and plant proteins"),
              ("🚫", "Limit Processed", "Reduce processed foods and sugary drinks"),
              ("🏃‍", "Exercise", "Combine diet with 150+ minutes of weekly activity")
            ),
            "#B8860B"
          )
        case "obese" =>
          createRecommendationCards(
            "Comprehensive Weight Loss",
            List(
              ("👩‍", "Medical Consultation", "Speak with healthcare provider first"),
              ("🐌", "Gradual Loss", "Aim for 1-2 pounds per week weight loss"),
              ("🍎", "Whole Foods", "Emphasize whole, unprocessed foods"),
              ("👥", "Professional Support", "Consider nutritional counseling"),
              ("🚶", "Low-Impact Exercise", "Start with walking and low-impact activities")
            ),
            "#A52A2A"
          )
        case _ =>
          val defaultLabel = new Label("Please update your height and weight for personalized recommendations.")
          defaultLabel.getStyleClass.add("info-text")
          recommendationsContainer.getChildren.add(defaultLabel)
      }
    }
  }

  private def createRecommendationCards(title: String, recommendations: List[(String, String, String)], accentColor: String): Unit = {
    // Title
    val titleLabel = new Label(title)
    titleLabel.getStyleClass.addAll("card-title", "recommendation-title")
    recommendationsContainer.getChildren.add(titleLabel)

    // Create grid for recommendation cards
    val gridPane = new GridPane()
    gridPane.getStyleClass.add("recommendations-grid")
    gridPane.setHgap(10)
    gridPane.setVgap(10)
    gridPane.setAlignment(javafx.geometry.Pos.CENTER) // Center the grid content

    // Add column constraints to ensure equal width and centered content
    val col1 = new ColumnConstraints()
    col1.setPercentWidth(50)
    col1.setHalignment(javafx.geometry.HPos.CENTER)
    val col2 = new ColumnConstraints()
    col2.setPercentWidth(50)
    col2.setHalignment(javafx.geometry.HPos.CENTER)
    gridPane.getColumnConstraints.addAll(col1, col2)

    recommendations.zipWithIndex.foreach { case ((emoji, title, desc), index) =>
      val card = createRecommendationCard(emoji, title, desc, accentColor)
      val col = index % 2
      val row = index / 2
      gridPane.add(card, col, row)
    }

    recommendationsContainer.getChildren.add(gridPane)
  }

  private def createRecommendationCard(emoji: String, title: String, description: String, accentColor: String): VBox = {
    val card = new VBox()
    card.getStyleClass.add("recommendation-card")
    card.setSpacing(5)
    card.setAlignment(javafx.geometry.Pos.CENTER) // Center the card content

    // Emoji and title row
    val titleRow = new HBox()
    titleRow.setSpacing(8)
    titleRow.setAlignment(javafx.geometry.Pos.CENTER) // Center the title row content

    val emojiLabel = new Label(emoji)
    emojiLabel.getStyleClass.add("recommendation-emoji")
    emojiLabel.setStyle(s"-fx-text-fill: $accentColor;")

    val titleLabel = new Label(title)
    titleLabel.getStyleClass.add("recommendation-card-title")

    titleRow.getChildren.addAll(emojiLabel, titleLabel)

    // Description
    val descLabel = new Label(description)
    descLabel.getStyleClass.add("recommendation-description")
    descLabel.setWrapText(true)
    descLabel.setAlignment(javafx.geometry.Pos.CENTER) // Center the description text

    card.getChildren.addAll(titleRow, descLabel)
    card
  }

  private def updateInsights(): Unit = {
    MainApp.currentUser.foreach { user =>
      val bmi = user.calculateBMI
      val category = user.getBMICategory

      insightsContainer.getChildren.clear()

      // BMI Progress Indicator
      val progressCard = createBMIProgressCard(bmi, category)
      insightsContainer.getChildren.add(progressCard)

      // Health Tips Card
      val tipsCard = createHealthTipsCard(category)
      insightsContainer.getChildren.add(tipsCard)

      // BMI Categories Visual Guide
      val categoriesCard = createBMICategoriesCard()
      insightsContainer.getChildren.add(categoriesCard)
    }
  }

  private def createBMIProgressCard(bmi: Double, category: String): VBox = {
    val card = new VBox()
    card.getStyleClass.add("insight-card")
    card.setSpacing(8)

    val titleLabel = new Label("BMI Analysis")
    titleLabel.getStyleClass.add("insight-title")

    // Visual BMI scale
    val scaleContainer = new VBox()
    scaleContainer.setSpacing(5)

    val bmiRanges = List(
      ("Underweight", "< 18.5", bmi < 18.5, "#CD853F"),
      ("Normal", "18.5 - 24.9", bmi >= 18.5 && bmi < 25, "#DAA520"),
      ("Overweight", "25.0 - 29.9", bmi >= 25 && bmi < 30, "#B8860B"),
      ("Obese", "≥ 30.0", bmi >= 30, "#A52A2A")
    )

    bmiRanges.foreach { case (name, range, isCurrentRange, color) =>
      val rangeRow = new HBox()
      rangeRow.setSpacing(10)
      rangeRow.setAlignment(javafx.geometry.Pos.CENTER_LEFT)

      val indicator = new Label("●")
      indicator.setStyle(s"-fx-text-fill: $color; -fx-font-size: 16px;")
      if (isCurrentRange) {
        indicator.setText("●")
        indicator.setStyle(s"-fx-text-fill: $color; -fx-font-size: 20px; -fx-font-weight: bold;")
      }

      val nameLabel = new Label(name)
      nameLabel.setMinWidth(80)
      if (isCurrentRange) nameLabel.getStyleClass.add("current-category")

      val rangeLabel = new Label(range)
      rangeLabel.setMinWidth(80)

      val yourBMI = new Label(if (isCurrentRange) f"← Your BMI: $bmi%.1f" else "")
      yourBMI.getStyleClass.add("your-bmi-indicator")

      rangeRow.getChildren.addAll(indicator, nameLabel, rangeLabel, yourBMI)
      scaleContainer.getChildren.add(rangeRow)
    }

    card.getChildren.addAll(titleLabel, scaleContainer)
    card
  }

  private def createHealthTipsCard(category: String): VBox = {
    val card = new VBox()
    card.getStyleClass.add("insight-card")
    card.setSpacing(8)

    val titleLabel = new Label("💡 Quick Health Tips")
    titleLabel.getStyleClass.add("insight-title")

    val tips = category match {
      case "underweight" => List(
        "🥛 Try protein smoothies between meals",
        "🏋️ Consider resistance training",
        "😴 Ensure adequate sleep (7-9 hours)"
      )
      case "normal" => List(
        "🚶 Take 10,000 steps daily",
        "🥗 Follow the plate method: ½ vegetables, ¼ protein, ¼ grains",
        "💧 Drink 8 glasses of water daily"
      )
      case "overweight" => List(
        "🍽️ Use smaller plates to control portions",
        "🚴 Try 30 minutes of activity daily",
        "📱 Track your food intake"
      )
      case "obese" => List(
        "👩‍️ Schedule a check-up with your doctor",
        "📝 Keep a food and mood diary",
        "👥 Consider joining a support group"
      )
      case _ => List("📊 Update your measurements for personalized tips")
    }

    val tipsList = new VBox()
    tipsList.setSpacing(3)
    tips.foreach { tip =>
      val tipLabel = new Label(tip)
      tipLabel.getStyleClass.add("health-tip")
      tipsList.getChildren.add(tipLabel)
    }

    card.getChildren.addAll(titleLabel, tipsList)
    card
  }

  private def createBMICategoriesCard(): VBox = {
    val card = new VBox()
    card.getStyleClass.add("insight-card")
    card.setSpacing(8)

    val titleLabel = new Label("📊 Understanding BMI")
    titleLabel.getStyleClass.add("insight-title")

    val infoText = new Label(
      "BMI is calculated as weight (kg) ÷ height² (m). While useful for population studies, " +
        "it doesn't account for muscle mass, bone density, or body composition. " +
        "Use it as one tool among many for health assessment."
    )
    infoText.getStyleClass.add("bmi-info-text")
    infoText.setWrapText(true)

    card.getChildren.addAll(titleLabel, infoText)
    card
  }

  @FXML
  def handleUpdateBMI(action: ActionEvent): Unit = {
    try {
      val newHeight = heightField.getText.toDouble
      val newWeight = weightField.getText.toDouble

      if (newHeight < 100 || newHeight > 250) {
        showAlert("Error", "Height must be between 100 and 250 cm")
        return
      }

      if (newWeight < 30 || newWeight > 300) {
        showAlert("Error", "Weight must be between 30 and 300 kg")
        return
      }

      MainApp.currentUser = MainApp.currentUser.map(_.copy(height = newHeight, weight = newWeight))

      MainApp.currentUser.foreach { user =>
        user.save() match {
          case scala.util.Success(_) =>
            user.saveBMIRecord("Manual update") match {
              case scala.util.Success(_) =>
                updateCurrentBMI()
                loadBMIHistory()
                loadRecommendedMealCards()
                updateRecommendations()
                updateInsights()
                showAlert("Success", "BMI updated successfully!")
              case scala.util.Failure(e) =>
                showAlert("Error", s"Failed to save BMI record: ${e.getMessage}")
            }
          case scala.util.Failure(e) =>
            showAlert("Error", s"Failed to update user data: ${e.getMessage}")
        }
      }
    } catch {
      case _: NumberFormatException =>
        showAlert("Error", "Please enter valid numbers for height and weight")
    }
  }

  private def showAlert(title: String, message: String): Unit = {
    val alert = new Alert(Alert.AlertType.INFORMATION)
    alert.setTitle(title)
    alert.setHeaderText(null)
    alert.setContentText(message)
    alert.showAndWait()
  }

  @FXML
  def handleBack(action: ActionEvent): Unit = {
    MainApp.showProfile()
  }
}