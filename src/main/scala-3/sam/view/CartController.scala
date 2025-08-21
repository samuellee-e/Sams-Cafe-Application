package sam.view

import javafx.event.ActionEvent
import javafx.fxml.FXML
import javafx.scene.control.*
import javafx.scene.layout.VBox
import javafx.geometry.{Insets, Pos}
import sam.MainApp
import sam.model.CartItem
import scalafx.Includes.*

class CartController {
  @FXML private var cartItemsContainer: VBox = _
  @FXML private var totalPriceLabel: Label = _
  @FXML private var totalCaloriesLabel: Label = _
  @FXML private var totalProteinLabel: Label = _
  @FXML private var totalFatLabel: Label = _
  @FXML private var totalCarbsLabel: Label = _

  @FXML
  def initialize(): Unit = {
    updateCartDisplay()

    // Listen for cart changes
    MainApp.cart.onChange { (_, _) =>
      updateCartDisplay()
    }
  }

  private def updateCartDisplay(): Unit = {
    cartItemsContainer.getChildren.clear()

    if (MainApp.cart.isEmpty) {
      val emptyLabel = new Label("Your cart is empty")
      emptyLabel.getStyleClass.add("empty-cart")
      cartItemsContainer.getChildren.add(emptyLabel)
    } else {
      MainApp.cart.foreach { item =>
        cartItemsContainer.getChildren.add(createCartItemCard(item))
      }
    }

    updateTotals()
  }

  private def createCartItemCard(item: CartItem): VBox = {
    val card = new VBox()
    card.setSpacing(10)
    card.setPadding(new Insets(15))
    card.getStyleClass.add("cart-item-card")

    val nameLabel = new Label(item.meal.name)
    nameLabel.getStyleClass.add("cart-item-name")

    val priceLabel = new Label(f"$$${item.meal.price}%.2f each")

    val quantitySpinner = new Spinner[Integer](1, 10, item.quantity.value)
    quantitySpinner.getStyleClass.add("quantity-spinner-elegant")
    quantitySpinner.valueProperty().addListener((_, _, newValue) => {
      item.quantity.value = newValue.intValue()
      updateCartDisplay()
    })

    val nutritionLabel = new Label(s"${item.totalCalories} cal | ${item.totalProtein}g protein")

    val removeButton = new Button("Remove")
    removeButton.getStyleClass.add("remove-btn")
    removeButton.setOnAction(_ => {
      MainApp.removeFromCart(item.meal.id)
    })

    card.getChildren.addAll(nameLabel, priceLabel, quantitySpinner, nutritionLabel, removeButton)
    card
  }

  private def updateTotals(): Unit = {
    val totalPrice = MainApp.cart.map(_.totalPrice).sum
    val totalCalories = MainApp.cart.map(_.totalCalories).sum
    val totalProtein = MainApp.cart.map(_.totalProtein).sum
    val totalFat = MainApp.cart.map(_.totalFat).sum
    val totalCarbs = MainApp.cart.map(_.totalCarbs).sum

    totalPriceLabel.setText(f"$$${totalPrice}%.2f")
    totalCaloriesLabel.setText(s"${totalCalories}")
    totalProteinLabel.setText(s"${totalProtein}g")
    totalFatLabel.setText(s"${totalFat}g")
    totalCarbsLabel.setText(s"${totalCarbs}g")
  }

  @FXML
  def handleContinueShopping(action: ActionEvent): Unit = {
    MainApp.showFoodCatalog()
  }

  @FXML
  def handleConfirmOrder(action: ActionEvent): Unit = {
    if (MainApp.cart.nonEmpty) {
      MainApp.showConfirmOrder()
    }
  }
}