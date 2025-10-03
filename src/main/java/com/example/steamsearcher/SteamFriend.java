package com.example.steamsearcher;

// SteamFriend.java
import javafx.beans.property.*;

public class SteamFriend {
    private final StringProperty steamid = new SimpleStringProperty();
    private final StringProperty relationship = new SimpleStringProperty();
    private final IntegerProperty friend_since = new SimpleIntegerProperty();

    // Property getters
    public StringProperty steamidProperty() { return steamid; }
    public StringProperty relationshipProperty() { return relationship; }
    public IntegerProperty friend_sinceProperty() { return friend_since; }

    // Standard getters
    public String getSteamid() { return steamid.get(); }
    public String getRelationship() { return relationship.get(); }
    public int getFriend_since() { return friend_since.get(); }

    // Standard setters
    public void setSteamid(String steamid) { this.steamid.set(steamid); }
    public void setRelationship(String relationship) { this.relationship.set(relationship); }
    public void setFriend_since(int friend_since) { this.friend_since.set(friend_since); }

    @Override
    public String toString() {
        return "SteamFriend{" +
                "steamid='" + getSteamid() + '\'' +
                ", relationship='" + getRelationship() + '\'' +
                ", friend_since=" + getFriend_since() +
                '}';
    }
}
