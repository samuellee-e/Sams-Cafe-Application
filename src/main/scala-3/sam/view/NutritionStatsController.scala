package sam.view

import javafx.event.ActionEvent
import javafx.fxml.FXML
import javafx.scene.chart.{LineChart, NumberAxis, CategoryAxis}
import javafx.scene.control.*
import sam.MainApp
import sam.model.StatsCalculator
import scalafx.Includes.*

class NutritionStatsController {
  @FXML private var totalOrdersLabel: Label = _
  @FXML private var totalCaloriesLabel: Label = _
  @FXML private var avgCaloriesLabel: Label = _
  @FXML private var totalProteinLabel: Label = _
  @FXML private var totalFatLabel: Label = _
  @FXML private var totalCarbsLabel: Label = _
  @FXML private var healthScoreLabel: Label = _
  @FXML private var healthScoreBar: ProgressBar = _
  @FXML private var nutritionChart: LineChart[String, Number] = _

  @FXML
  def initialize(): Unit = {
    loadNutritionStats()
  }

  private def loadNutritionStats(): Unit = {
    MainApp.currentUser.flatMap(_.id).foreach { userId =>
      val stats = StatsCalculator.calculateUserNutritionStats(userId)

      totalOrdersLabel.setText(stats.totalOrders.toString)
      totalCaloriesLabel.setText(f"${stats.totalCalories}%,d kcal")
      avgCaloriesLabel.setText(f"${stats.averageCaloriesPerMeal}%.0f kcal/meal")
      totalProteinLabel.setText(f"${stats.totalProtein}g")
      totalFatLabel.setText(f"${stats.totalFat}g")
      totalCarbsLabel.setText(f"${stats.totalCarbs}g")
      healthScoreLabel.setText(f"${stats.healthScore}%.0f/100")

      // Update health score progress bar
      healthScoreBar.setProgress(stats.healthScore / 100.0)

      // Color code health score
      if (stats.healthScore >= 80) {
        healthScoreLabel.getStyleClass.removeAll("poor-health", "average-health")
        healthScoreLabel.getStyleClass.add("good-health")
        healthScoreBar.getStyleClass.removeAll("poor-health", "average-health")
        healthScoreBar.getStyleClass.add("good-health")
      } else if (stats.healthScore >= 60) {
        healthScoreLabel.getStyleClass.removeAll("poor-health", "good-health")
        healthScoreLabel.getStyleClass.add("average-health")
        healthScoreBar.getStyleClass.removeAll("poor-health", "good-health")
        healthScoreBar.getStyleClass.add("average-health")
      } else {
        healthScoreLabel.getStyleClass.removeAll("good-health", "average-health")
        healthScoreLabel.getStyleClass.add("poor-health")
        healthScoreBar.getStyleClass.removeAll("good-health", "average-health")
        healthScoreBar.getStyleClass.add("poor-health")
      }

      // Setup nutrition chart
      setupNutritionChart(stats)
    }
  }

  private def setupNutritionChart(stats: sam.model.NutritionStats): Unit = {
    if (stats.totalOrders > 0) {
      val series = new javafx.scene.chart.XYChart.Series[String, Number]()
      series.setName("Daily Nutrition Intake")

      // This is a simplified chart - in a real app, you'd track daily data
      series.getData.add(new javafx.scene.chart.XYChart.Data("Calories", stats.averageCaloriesPerMeal))
      series.getData.add(new javafx.scene.chart.XYChart.Data("Protein (x10)", stats.totalProtein.toDouble / stats.totalOrders * 10))
      series.getData.add(new javafx.scene.chart.XYChart.Data("Fat (x10)", stats.totalFat.toDouble / stats.totalOrders * 10))
      series.getData.add(new javafx.scene.chart.XYChart.Data("Carbs (x5)", stats.totalCarbs.toDouble / stats.totalOrders * 5))

      nutritionChart.getData.clear()
      nutritionChart.getData.add(series)
    }
  }

  @FXML
  def handleRefresh(action: ActionEvent): Unit = {
    loadNutritionStats()
  }

  @FXML
  def handleBack(action: ActionEvent): Unit = {
    MainApp.showProfile()
  }
}