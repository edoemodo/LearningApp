package model;


import java.util.*;

import org.json.JSONObject;

// Collects LearningActivity objects and provides stats, such as totalXp

public class PerformanceLog {
    private List<LearningActivity> activities;

    // EFFECTS: constructs an empty performance log. */
    public PerformanceLog() {
        this.activities = new ArrayList<>();
    }

    //EFFECTS: returns a view of all activities ordered by insertion
    public List<LearningActivity> getActivities() {
        return activities;
    }
    
    // REQUIRES: activity != null.
    // MODIFIES: this
    // EFFECTS: adds the activity to the end of the log.   
    public void addActivity(LearningActivity activity) {
        if (activity == null) {
            System.out.println("Activity cannot be null");
        } else {
            activities.add(activity);
        }
        
    }

    // EFFECTS: returns number of activities in the log.
    public int size() {       
        return activities.size();
    }

    // EFFECTS: returns total XP across all activities using each activity's computeEarnedXp().
    public int totalXp() {
        int total = 0;
        for (LearningActivity a : activities) {
            total += a.computeEarnedXp();
        }
        return total;
    }
    
    // EFFECTS: returns a new list of activities matching the topic
    public List<LearningActivity> filterByTopic(String topic) {
        if (topic == null) {
            System.out.println("Topic required");
        }
        List<LearningActivity> out = new ArrayList<>();
        for (LearningActivity a : activities) {
            if (a.getTopic().equalsIgnoreCase(topic)) {
                out.add(a);
            }
        }
        return out;
    }

    public JSONObject toJson() {
        return null;
    }

}
