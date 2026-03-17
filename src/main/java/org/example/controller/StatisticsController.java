package org.example.controller;

import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.stage.Stage;
import org.example.dao.RequestDao;

import java.net.URL;
import java.util.Map;
import java.util.ResourceBundle;

public class StatisticsController implements Initializable {

    @FXML private Label totalRequestsLabel;
    @FXML private Label pickupCountLabel;
    @FXML private Label cdekCountLabel;
    @FXML private Label podolskCountLabel;
    @FXML private Label totalWeightLabel;
    @FXML private Label totalCostLabel;
    @FXML private Label avgWeightLabel;
    @FXML private Button closeButton;

    private RequestDao requestDao;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        requestDao = new RequestDao();
        loadStatistics();
    }

    private void loadStatistics() {
        // Общее количество заявок
        long totalRequests = requestDao.findAll().size();
        totalRequestsLabel.setText(String.valueOf(totalRequests));

        // Количество по типам
        Map<String, Long> stats = requestDao.getRequestsCountByType();
        pickupCountLabel.setText(String.valueOf(stats.getOrDefault("Pickup", 0L)));
        cdekCountLabel.setText(String.valueOf(stats.getOrDefault("Cdek", 0L)));
        podolskCountLabel.setText(String.valueOf(stats.getOrDefault("Podolsk", 0L)));

        // Вес и стоимость
        int totalWeight = requestDao.getTotalWeight();
        int totalCost = requestDao.getTotalCost();
        double avgWeight = requestDao.getAverageWeightPerRequest();

        totalWeightLabel.setText(totalWeight + " кг");
        totalCostLabel.setText(String.format("%,d руб.", totalCost));
        avgWeightLabel.setText(String.format("%.1f кг", avgWeight));
    }

    @FXML
    public void handleClose() {
        Stage stage = (Stage) closeButton.getScene().getWindow();
        stage.close();
    }
}