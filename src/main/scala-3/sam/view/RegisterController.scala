package sam.view

import javafx.event.ActionEvent
import javafx.fxml.FXML
import javafx.scene.control.*
import sam.MainApp

class RegisterController {
  @FXML private var nameField: TextField = _
  @FXML private var emailField: TextField = _
  @FXML private var passwordField: PasswordField = _
  @FXML private var confirmPasswordField: PasswordField = _
  @FXML private var ageField: TextField = _
  @FXML private var heightField: TextField = _
  @FXML private var weightField: TextField = _
  @FXML private var errorLabel: Label = _
  @FXML private var successLabel: Label = _

  @FXML
  def initialize(): Unit = {
    errorLabel.setText("")
    successLabel.setText("")
  }

  @FXML
  def handleRegister(action: ActionEvent): Unit = {
    errorLabel.setText("")
    successLabel.setText("")

    val name = nameField.getText.trim
    val email = emailField.getText.trim
    val password = passwordField.getText
    val confirmPassword = confirmPasswordField.getText
    val ageText = ageField.getText.trim
    val heightText = heightField.getText.trim
    val weightText = weightField.getText.trim

    // Validation
    if (name.isEmpty || email.isEmpty || password.isEmpty || ageText.isEmpty || heightText.isEmpty || weightText.isEmpty) {
      errorLabel.setText("All fields are required")
      return
    }

    if (password != confirmPassword) {
      errorLabel.setText("Passwords do not match")
      return
    }

    if (password.length < 6) {
      errorLabel.setText("Password must be at least 6 characters")
      return
    }

    val age = try { ageText.toInt } catch { case _: NumberFormatException =>
      errorLabel.setText("Please enter a valid age")
      return
    }

    val height = try { heightText.toDouble } catch { case _: NumberFormatException =>
      errorLabel.setText("Please enter a valid height in cm")
      return
    }

    val weight = try { weightText.toDouble } catch { case _: NumberFormatException =>
      errorLabel.setText("Please enter a valid weight in kg")
      return
    }

    if (age < 13 || age > 120) {
      errorLabel.setText("Age must be between 13 and 120")
      return
    }

    if (height < 100 || height > 250) {
      errorLabel.setText("Height must be between 100 and 250 cm")
      return
    }

    if (weight < 30 || weight > 300) {
      errorLabel.setText("Weight must be between 30 and 300 kg")
      return
    }

    if (MainApp.register(email, password, name, age, height, weight)) {
      successLabel.setText("Registration successful! You can now login.")
      clearFields()
    } else {
      errorLabel.setText("Registration failed. Email may already exist.")
    }
  }

  private def clearFields(): Unit = {
    nameField.clear()
    emailField.clear()
    passwordField.clear()
    confirmPasswordField.clear()
    ageField.clear()
    heightField.clear()
    weightField.clear()
  }

  @FXML
  def handleBackToLogin(action: ActionEvent): Unit = {
    MainApp.showLogin()
  }

  @FXML
  def handleBackToWelcome(action: ActionEvent): Unit = {
    MainApp.showWelcome()
  }
}