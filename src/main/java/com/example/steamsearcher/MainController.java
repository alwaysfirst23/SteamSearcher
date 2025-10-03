package com.example.steamsearcher;

// MainController.java
import javafx.concurrent.Service;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.concurrent.WorkerStateEvent;
import javafx.event.EventHandler;

import java.util.Arrays;
import java.util.List;

public class MainController {
    @FXML private TextField apiKeyField;
    @FXML private TextField steamIdField;
    @FXML private TextArea itemsToSearchField;
    @FXML private Button searchButton;
    @FXML private Button stopButton;
    @FXML private ProgressBar progressBar;
    @FXML private Label statusLabel;

    @FXML private TableView<SearchResult> resultsTable;
    @FXML private TableColumn<SearchResult, String> friendNameColumn;
    @FXML private TableColumn<SearchResult, String> itemNameColumn;
    @FXML private TableColumn<SearchResult, Number> quantityColumn;
    @FXML private TableColumn<SearchResult, String> itemTypeColumn;

    private SteamInventoryService inventoryService;
    private Service<Void> currentSearchService;

    public void initialize() {
        inventoryService = new SteamInventoryService();
        setupBindings();
        setupTable();
    }

    private void setupBindings() {
        // Привязка свойств UI к сервису
        inventoryService.apiKeyProperty().bind(apiKeyField.textProperty());
        inventoryService.steamIdProperty().bind(steamIdField.textProperty());
        progressBar.progressProperty().bind(inventoryService.progressProperty());
        statusLabel.textProperty().bind(inventoryService.statusMessageProperty());

        searchButton.disableProperty().bind(inventoryService.isSearchingProperty());
        stopButton.disableProperty().bind(inventoryService.isSearchingProperty().not());
    }

    private void setupTable() {
        friendNameColumn.setCellValueFactory(new PropertyValueFactory<>("friendName"));
        itemNameColumn.setCellValueFactory(new PropertyValueFactory<>("itemName"));
        quantityColumn.setCellValueFactory(new PropertyValueFactory<>("quantity"));
        itemTypeColumn.setCellValueFactory(new PropertyValueFactory<>("itemType"));

        resultsTable.setItems(inventoryService.getSearchResults());
    }

    @FXML
    private void handleSearch() {
        if (!validateInput()) {
            return;
        }

        List<String> targetItems = Arrays.asList(
                itemsToSearchField.getText().split("\\n")
        );

        currentSearchService = inventoryService.createSearchService(targetItems, 730, "2");

        currentSearchService.setOnSucceeded(new EventHandler<WorkerStateEvent>() {
            @Override
            public void handle(WorkerStateEvent event) {
                showAlert("Поиск завершен",
                        "Найдено " + inventoryService.getSearchResults().size() + " предметов",
                        Alert.AlertType.INFORMATION);
            }
        });

        currentSearchService.setOnFailed(new EventHandler<WorkerStateEvent>() {
            @Override
            public void handle(WorkerStateEvent event) {
                showAlert("Ошибка",
                        "Произошла ошибка при поиске: " + event.getSource().getException().getMessage(),
                        Alert.AlertType.ERROR);
            }
        });

        currentSearchService.start();
    }

    @FXML
    private void handleStop() {
        if (currentSearchService != null) {
            currentSearchService.cancel();
        }
        inventoryService.stopSearch();
    }

    @FXML
    private void handleClearResults() {
        inventoryService.getSearchResults().clear();
    }

    private boolean validateInput() {
        if (apiKeyField.getText().isEmpty()) {
            showAlert("Ошибка", "Введите API ключ Steam", Alert.AlertType.ERROR);
            return false;
        }

        if (steamIdField.getText().isEmpty()) {
            showAlert("Ошибка", "Введите SteamID64", Alert.AlertType.ERROR);
            return false;
        }

        if (itemsToSearchField.getText().isEmpty()) {
            showAlert("Ошибка", "Введите предметы для поиска", Alert.AlertType.ERROR);
            return false;
        }

        return true;
    }

    private void showAlert(String title, String message, Alert.AlertType type) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
