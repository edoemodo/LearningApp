package model;


// One of the learning activities. Answering the question 
// completes the learning activity. 
public class Question extends LearningActivity{
    private String correctAnswer;

    // MODIFIES: this
    // EFFECTS: constructs a Question with the given prompt, correct answer, topic, and difficulty
    // sets score = 0 (not answered yet), maxScore = 1 (single question)
    public Question(String prompt, String answer, String topic, int difficulty) {
        super(answer, topic, difficulty, difficulty, difficulty);
        //stub
    }

    // EFFECTS: returns the question prompt for display
    public String getPrompt() {
        return null;
    }

    public String getCorrectAnswer() { 
        return correctAnswer; 
    }

    /** Returns true if submitted matches (case-insensitive, trimmed). */
    public boolean isCorrect(String submitted) {
        return false; //STUB
    }


    // REQUIRES: submitted not null
    // MODIFIES: this
    // EFFECTS: checks whether submitted answer is correct.
    // If correct, sets score = 1, otherwise 0.
    // returns the XP earned from computeEarnedXp().
    public int answer(String submitted) {
        return 0;
    }

}
