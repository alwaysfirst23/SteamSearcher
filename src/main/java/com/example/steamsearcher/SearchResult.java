package com.example.steamsearcher;
import javafx.beans.property.*;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

public class SearchResult {
    private final StringProperty friendName = new SimpleStringProperty();
    private final StringProperty steamId = new SimpleStringProperty();
    private final StringProperty itemName = new SimpleStringProperty();
    private final IntegerProperty quantity = new SimpleIntegerProperty();
    private final StringProperty itemType = new SimpleStringProperty();
    private final StringProperty iconUrl = new SimpleStringProperty();

    // Constructors
    public SearchResult() {}

    public SearchResult(String friendName, String steamId, String itemName, int quantity, String itemType, String iconUrl) {
        setFriendName(friendName);
        setSteamId(steamId);
        setItemName(itemName);
        setQuantity(quantity);
        setItemType(itemType);
        setIconUrl(iconUrl);
    }

    // Property getters
    public StringProperty friendNameProperty() { return friendName; }
    public StringProperty steamIdProperty() { return steamId; }
    public StringProperty itemNameProperty() { return itemName; }
    public IntegerProperty quantityProperty() { return quantity; }
    public StringProperty itemTypeProperty() { return itemType; }
    public StringProperty iconUrlProperty() { return iconUrl; }

    // Standard getters
    public String getFriendName() { return friendName.get(); }
    public String getSteamId() { return steamId.get(); }
    public String getItemName() { return itemName.get(); }
    public int getQuantity() { return quantity.get(); }
    public String getItemType() { return itemType.get(); }
    public String getIconUrl() { return iconUrl.get(); }

    // Standard setters
    public void setFriendName(String friendName) { this.friendName.set(friendName); }
    public void setSteamId(String steamId) { this.steamId.set(steamId); }
    public void setItemName(String itemName) { this.itemName.set(itemName); }
    public void setQuantity(int quantity) { this.quantity.set(quantity); }
    public void setItemType(String itemType) { this.itemType.set(itemType); }
    public void setIconUrl(String iconUrl) { this.iconUrl.set(iconUrl); }

    @Override
    public String toString() {
        return "SearchResult{" +
                "friendName=" + getFriendName() +
                ", steamId=" + getSteamId() +
                ", itemName=" + getItemName() +
                ", quantity=" + getQuantity() +
                ", itemType=" + getItemType() +
                ", iconUrl=" + getIconUrl() +
                '}';
    }

    // Utility methods for JavaFX TableView
    public static String getFriendName(SearchResult result) {
        return result != null ? result.getFriendName() : "";
    }

    public static String getSteamId(SearchResult result) {
        return result != null ? result.getSteamId() : "";
    }

    public static String getItemName(SearchResult result) {
        return result != null ? result.getItemName() : "";
    }

    public static Integer getQuantity(SearchResult result) {
        return result != null ? result.getQuantity() : 0;
    }

    public static String getItemType(SearchResult result) {
        return result != null ? result.getItemType() : "";
    }
}
