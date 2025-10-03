package com.example.steamsearcher;

// SteamItemDescription.java
import javafx.beans.property.*;

public class SteamItemDescription {
    private final StringProperty name = new SimpleStringProperty();
    private final StringProperty market_hash_name = new SimpleStringProperty();
    private final StringProperty type = new SimpleStringProperty();
    private final StringProperty icon_url = new SimpleStringProperty();
    private final LongProperty classid = new SimpleLongProperty(); // ДОБАВИЛИ
    private final LongProperty instanceid = new SimpleLongProperty(); // ДОБАВИЛИ

    // Property getters
    public StringProperty nameProperty() { return name; }
    public StringProperty market_hash_nameProperty() { return market_hash_name; }
    public StringProperty typeProperty() { return type; }
    public StringProperty icon_urlProperty() { return icon_url; }
    public LongProperty classidProperty() { return classid; } // ДОБАВИЛИ
    public LongProperty instanceidProperty() { return instanceid; } // ДОБАВИЛИ

    // Standard getters
    public String getName() { return name.get(); }
    public String getMarket_hash_name() { return market_hash_name.get(); }
    public String getType() { return type.get(); }
    public String getIcon_url() { return icon_url.get(); }
    public long getClassid() { return classid.get(); } // ДОБАВИЛИ
    public long getInstanceid() { return instanceid.get(); } // ДОБАВИЛИ

    // Standard setters
    public void setName(String name) { this.name.set(name); }
    public void setMarket_hash_name(String market_hash_name) { this.market_hash_name.set(market_hash_name); }
    public void setType(String type) { this.type.set(type); }
    public void setIcon_url(String icon_url) { this.icon_url.set(icon_url); }
    public void setClassid(long classid) { this.classid.set(classid); } // ДОБАВИЛИ
    public void setInstanceid(long instanceid) { this.instanceid.set(instanceid); } // ДОБАВИЛИ
}
