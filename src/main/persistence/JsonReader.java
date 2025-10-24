package persistence;

import model.*;
import org.json.JSONArray;
import org.json.JSONObject;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.stream.Stream;

// Represents a reader that reads workroom from JSON data stored in file
public class JsonReader {
    private String source;

    // EFFECTS: constructs a reader for the given file source
    public JsonReader(String source) {
        this.source = source;
    }

    // EFFECTS: reads workroom from file and returns it;
    // throws IOException if an error occurs reading data from file
    public LearnState read() throws IOException {
        String jsonData = readFile(source);
        JSONObject jsonObject = new JSONObject(jsonData);
        return parseLearnState(jsonObject);
    }

    // EFFECTS: reads source file as string and returns it
    private String readFile(String source) throws IOException {
        StringBuilder contentBuilder = new StringBuilder();

        try (Stream<String> stream = Files.lines(Paths.get(source))) {
            stream.forEach(contentBuilder::append);
        }

        return contentBuilder.toString();
    }

    // EFFECTS: parses LearnState from JSON object and returns it
    private LearnState parseLearnState(JSONObject jsonObject) {
        JSONObject userProfileJson = jsonObject.getJSONObject("userProfile");
        UserProfile profile = parseUserProfile(userProfileJson);

        JSONObject performanceLogJson = jsonObject.getJSONObject("performanceLog");
        PerformanceLog log = parsePerformanceLog(performanceLogJson);

        return new LearnState(profile, log);
    }

    // EFFECTS: parses UserProfile from JSON object
    private UserProfile parseUserProfile(JSONObject jsonObject) {
        UserProfile profile = new UserProfile();

        // Restore saved values from JSON
        int level = jsonObject.getInt("level");
        int xp = jsonObject.getInt("xp");

        profile.setLevel(level);
        profile.setXp(xp);

        return profile;
    }

    // EFFECTS: parses PerformanceLog from JSON object
    private PerformanceLog parsePerformanceLog(JSONObject jsonObject) {
        PerformanceLog log = new PerformanceLog();
        addActivities(log, jsonObject);
        return log;
    }

    // MODIFIES: log
    // EFFECTS: parses LearningActivity objects from JSON array and adds them to
    // PerformanceLog
    private void addActivities(PerformanceLog log, JSONObject jsonObject) {
        JSONArray jsonArray = jsonObject.getJSONArray("learningActivities");
        for (Object json : jsonArray) {
            JSONObject nextActivity = (JSONObject) json;
            addActivity(log, nextActivity);
        }
    }

    // MODIFIES: log
    // EFFECTS: parses single LearningActivity from JSON object and adds it to log
    private void addActivity(PerformanceLog log, JSONObject jsonObject) {
        String title = jsonObject.getString("title");
        String topic = jsonObject.getString("topic");
        int difficulty = jsonObject.getInt("difficulty");
        int score = jsonObject.getInt("score");
        int maxScore = jsonObject.getInt("maxScore");

        LearningActivity a = new LearningActivity(title, topic, score, maxScore, difficulty);
        log.addActivity(a);
    }

}
