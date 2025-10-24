package model;

import org.json.JSONObject;

import persistence.Writable;

public class LearnState implements Writable  {
    private final UserProfile userProfile;
    private final PerformanceLog performanceLog;
    
    // REQUIRES: userProfile != null, performanceLog != null
    // MODIFIES: this
    // EFFECTS:  constructs a LearnState wrapping the given components
    
    public LearnState(UserProfile userProfile, PerformanceLog performanceLog) {
        this.userProfile = userProfile;
        this.performanceLog = performanceLog;
    }
    
    // EFFECTS:  returns the user profile
    public UserProfile getUserProfile() {
        return userProfile;
    }

    // EFFECTS:  returns the performance log
     
    public PerformanceLog getPerformanceLog() {
        return performanceLog;
    }

    // EFFECTS: returns JSONObject with userProfile and performanceLog
    public JSONObject toJson() {
        JSONObject root = new JSONObject();
        root.put("userProfile", userProfile.toJson());      
        root.put("performanceLog", performanceLog.toJson());
        return root;
    }


}
