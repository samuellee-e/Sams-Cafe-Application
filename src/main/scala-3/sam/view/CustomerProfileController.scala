package sam.view

import javafx.event.ActionEvent
import javafx.fxml.FXML
import javafx.scene.control.*
import javafx.scene.layout.VBox
import sam.MainApp

class CustomerProfileController {
  @FXML private var nameField: TextField = _
  @FXML private var emailField: TextField = _
  @FXML private var ageField: TextField = _
  @FXML private var dietaryPrefsArea: TextArea = _
  @FXML private var allergensArea: TextArea = _
  @FXML private var mealPrefsField: TextField = _
  @FXML private var orderHistoryContainer: VBox = _

  @FXML
  def initialize(): Unit = {
    loadUserProfile()
    loadOrderHistory()
  }

  private def loadUserProfile(): Unit = {
    MainApp.currentUser.foreach { user =>
      nameField.setText(user.name)
      emailField.setText(user.email)
      ageField.setText(user.age.toString)
      dietaryPrefsArea.setText(user.dietaryPreferences.mkString(", "))
      allergensArea.setText(user.allergens.mkString(", "))
      mealPrefsField.setText(user.mealPreferences)
    }
  }


  private def loadOrderHistory(): Unit =
    orderHistoryContainer.getChildren.clear()

    MainApp.currentUser.foreach { user =>
      val userOrders = MainApp.orders.filter(_.user.email == user.email)

      if userOrders.isEmpty then
        orderHistoryContainer.getChildren.add(Label("No order history"))
      else
        userOrders.foreach { order =>
          val button = new Button(f"Order #${order.id}  |  ${order.timestamp.toLocalDate}  |  $$${order.totalPrice}%.2f")
          button.getStyleClass.add("order-history-button")
          button.setMaxWidth(Double.MaxValue)
          button.setOnAction(_ => MainApp.showOrderDetails(order))
          orderHistoryContainer.getChildren.add(button)
        }
    }

  @FXML
  def handleSaveProfile(action: ActionEvent): Unit = {
    // In a real application, this would update the user in the database
    // For now, we'll just show a confirmation
    val alert = new Alert(Alert.AlertType.INFORMATION)
    alert.setTitle("Profile Updated")
    alert.setHeaderText(null)
    alert.setContentText("Your profile has been updated successfully!")
    alert.showAndWait()
  }

  @FXML
  def handleBack(action: ActionEvent): Unit = {
    MainApp.showFoodCatalog()
  }
}