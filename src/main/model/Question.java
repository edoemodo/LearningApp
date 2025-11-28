package model;

// One of the learning activities. Answering the question 
// completes the learning activity. 
public class Question extends LearningActivity {
    private String correctAnswer;
    private String passage;

    public Question(String prompt, String answer, String topic, int difficulty) {
        this(prompt, answer, topic, difficulty, "");
    }

    // MODIFIES: this
    // EFFECTS: constructs a Question with the given prompt, correct answer, topic,
    // and difficulty
    // sets score = 0 (not answered yet), maxScore = 1 (single question)
    public Question(String prompt, String answer, String topic, int difficulty, String passage) {
        super(
                (prompt == null || prompt.trim().isEmpty()) ? "Question" : ("Q: " + prompt.trim()),
                (topic == null || topic.trim().isEmpty()) ? "General" : topic.trim(),
                0, 1, difficulty);
        if (answer == null) {
            answer = "";
        }
        if (passage == null) {
            passage = "";
        }
        this.correctAnswer = answer.trim();
        this.passage = passage.trim();
    }

    // EFFECTS: returns the question prompt for display
    public String getPrompt() {

        if (title.startsWith("Q: ")) {
            return title.substring(3);
        }
        return title;
    }

    public String getCorrectAnswer() {
        return correctAnswer;
    }

    public String getPassage() {
        return passage;
    }

    // EFFECTS: Returns true if submitted matches
    public boolean isCorrect(String submitted) {
        if (submitted == null) {
            return false;
        }
        String s = submitted.trim();
        if (s.isEmpty()) {
            return false;
        }
        return correctAnswer.equalsIgnoreCase(submitted.trim());
    }

    // REQUIRES: submitted not null
    // MODIFIES: this
    // EFFECTS: checks whether submitted answer is correct.
    // If correct, sets score = 1, otherwise 0.
    // logs the answer event and returns the XP earned from computeEarnedXp().

    public int answer(String submitted) {
        boolean ok = isCorrect(submitted);
        setResult(ok ? 1 : 0, 1);
        int earned = computeEarnedXp();

        EventLog.getInstance().logEvent(
                new Event("Question answered (" + (ok ? "correct" : "incorrect") + "): \""
                        + getPrompt() + "\"; earned XP = " + earned));

        return earned;
    }
}
