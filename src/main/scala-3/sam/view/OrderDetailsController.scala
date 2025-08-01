package sam.view

import javafx.fxml.FXML
import javafx.scene.control.{Button, Label, ListView}
import sam.model.Order
import sam.MainApp
import scalafx.Includes.*
class OrderDetailsController {
  @FXML private var orderIdLabel: Label = _
  @FXML private var tableNumberLabel: Label = _
  @FXML private var timestampLabel: Label = _
  @FXML private var statusLabel: Label = _
  @FXML private var totalLabel: Label = _
  @FXML private var itemsListView: ListView[String] = _
  @FXML private var dateLabel: Label = _
  @FXML private var timeLabel: Label = _
  @FXML private var nutritionLabel: Label = _


  private var currentOrder: Order = _

  def setOrder(order: Order): Unit = {
    currentOrder = order
    val dateTime = order.timestamp
    orderIdLabel.text = s"Order ID: ${order.id}"
    dateLabel.setText(s"Date: ${dateTime.toLocalDate}")
    timeLabel.setText(s"Time: ${dateTime.toLocalTime.withNano(0)}")
    tableNumberLabel.setText(s"Table: ${order.tableNumber}")
    statusLabel.setText(s"Status: ${order.status}")
    totalLabel.setText(f"Total: $$${order.totalPrice}%.2f")

    itemsListView.items.value.clear()

    var totalCalories = 0
    var totalProtein = 0
    var totalFat = 0
    var totalCarbs = 0

    order.items.foreach { item =>
      val m = item.meal
      val q = item.quantity.value
      totalCalories += m.calories * q
      totalProtein += m.protein * q
      totalFat += m.fat * q
      totalCarbs += m.carbs * q

      val itemText = f"${m.name} x$q - $$${item.totalPrice}%.2f"
      itemsListView.getItems.add(itemText)
    }

    nutritionLabel.setText(
      s"🎉 Congratulations! You have consumed ${totalCalories} kcal, " +
        s"${totalProtein}g protein, ${totalFat}g fat, ${totalCarbs}g carbs!"
    )
  }


  @FXML
  def handleBack(): Unit = {
    MainApp.showProfile()
  }
}
