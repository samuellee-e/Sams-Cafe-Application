package sam

import javafx.fxml.FXMLLoader
import scalafx.application.JFXApp3
import scalafx.application.JFXApp3.PrimaryStage
import scalafx.scene.Scene
import scalafx.Includes.*
import scalafx.collections.ObservableBuffer
import scalafx.stage.Modality.ApplicationModal
import scalafx.stage.Stage
import sam.model.*
import sam.view.*
import java.net.URL

object MainApp extends JFXApp3:
  var rootPane: Option[javafx.scene.layout.BorderPane] = None
  var currentUser: Option[User] = None

  // Data collections
  val users: ObservableBuffer[User] = ObservableBuffer()
  val meals: ObservableBuffer[Meal] = ObservableBuffer()
  val cart: ObservableBuffer[CartItem] = ObservableBuffer()
  val orders: ObservableBuffer[Order] = ObservableBuffer()

  override def start(): Unit = {
    initializeData()

    val rootLayoutResource: URL = getClass.getResource("/sam/view/RootLayout.fxml")
    val loader = new FXMLLoader(rootLayoutResource)
    val rootLayout = loader.load[javafx.scene.layout.BorderPane]()
    rootPane = Option(loader.getRoot[javafx.scene.layout.BorderPane]())

    stage = new PrimaryStage():
      title = "Sam's Cafe"
      scene = new Scene():
        root = rootLayout
        stylesheets += getClass.getResource("/sam/view/Styles.css").toExternalForm

    showLogin()
  }

  private def initializeData(): Unit = {
    users ++= User.sampleUsers
    meals ++= Meal.sampleMeals
  }

  def showLogin(): Unit = {
    loadView("/sam/view/Login.fxml")
  }

  def showFoodCatalog(): Unit = {
    loadView("/sam/view/FoodCatalog.fxml")
  }

  def showMealDetail(meal: Meal): Unit = {
    val loader = loadViewWithController("/sam/view/MealDetail.fxml")
    val controller = loader.getController[MealDetailController]()
    controller.setMeal(meal)
  }

  def showCart(): Unit = {
    loadView("/sam/view/Cart.fxml")
  }

  def showConfirmOrder(): Unit = {
    loadView("/sam/view/ConfirmOrder.fxml")
  }

  def showOrderConfirmation(order: Order): Unit = {
    val loader = loadViewWithController("/sam/view/OrderConfirmation.fxml")
    val controller = loader.getController[OrderConfirmationController]()
    controller.setOrder(order)
  }

  def showProfile(): Unit = {
    loadView("/sam/view/CustomerProfile.fxml")
  }

  private def loadView(resourcePath: String): Unit = {
    val resource = getClass.getResource(resourcePath)
    val loader = new FXMLLoader(resource)
    val pane = loader.load[javafx.scene.layout.AnchorPane]()
    rootPane.foreach(_.setCenter(pane))
  }

  private def loadViewWithController(resourcePath: String): FXMLLoader = {
    val resource = getClass.getResource(resourcePath)
    val loader = new FXMLLoader(resource)
    val pane = loader.load[javafx.scene.layout.AnchorPane]()
    rootPane.foreach(_.setCenter(pane))
    loader
  }

  def addToCart(meal: Meal, quantity: Int = 1): Unit = {
    cart.find(_.meal.id == meal.id) match {
      case Some(existingItem) =>
        existingItem.quantity.value += quantity
      case None =>
        cart += CartItem(meal, quantity)
    }
  }

  def removeFromCart(mealId: String): Unit = {
    cart.removeAll(cart.filter(_.meal.id == mealId))
  }

  def clearCart(): Unit = {
    cart.clear()
  }

  def login(email: String, password: String): Boolean = {
    users.find(u => u.email == email && u.password == password) match {
      case Some(user) =>
        currentUser = Some(user)
        true
      case None =>
        false
    }
  }

  def logout(): Unit = {
    currentUser = None
    clearCart()
    showLogin()
  }

  def placeOrder(tableNumber: String): Order = {
    val order = Order(
      id = s"ORD${System.currentTimeMillis()}",
      user = currentUser.get,
      items = cart.toList,
      tableNumber = tableNumber,
      timestamp = java.time.LocalDateTime.now(),
      status = "Preparing"
    )
    orders += order
    clearCart()
    order
  }

  def showOrderDetails(order: Order): Unit = {
    val loader = loadViewWithController("/sam/view/OrderDetails.fxml")
    val controller = loader.getController[OrderDetailsController]()
    controller.setOrder(order)
  }
