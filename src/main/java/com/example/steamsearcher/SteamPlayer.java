package com.example.steamsearcher;
// SteamPlayer.java
import javafx.beans.property.*;

public class SteamPlayer {
    private final StringProperty steamid = new SimpleStringProperty();
    private final StringProperty personaname = new SimpleStringProperty();
    private final IntegerProperty communityvisibilitystate = new SimpleIntegerProperty();
    private final StringProperty profileurl = new SimpleStringProperty();
    private final StringProperty avatar = new SimpleStringProperty();

    // Property getters
    public StringProperty steamidProperty() { return steamid; }
    public StringProperty personanameProperty() { return personaname; }
    public IntegerProperty communityvisibilitystateProperty() { return communityvisibilitystate; }
    public StringProperty profileurlProperty() { return profileurl; }
    public StringProperty avatarProperty() { return avatar; }

    // Standard getters
    public String getSteamid() { return steamid.get(); }
    public String getPersonaname() { return personaname.get(); }
    public int getCommunityvisibilitystate() { return communityvisibilitystate.get(); }
    public String getProfileurl() { return profileurl.get(); }
    public String getAvatar() { return avatar.get(); }

    // Standard setters
    public void setSteamid(String steamid) { this.steamid.set(steamid); }
    public void setPersonaname(String personaname) { this.personaname.set(personaname); }
    public void setCommunityvisibilitystate(int communityvisibilitystate) {
        this.communityvisibilitystate.set(communityvisibilitystate);
    }
    public void setProfileurl(String profileurl) { this.profileurl.set(profileurl); }
    public void setAvatar(String avatar) { this.avatar.set(avatar); }

    @Override
    public String toString() {
        return "SteamPlayer{" +
                "steamid='" + getSteamid() + '\'' +
                ", personaname='" + getPersonaname() + '\'' +
                ", communityvisibilitystate=" + getCommunityvisibilitystate() +
                '}';
    }
}


