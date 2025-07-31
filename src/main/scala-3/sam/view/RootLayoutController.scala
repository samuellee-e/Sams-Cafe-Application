package sam.view

import javafx.event.ActionEvent
import javafx.fxml.FXML
import sam.MainApp

class RootLayoutController {
  @FXML
  def handleClose(action: ActionEvent): Unit = {
    System.exit(0)
  }

  @FXML
  def handleAbout(action: ActionEvent): Unit = {
    val alert = new javafx.scene.control.Alert(javafx.scene.control.Alert.AlertType.INFORMATION)
    alert.setTitle("About Sam's Cafe")
    alert.setHeaderText("Sam's Cafe v1.0")
    alert.setContentText("A comprehensive cafe ordering system with nutritional tracking and personalized recommendations.")
    alert.showAndWait()
  }

  @FXML
  def handleProfile(action: ActionEvent): Unit = {
    if (MainApp.currentUser.isDefined) {
      MainApp.showProfile()
    }
  }

  @FXML
  def handleLogout(action: ActionEvent): Unit = {
    if (MainApp.currentUser.isDefined) {
      MainApp.logout()
    }
  }
}