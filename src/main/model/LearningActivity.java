package model;

/**
 * This class represents a learning activity a user completes (can be a quiz, reading, flashcards).
 *
 */

public class LearningActivity {
    // Difficulty: 1 = easy, 2 = medium, 3 = hard.

    private int difficulty;
    private String title;
    private String topic;
    private int score;
    private int maxScore;

    
    // EFFECTS: constructs a completed activity with title,
    // topic, score, maxScore, and difficulty

    public LearningActivity(String title, String topic, int score, int maxScore, int difficulty) {
        setTitle(title);
        setTopic(topic);
        setScore(score);
        setMaxScore(maxScore);
        setDifficulty(difficulty);
    }

    public String getTitle() {
        return title;
    }

    public String getTopic() {
        return topic;
    }

    public int getScore() { 
        return score;
    }

    public int getMaxScore() { 
        return maxScore;
    }

    public int getDifficulty() {
        return difficulty;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public void setTopic(String topic) {
        this.topic = topic;
    }

    public void setScore(int score) {
        this.score = score;
    }

    public void setMaxScore(int maxScore) {
        this.maxScore = maxScore;
    }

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

    

}
