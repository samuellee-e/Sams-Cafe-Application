package sam.view

import javafx.event.ActionEvent
import javafx.fxml.FXML
import javafx.scene.control.Label
import sam.MainApp
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

class WelcomeController {
  @FXML private var welcomeLabel: Label = _
  @FXML private var dateTimeLabel: Label = _

  @FXML
  def initialize(): Unit = {
    welcomeLabel.setText("Welcome to Sam's Cafe")
    updateDateTime()

    // Update time every second
    val timeline = new javafx.animation.Timeline(
      new javafx.animation.KeyFrame(
        javafx.util.Duration.seconds(1),
        _ => updateDateTime()
      )
    )
    timeline.setCycleCount(javafx.animation.Animation.INDEFINITE)
    timeline.play()
  }

  private def updateDateTime(): Unit = {
    val now = LocalDateTime.now()
    val formatter = DateTimeFormatter.ofPattern("EEEE, MMMM dd, yyyy - HH:mm:ss")
    dateTimeLabel.setText(now.format(formatter))
  }

  @FXML
  def handleLogin(action: ActionEvent): Unit = {
    MainApp.showLogin()
  }

  @FXML
  def handleRegister(action: ActionEvent): Unit = {
    MainApp.showRegister()
  }

  @FXML
  def handleAdminLogin(action: ActionEvent): Unit = {
    MainApp.showAdminLogin()
  }
}