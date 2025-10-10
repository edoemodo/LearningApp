package model;


import java.util.*;

public class PerformanceLog {
    private List<LearningActivity> activities;

    // EFFECTS: constructs an empty performance log. */
    public PerformanceLog() {
        this.activities = null;
        //stub
    }

    //EFFECTS: returns a view of all activities ordered by insertion
    public List<LearningActivity> getActivities() {
        return null; //stub
    }
    
    // REQUIRES: activity != null.
    // MODIFIES: this
    // EFFECTS: adds the activity to the end of the log.   
    public void addActivity(LearningActivity activity) {
        //stub
    }

    // EFFECTS: returns number of activities in the log.
    public int size() {       
        return 0; //stub 
    }

    // EFFECTS: returns total XP across all activities using each activity's computeEarnedXp().
    public int totalXp() {
        return 0; //stub
    }
    
    // EFFECTS: returns a new list of activities matching the topic
    public List<LearningActivity> filterByTopic(String topic) {
        return null;
    }

}
