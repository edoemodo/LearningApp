package model;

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

    // REQUIRES: deltaXp >= 0.
    // MODIFIES: this
    // EFFECTS: adds XP and performs level-ups as needed.
     
    public void gainXp(int deltaXp) {
        //stub
    }

    // EFFECTS: returns XP needed to reach the next level from current state. 
    public int xpToNextLevel() {
        return 0;
    }

    // determines the XP threshold for a given level. 
    public int thresholdFor(int lvl) {
        return 0;
    }

}
