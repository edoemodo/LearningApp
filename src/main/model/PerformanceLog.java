package model;


import java.util.*;

import org.json.JSONArray;
import org.json.JSONObject;

// Collects LearningActivity objects and provides stats, such as totalXp

public class PerformanceLog {
    private final List<LearningActivity> activities = new ArrayList<>();

    // EFFECTS: constructs an empty performance log. */
    public PerformanceLog() {
        
    }

    //EFFECTS: returns a view of all activities ordered by insertion
    public List<LearningActivity> getActivities() {
        return activities;
    }
    
    // MODIFIES: this
    // EFFECTS: adds the activity to the end of the log and logs the event. 
    public void addActivity(LearningActivity activity) {
        activities.add(activity);

        // When an activity is added, a log is added
        EventLog.getInstance().logEvent(
                new Event("Activity added: \"" + activity.getTitle()
                        + "\" [topic=" + activity.getTopic()
                        + ", score=" + activity.getScore() + "/" + activity.getMaxScore()
                        + ", difficulty=" + activity.getDifficulty() + "]"));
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

    // EFFECTS: returns a JSON object representing this performance log
    public JSONObject toJson() {
        JSONArray arr = new JSONArray();
        for (LearningActivity a : activities) {      
            arr.put(a.toJson());                     
        }
        JSONObject o = new JSONObject();
        o.put("learningActivities", arr);
        return o;
    }

}
