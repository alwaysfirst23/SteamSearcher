package com.example.steamsearcher;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;

public class SteamInventoryApp extends Application {
    private TextField apiKeyField;
    private TextField steamIdField;
    private TextArea itemsToSearchField;
    private Button searchButton;
    private Button stopButton;
    private ProgressBar progressBar;
    private Label statusLabel;
    private TableView<SearchResult> resultsTable;

    private SteamInventoryService inventoryService;

    @Override
    public void start(Stage primaryStage) throws Exception {
        inventoryService = new SteamInventoryService();

        VBox root = createUI();
        setupBindings();
        setupTable();
        setupEventHandlers();

        primaryStage.setTitle("Steam Inventory Search");
        primaryStage.setScene(new Scene(root, 800, 600));
        primaryStage.setMinWidth(600);
        primaryStage.setMinHeight(400);
        primaryStage.show();
    }

    private VBox createUI() {
        // Создаем все элементы интерфейса
        apiKeyField = new TextField();
        apiKeyField.setPromptText("Введите ваш Steam Web API ключ");

        steamIdField = new TextField();
        steamIdField.setPromptText("Введите ваш SteamID64");


        itemsToSearchField = new TextArea();
        itemsToSearchField.setPromptText("Введите предметы для поиска (каждый с новой строки)\nНапример:\nKnife\nDragon Lore\nAWP");
        itemsToSearchField.setPrefRowCount(5);

        searchButton = new Button("Начать поиск");
        stopButton = new Button("Остановить");

        progressBar = new ProgressBar(0);
        statusLabel = new Label("Готов к работе");

        // Создаем таблицу
        resultsTable = new TableView<>();
        TableColumn<SearchResult, String> friendNameColumn = new TableColumn<>("Друг");
        TableColumn<SearchResult, String> itemNameColumn = new TableColumn<>("Предмет");
        TableColumn<SearchResult, Number> quantityColumn = new TableColumn<>("Количество");
        TableColumn<SearchResult, String> itemTypeColumn = new TableColumn<>("Тип");

        resultsTable.getColumns().addAll(friendNameColumn, itemNameColumn, quantityColumn, itemTypeColumn);

        // Компоновка
        VBox root = new VBox(10);
        root.setPadding(new Insets(10));

        Label titleLabel = new Label("Steam Inventory Search");
        titleLabel.setStyle("-fx-font-size: 18; -fx-font-weight: bold;");

        GridPane inputGrid = new GridPane();
        inputGrid.setHgap(10);
        inputGrid.setVgap(10);
        inputGrid.add(new Label("API Key:"), 0, 0);
        inputGrid.add(apiKeyField, 1, 0);
        inputGrid.add(new Label("SteamID64:"), 0, 1);
        inputGrid.add(steamIdField, 1, 1);

        HBox buttonBox = new HBox(10);
        buttonBox.getChildren().addAll(searchButton, stopButton);

        root.getChildren().addAll(
                titleLabel,
                inputGrid,
                new Label("Предметы для поиска (каждый с новой строки):"),
                itemsToSearchField,
                buttonBox,
                progressBar,
                statusLabel,
                new Label("Результаты поиска:"),
                resultsTable
        );

        VBox.setVgrow(resultsTable, Priority.ALWAYS);

        return root;
    }

    private void setupBindings() {
        inventoryService.apiKeyProperty().bind(apiKeyField.textProperty());
        inventoryService.steamIdProperty().bind(steamIdField.textProperty());
        progressBar.progressProperty().bind(inventoryService.progressProperty());
        statusLabel.textProperty().bind(inventoryService.statusMessageProperty());

        searchButton.disableProperty().bind(inventoryService.isSearchingProperty());
        stopButton.disableProperty().bind(inventoryService.isSearchingProperty().not());
    }

    private void setupTable() {
        TableColumn<SearchResult, String> friendNameColumn = (TableColumn<SearchResult, String>) resultsTable.getColumns().get(0);
        TableColumn<SearchResult, String> itemNameColumn = (TableColumn<SearchResult, String>) resultsTable.getColumns().get(1);
        TableColumn<SearchResult, Number> quantityColumn = (TableColumn<SearchResult, Number>) resultsTable.getColumns().get(2);
        TableColumn<SearchResult, String> itemTypeColumn = (TableColumn<SearchResult, String>) resultsTable.getColumns().get(3);

        friendNameColumn.setCellValueFactory(cellData -> cellData.getValue().friendNameProperty());
        itemNameColumn.setCellValueFactory(cellData -> cellData.getValue().itemNameProperty());
        quantityColumn.setCellValueFactory(cellData -> cellData.getValue().quantityProperty());
        itemTypeColumn.setCellValueFactory(cellData -> cellData.getValue().itemTypeProperty());

        // Устанавливаем ширину колонок
        friendNameColumn.setPrefWidth(150);
        itemNameColumn.setPrefWidth(300);
        quantityColumn.setPrefWidth(80);
        itemTypeColumn.setPrefWidth(100);

        resultsTable.setItems(inventoryService.getSearchResults());
    }

    private void setupEventHandlers() {
        searchButton.setOnAction(e -> handleSearch());
        stopButton.setOnAction(e -> handleStop());
    }

    private void handleSearch() {
        if (apiKeyField.getText().isEmpty() || steamIdField.getText().isEmpty()) {
            showAlert("Ошибка", "Заполните API Key и SteamID64", Alert.AlertType.ERROR);
            return;
        }

        String[] items = itemsToSearchField.getText().split("\\n");
        java.util.List<String> targetItems = new java.util.ArrayList<>();
        for (String item : items) {
            if (!item.trim().isEmpty()) {
                targetItems.add(item.trim());
            }
        }

        if (targetItems.isEmpty()) {
            targetItems.add("Knife"); // предмет по умолчанию
        }

        inventoryService.createSearchService(targetItems, 730, "2").start();
    }

    private void handleStop() {
        inventoryService.stopSearch();
    }

    private void showAlert(String title, String message, Alert.AlertType type) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }


    @Override
    public void stop() throws Exception {
        if (inventoryService != null) {
            inventoryService.dispose();
        }
        super.stop();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
