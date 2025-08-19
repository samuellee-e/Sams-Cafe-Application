package sam.view

import javafx.event.ActionEvent
import javafx.fxml.FXML
import javafx.scene.control.{TextField, PasswordField, Label}
import sam.MainApp

class AdminLoginController {
  @FXML private var emailField: TextField = _
  @FXML private var passwordField: PasswordField = _
  @FXML private var errorLabel: Label = _

  @FXML
  def initialize(): Unit = {
    errorLabel.setText("")
    // Pre-fill for demo purposes
    emailField.setText("admin@samscafe.com")
    passwordField.setText("admin123")
  }

  @FXML
  def handleAdminLogin(action: ActionEvent): Unit = {
    val email = emailField.getText.trim
    val password = passwordField.getText

    if (email.isEmpty || password.isEmpty) {
      errorLabel.setText("All fields are required")
      return
    }

    if (MainApp.adminLogin(email, password)) {
      MainApp.showAdminDashboard()
    } else {
      errorLabel.setText("Invalid admin credentials")
    }
  }

  @FXML
  def handleBackToWelcome(action: ActionEvent): Unit = {
    MainApp.showWelcome()
  }
}