package sam.view

import javafx.event.ActionEvent
import javafx.fxml.FXML
import javafx.scene.control.*
import javafx.scene.layout.VBox
import sam.MainApp

class ConfirmOrderController {
  @FXML private var tableNumberField: TextField = _
  @FXML private var tableNumberCombo: ComboBox[String] = _
  @FXML private var orderSummaryContainer: VBox = _
  @FXML private var finalTotalLabel: Label = _
  @FXML private var estimatedTimeLabel: Label = _
  @FXML private var errorLabel: Label = _

  @FXML
  def initialize(): Unit = {
    setupTableSelection()
    updateOrderSummary()
    errorLabel.setText("")
  }

  private def setupTableSelection(): Unit = {
    val tableNumbers = (1 to 20).map(n => s"Table $n")
    tableNumberCombo.getItems.setAll(tableNumbers*)
  }

  private def updateOrderSummary(): Unit = {
    orderSummaryContainer.getChildren.clear()

    MainApp.cart.foreach { item =>
      val itemLabel = new Label(f"${item.meal.name} x${item.quantity.value} - $$${item.totalPrice}%.2f")
      orderSummaryContainer.getChildren.add(itemLabel)
    }

    val totalPrice = MainApp.cart.map(_.totalPrice).sum
    finalTotalLabel.setText(f"$$${totalPrice}%.2f")

    val estimatedTime = MainApp.cart.length * 5 + 10
    estimatedTimeLabel.setText(s"$estimatedTime minutes")
  }

  @FXML
  def handleConfirmOrder(action: ActionEvent): Unit = {
    val tableNumber = Option(tableNumberCombo.getValue).getOrElse("")

    if (tableNumber.isEmpty) {
      errorLabel.setText("Please select a table number")
      return
    }

    val order = MainApp.placeOrder(tableNumber)
    MainApp.showOrderConfirmation(order)
  }

  @FXML
  def handleBack(action: ActionEvent): Unit = {
    MainApp.showCart()
  }
}