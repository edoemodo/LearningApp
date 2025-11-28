package model;

import org.json.JSONObject;

// Represents the user's progression (level and XP)
// Threshold for levelling up will increase as their level increases

public class UserProfile {

    private int level;
    private int xp;

    // EFFECTS: constructs a new profile at level 1 with 0 XP.
    public UserProfile() {
        this.level = 1;
        this.xp = 0;
    }

    public int getLevel() { 
        return level; 
    }

    public int getXp() { 
        return xp; 
    }

    public void setLevel(int level) {
        this.level = level;
    }

    public void setXp(int xp) {
        this.xp = xp;
    }


    // REQUIRES: deltaXp >= 0.
    // MODIFIES: this
    // EFFECTS: adds XP and performs level-ups
    public void gainXp(int deltaXp) {
        if (deltaXp < 0) {
            System.out.println("XP cannot be negative");
            return;
        }

        int beforeLevel = level;
        int beforeXp = xp;

        xp += deltaXp;
        while (xp >= thresholdFor(level)) {
            xp -= thresholdFor(level);
            level += 1;
        }

        EventLog.getInstance().logEvent(
                new Event("User gained " + deltaXp + " XP ("
                        + "level " + beforeLevel + ", " + beforeXp + " XP"
                        + " → level " + level + ", " + xp + " XP)."));
    }

    // EFFECTS: returns XP needed to reach the next level from current state. 
    public int xpToNextLevel() {
        return thresholdFor(level) - xp;
    }

    // EFFECTS: determines the XP threshold for a given level
    public int thresholdFor(int lvl) {
        return lvl * 100;
    }

    // EFFECTS: returns a JSON object representing this user profile,
    // including the current level and xp fields.
    public JSONObject toJson() {
        JSONObject o = new JSONObject();
        o.put("level", getLevel());
        o.put("xp", getXp());
        return o;
    }

}
