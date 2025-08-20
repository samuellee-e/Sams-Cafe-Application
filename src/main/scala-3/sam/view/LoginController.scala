package sam.view

import javafx.event.ActionEvent
import javafx.fxml.FXML
import javafx.scene.control.{TextField, PasswordField, Label}
import sam.MainApp

class LoginController {
  @FXML private var emailField: TextField = _
  @FXML private var passwordField: PasswordField = _
  @FXML private var errorLabel: Label = _

  @FXML
  def initialize(): Unit = {
    errorLabel.setText("")
    // Pre-fill for demo purposes
    emailField.setText("sam@gmail.com")
    passwordField.setText("123456")
  }

  @FXML
  def handleLogin(action: ActionEvent): Unit = {
    val email = emailField.getText.trim
    val password = passwordField.getText

    if (email.isEmpty || password.isEmpty) {
      errorLabel.setText("All fields are required")
      return
    }

    if (MainApp.login(email, password)) {
      MainApp.showFoodCatalog()
    } else {
      errorLabel.setText("Invalid email or password")
    }
  }

  @FXML
  def handleRegister(action: ActionEvent): Unit = {
    MainApp.showRegister()
  }

  @FXML
  def handleBackToWelcome(action: ActionEvent): Unit = {
    MainApp.showWelcome()
  }
}