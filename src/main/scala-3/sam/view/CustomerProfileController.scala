package sam.view

import javafx.event.ActionEvent
import javafx.fxml.FXML
import javafx.scene.control.*
import javafx.scene.layout.VBox
import sam.MainApp
import sam.model.{Order, StatsCalculator}

class CustomerProfileController {
  @FXML private var nameField: TextField = _
  @FXML private var emailField: TextField = _
  @FXML private var ageField: TextField = _
  @FXML private var heightField: TextField = _
  @FXML private var weightField: TextField = _
  @FXML private var currentBMILabel: Label = _
  @FXML private var bmiCategoryLabel: Label = _
  @FXML private var dietaryPrefsArea: TextArea = _
  @FXML private var allergensArea: TextArea = _
  @FXML private var mealPrefsField: TextField = _
  @FXML private var orderHistoryContainer: VBox = _

  @FXML
  def initialize(): Unit = {
    loadUserProfile()
    loadOrderHistory()
    updateBMIDisplay()
  }

  private def loadUserProfile(): Unit = {
    MainApp.currentUser.foreach { user =>
      nameField.setText(user.name)
      emailField.setText(user.email)
      ageField.setText(user.age.toString)
      heightField.setText(user.height.toString)
      weightField.setText(user.weight.toString)
      dietaryPrefsArea.setText(user.dietaryPreferences.mkString(", "))
      allergensArea.setText(user.allergens.mkString(", "))
      mealPrefsField.setText(user.mealPreferences)
    }
  }

  private def updateBMIDisplay(): Unit = {
    MainApp.currentUser.foreach { user =>
      val bmi = user.calculateBMI
      val category = user.getBMICategory
      currentBMILabel.setText(f"$bmi%.1f")
      bmiCategoryLabel.setText(category.toUpperCase)
      // Apply CSS class based on category
      bmiCategoryLabel.getStyleClass.removeAll("underweight", "normal", "overweight", "obese")
      bmiCategoryLabel.getStyleClass.add(category)
    }
  }

  // FIXED: Load order history from database instead of in-memory collection
  private def loadOrderHistory(): Unit = {
    orderHistoryContainer.getChildren.clear()
    MainApp.currentUser.foreach { user =>
      user.id match {
        case Some(userId) =>
          val userOrders = Order.getUserOrders(userId) // Load from database
          if (userOrders.isEmpty) {
            orderHistoryContainer.getChildren.add(new Label("No order history"))
          } else {
            userOrders.take(20).foreach { order => // Show last 20 orders
              val button = new Button(f"${order.id}  |  ${order.timestamp.toLocalDate}  |  ${order.timestamp.toLocalTime}  |  $$${order.totalPrice}%.2f")
              button.getStyleClass.add("order-history-button")
              button.setMaxWidth(Double.MaxValue)
              button.setOnAction(_ => MainApp.showOrderDetails(order))
              orderHistoryContainer.getChildren.add(button)
            }
          }
        case None =>
          orderHistoryContainer.getChildren.add(new Label("User ID not found"))
      }
    }
  }

  @FXML
  def handleSaveProfile(action: ActionEvent): Unit = {
    try {
      val newHeight = heightField.getText.toDouble
      val newWeight = weightField.getText.toDouble
      MainApp.currentUser = MainApp.currentUser.map(user =>
        user.copy(
          height = newHeight,
          weight = newWeight,
          dietaryPreferences = dietaryPrefsArea.getText.split(",").map(_.trim).filter(_.nonEmpty).toSet,
          allergens = allergensArea.getText.split(",").map(_.trim).filter(_.nonEmpty).toSet,
          mealPreferences = mealPrefsField.getText
        )
      )
      MainApp.currentUser.foreach { user =>
        user.save() match {
          case scala.util.Success(_) =>
            updateBMIDisplay()
            showAlert("Success", "Your profile has been updated successfully!")
          case scala.util.Failure(e) =>
            showAlert("Error", s"Failed to save profile: ${e.getMessage}")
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
  def handleBMITracker(action: ActionEvent): Unit = {
    MainApp.showBMITracker()
  }

  @FXML
  def handleNutritionStats(action: ActionEvent): Unit = {
    MainApp.showNutritionStats()
  }

  @FXML
  def handleBack(action: ActionEvent): Unit = {
    MainApp.showFoodCatalog()
  }
}