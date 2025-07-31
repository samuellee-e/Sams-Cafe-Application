package sam.view

import javafx.event.ActionEvent
import javafx.fxml.FXML
import sam.MainApp
import sam.model.Food
import scalafx.Includes.*
@FXML
class MainWindowController:
  @FXML
  private var foodTableView: javafx.scene.control.TableView[Food] = null
  @FXML
  private var nameTableColumn: javafx.scene.control.TableColumn[Food, String] = null
  @FXML
  private var priceTableColumn: javafx.scene.control.TableColumn[Food, Double] = null
  @FXML
  private var foodNameLabel: javafx.scene.control.Label = null
  @FXML
  private var foodPriceLabel: javafx.scene.control.Label = null

  @FXML
  private var nametext: javafx.scene.control.TextField = null
  @FXML
  private var pricetext: javafx.scene.control.TextField = null

  def initialize(): Unit =
    foodTableView.items = MainApp.myfood
    nameTableColumn.cellValueFactory = _.value.name
    priceTableColumn.cellValueFactory = _.value.price

  @FXML
  def handleNew(action: ActionEvent): Unit =
    MainApp.myfood += new Food(nametext.text.value, pricetext.text.value.toDouble)

  @FXML
  def handleEdit(action: ActionEvent): Unit =
    val food = foodTableView.selectionModel.value.selectedItem.value
    food.name.value = nametext.text.value
    food.price.value = pricetext.text.value.toDouble

  @FXML
  def handleDelete(action: ActionEvent): Unit = {
    val index = foodTableView.selectionModel.value.selectedIndex.value
    MainApp.myfood.remove(index)
  }

  @FXML
  def handleBack(action: ActionEvent): Unit =
    MainApp.showWelcome()