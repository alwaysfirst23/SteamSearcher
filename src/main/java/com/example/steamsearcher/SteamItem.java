package com.example.steamsearcher;

// SteamItem.java
import javafx.beans.property.*;

public class SteamItem {
    private final LongProperty id = new SimpleLongProperty();
    private final LongProperty classid = new SimpleLongProperty();
    private final LongProperty instanceid = new SimpleLongProperty();
    private final IntegerProperty amount = new SimpleIntegerProperty();
    private final StringProperty market_hash_name = new SimpleStringProperty();
    private final StringProperty icon_url = new SimpleStringProperty();
    private final IntegerProperty appid = new SimpleIntegerProperty(); // ДОБАВИЛИ ЭТО ПОЛЕ

    // Property getters
    public LongProperty idProperty() { return id; }
    public LongProperty classidProperty() { return classid; }
    public LongProperty instanceidProperty() { return instanceid; }
    public IntegerProperty amountProperty() { return amount; }
    public StringProperty market_hash_nameProperty() { return market_hash_name; }
    public StringProperty icon_urlProperty() { return icon_url; }
    public IntegerProperty appidProperty() { return appid; } // ДОБАВИЛИ

    // Standard getters
    public long getId() { return id.get(); }
    public long getClassid() { return classid.get(); }
    public long getInstanceid() { return instanceid.get(); }
    public int getAmount() { return amount.get(); }
    public String getMarket_hash_name() { return market_hash_name.get(); }
    public String getIcon_url() { return icon_url.get(); }
    public int getAppid() { return appid.get(); } // ДОБАВИЛИ

    // Standard setters
    public void setId(long id) { this.id.set(id); }
    public void setClassid(long classid) { this.classid.set(classid); }
    public void setInstanceid(long instanceid) { this.instanceid.set(instanceid); }
    public void setAmount(int amount) { this.amount.set(amount); }
    public void setMarket_hash_name(String market_hash_name) { this.market_hash_name.set(market_hash_name); }
    public void setIcon_url(String icon_url) { this.icon_url.set(icon_url); }
    public void setAppid(int appid) { this.appid.set(appid); } // ДОБАВИЛИ

    @Override
    public String toString() {
        return "SteamItem{" +
                "id=" + getId() +
                ", market_hash_name='" + getMarket_hash_name() + '\'' +
                ", amount=" + getAmount() +
                '}';
    }
}


