package com.example.steamsearcher;

// SteamInventoryResponse.java
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import java.util.List;

public class SteamInventoryResponse {
    private ObservableList<SteamItem> assets = FXCollections.observableArrayList();
    private ObservableList<SteamItemDescription> descriptions = FXCollections.observableArrayList(); // Изменили на List

    // getters and setters
    public ObservableList<SteamItem> getAssets() { return assets; }
    public void setAssets(List<SteamItem> assets) {
        this.assets.clear();
        this.assets.addAll(assets);
    }

    public ObservableList<SteamItemDescription> getDescriptions() { return descriptions; }
    public void setDescriptions(List<SteamItemDescription> descriptions) {
        this.descriptions.clear();
        this.descriptions.addAll(descriptions);
    }
}
