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
import sam.util.{Database, UserTable, MealTable}
import java.net.URL
import java.time.LocalDateTime

object MainApp extends JFXApp3:
  var rootPane: Option[javafx.scene.layout.BorderPane] = None
  var currentUser: Option[User] = None
  var currentAdmin: Option[Admin] = None

  // Data collections
  val users: ObservableBuffer[User] = ObservableBuffer()
  val meals: ObservableBuffer[Meal] = ObservableBuffer()
  val cart: ObservableBuffer[CartItem] = ObservableBuffer()
  val orders: ObservableBuffer[Order] = ObservableBuffer()

  override def start(): Unit = {
    // Initialize database
    Database.setupDB()

    // Load initial data
    initializeData()

    val rootLayoutResource: URL = getClass.getResource("/sam/view/RootLayout.fxml")
    val loader = new FXMLLoader(rootLayoutResource)
    val rootLayout = loader.load[javafx.scene.layout.BorderPane]()
    rootPane = Option(loader.getRoot[javafx.scene.layout.BorderPane]())

    stage = new PrimaryStage():
      title = "Sam's Cafe - Premium Dining Experience"
      scene = new Scene():
        root = rootLayout
        stylesheets += getClass.getResource("/sam/view/Styles.css").toExternalForm

    showWelcome()
  }

  private def initializeData(): Unit = {
    // Insert sample data if tables are empty
    if (User.getAllUsers.isEmpty) {
      UserTable.insertSampleData()
    }
    if (Meal.getAllMeals.isEmpty) {
      MealTable.insertSampleData()
    }

    // Load data into observable buffers
    users ++= User.getAllUsers
    meals ++= Meal.getAllMeals
  }

  def showWelcome(): Unit = {
    loadView("/sam/view/Welcome.fxml")
  }

  def showLogin(): Unit = {
    loadView("/sam/view/Login.fxml")
  }

  def showRegister(): Unit = {
    loadView("/sam/view/Register.fxml")
  }

  def showAdminLogin(): Unit = {
    loadView("/sam/view/AdminLogin.fxml")
  }

  def showAdminDashboard(): Unit = {
    loadView("/sam/view/AdminDashboard.fxml")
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

  def showBMITracker(): Unit = {
    loadView("/sam/view/BMITracker.fxml")
  }

  def showNutritionStats(): Unit = {
    loadView("/sam/view/NutritionStats.fxml")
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
    User.authenticate(email, password) match {
      case Some(user) =>
        currentUser = Some(user.copy(lastLogin = Some(LocalDateTime.now())))
        currentUser.get.save() // Update last login
        true
      case None =>
        false
    }
  }

  def adminLogin(email: String, password: String): Boolean = {
    Admin.authenticate(email, password) match {
      case Some(admin) =>
        currentAdmin = Some(admin)
        true
      case None =>
        false
    }
  }

  def register(email: String, password: String, name: String, age: Int, height: Double, weight: Double): Boolean = {
    User.register(email, password, name, age, height, weight) match {
      case scala.util.Success(user) =>
        users += user
        true
      case scala.util.Failure(_) =>
        false
    }
  }

  def logout(): Unit = {
    currentUser = None
    currentAdmin = None
    clearCart()
    showWelcome()
  }

  def placeOrder(tableNumber: String): Order = {
    val order = Order(
      id = s"ORD${System.currentTimeMillis()}",
      user = currentUser.get,
      items = cart.toList,
      tableNumber = tableNumber,
      timestamp = LocalDateTime.now(),
      status = "Preparing"
    )
    order.save() // Save to database
    orders += order
    clearCart()
    order
  }

  def showOrderDetails(order: Order): Unit = {
    val loader = loadViewWithController("/sam/view/OrderDetails.fxml")
    val controller = loader.getController[OrderDetailsController]()
    controller.setOrder(order)
  }