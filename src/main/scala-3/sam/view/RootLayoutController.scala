package sam.view

import javafx.event.ActionEvent
import javafx.fxml.FXML
import sam.MainApp

@FXML
class RootLayoutController():
  @FXML
  def handleClose(action: ActionEvent): Unit =
    System.exit(0)

  @FXML
  def handleAbout(action: ActionEvent): Unit =
    MainApp.showAbout()