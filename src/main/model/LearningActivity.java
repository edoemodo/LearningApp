package model;

/**
 * This class represents a learning activity a user completes (can be a quiz, reading, flashcards).
 *
 */

public class LearningActivity {
    // Difficulty: 1 = easy, 2 = medium, 3 = hard.

    private final int difficulty;
    private final String title;
    private final String topic;
    private final int score;
    private final int maxScore;

    
    // EFFECTS: constructs a completed activity with title,
    // topic, score, maxScore, and difficulty

    public LearningActivity(String title, String topic, int score, int maxScore, int difficulty){
        this.title = title;
        this.topic = topic;
        this.score = score;
        this.maxScore = maxScore;
        this.difficulty = difficulty;
    }

    public String getTitle(){ 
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

    

}
