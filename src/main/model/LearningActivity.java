package model;

import org.json.JSONObject;

//This class represents a learning activity a user completes (can be a quiz, reading, flashcards).


public class LearningActivity {
    // Difficulty: 1 = easy, 2 = medium, 3 = hard.

    protected int difficulty;
    protected String title;
    protected String topic;
    protected int score;
    protected int maxScore;

    
    // EFFECTS: constructs a completed activity with title,
    // topic, score, maxScore, and difficulty

    public LearningActivity(String title, String topic, int score, int maxScore, int difficulty) {
        setTitle(title);
        setTopic(topic);
        setScore(score);
        setMaxScore(maxScore);
        setDifficulty(difficulty);
    }

    // MODIFIES: this
    protected void setResult(int newScore, int newMaxScore) {
        if (newMaxScore < 1) {
            newMaxScore = 1;
        }
        if (newScore < 0) {
            newScore = 0;
        }
        if (newScore > newMaxScore) {
            newScore = newMaxScore;
        }
        this.maxScore = newMaxScore;
        this.score = newScore;
    }

    // EFFECTS: returns the learning activity's title
    public String getTitle() {
        return title;
    }

    // EFFECTS: returns the learning activity's topic
    public String getTopic() {
        return topic;
    }

    // EFFECTS: returns the learning activity's score
    public int getScore() { 
        return score;
    }

    // EFFECTS: returns the learning activity's max score
    public int getMaxScore() { 
        return maxScore;
    }

    // EFFECTS: returns the learning activity's difficulty
    public int getDifficulty() {
        return difficulty;
    }

    // MODIFIES: this
    // EFFECTS: sets the activity's title to the new, given title
    public void setTitle(String title) {
        this.title = title;
    }

    // MODIFIES: this
    // EFFECTS: sets the activity's topic to the new, given topic
    public void setTopic(String topic) {
        this.topic = topic;
    }

    // MODIFIES: this
    // EFFECTS: sets the activity's score to the new, given score
    public void setScore(int score) {
        this.score = score;
    }

    // MODIFIES: this
    // EFFECTS: sets the activity's max score to the new, given max score
    public void setMaxScore(int maxScore) {
        this.maxScore = maxScore;
    }

    // MODIFIES: this
    // EFFECTS: sets the activity's difficulty to the new, given difficulty
    public void setDifficulty(int difficulty) {
        this.difficulty = difficulty;
    }

    // EFFECTS: returns XP earned for this activity based on score% and difficulty.
    // - base = round(100 * (score / maxScore))
    // - multiplier: easy=0.8, medium=1.0, hard=1.25
    // - plus small bonus tiers: +10 if score% >= 90, else +0
    // The total computed earned XP is base * multiplier + bonus
    //
    public int computeEarnedXp() {
        double scoreRatio = ((double) score) / maxScore;
        int baseScore = (int) Math.round(100 * scoreRatio);
        double multiplier;
        int bonus;

        if (difficulty == 1) {
            multiplier = 0.8;
        } else if (difficulty == 2) {
            multiplier = 1;
        } else if (difficulty == 3) {
            multiplier = 1.25;
        } else {
            multiplier = 1;
        }
        
        if (scoreRatio >= 0.90) {
            bonus = 10;
        } else {
            bonus = 0;
        }
        return (int) Math.round(baseScore * multiplier) + bonus;

    }
    
    // EFFECTS: returns a JSON object representing this learning activity

    public JSONObject toJson() {
        JSONObject o = new JSONObject();
        o.put("title", getTitle());
        o.put("topic", getTopic());
        o.put("difficulty", getDifficulty());
        o.put("score", getScore());
        o.put("maxScore", getMaxScore());
        return o;
    }

    

}
