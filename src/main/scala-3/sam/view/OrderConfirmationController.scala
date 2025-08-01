package sam.view

import javafx.event.ActionEvent
import javafx.fxml.FXML
import javafx.scene.control.Label
import sam.MainApp
import sam.model.Order
import java.time.format.DateTimeFormatter

class OrderConfirmationController {
  @FXML private var orderNumberLabel: Label = _
  @FXML private var tableNumberLabel: Label = _
  @FXML private var timestampLabel: Label = _
  @FXML private var statusLabel: Label = _

  def setOrder(order: Order): Unit = {
    orderNumberLabel.setText(order.id)
    tableNumberLabel.setText(order.tableNumber)
    timestampLabel.setText(order.timestamp.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")))
    statusLabel.setText(order.status)
  }

  @FXML
  def handleNewOrder(action: ActionEvent): Unit = {
    MainApp.showFoodCatalog()
  }

  @FXML
  def handleProfile(action: ActionEvent): Unit = {
    MainApp.showProfile()
  }
}
