package sam

import javafx.fxml.FXMLLoader
import scalafx.application.JFXApp3
import scalafx.application.JFXApp3.PrimaryStage
import scalafx.scene.Scene
import scalafx.Includes.*
import scalafx.collections.ObservableBuffer
import scalafx.stage.Modality.ApplicationModal
import scalafx.stage.Stage
import sam.model.Food
import sam.view.{AboutController, WelcomeController}
import java.net.URL

object MainApp extends JFXApp3:
  var rootPane: Option[javafx.scene.layout.BorderPane] = None
  val myfood: ObservableBuffer[Food] = ObservableBuffer() //empty collection
  override def start(): Unit = {
    val rootLayoutResource: URL = getClass.getResource("/sam/view/RootLayout.fxml")
    val loader = new FXMLLoader(rootLayoutResource)
    val rootLayout = loader.load[javafx.scene.layout.BorderPane]()
    rootPane = Option(loader.getRoot[javafx.scene.layout.BorderPane]()) //initialize
    stage = new PrimaryStage():
      title = "Sam"
      scene = new Scene():
        root = rootLayout
    showWelcome() //first window
  }

  def showWelcome(): Unit =
    val welcome = getClass.getResource("/sam/view/Welcome.fxml")
    val loader = new FXMLLoader(welcome)
    val pane =loader.load[javafx.scene.layout.AnchorPane]()
    rootPane.foreach((_.setCenter(pane)))

  def showMainWindow(): Unit =
    val welcome = getClass.getResource("/sam/view/MainWindow.fxml")
    val loader = new FXMLLoader(welcome)
    val pane = loader.load[javafx.scene.layout.AnchorPane]()
    rootPane.foreach((_.setCenter(pane)))

  def showAbout(): Boolean =
    val about = getClass.getResource("/sam/view/About.fxml")
    val loader = new FXMLLoader(about)
    loader.load()
    val pane = loader.getRoot[javafx.scene.layout.AnchorPane]()
    val mywindow = new Stage():
      initOwner(stage)
      initModality(ApplicationModal)
      title = "About"
      scene = new Scene():
        root = pane
    val ctrl = loader.getController[AboutController]()
    ctrl.stage = Option(mywindow)
    mywindow.showAndWait() //pop up
    ctrl.okClicked


