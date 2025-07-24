package sam.view

import javafx.fxml.FXML
import sam.MainApp

@FXML
class WelcomeController():

  @FXML
  def handleStart(): Unit =
    //call the main window
    MainApp.showMainWindow()