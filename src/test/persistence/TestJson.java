package persistence;

import model.LearningActivity;
import ca.ubc.cs.ExcludeFromJacocoGeneratedReport;

import static org.junit.jupiter.api.Assertions.assertEquals;

@ExcludeFromJacocoGeneratedReport
public class TestJson {

    // EFFECTS: checks that the given LearningActivity has expected field values
    protected void checkActivity(String title, String topic,
            int difficulty, int score, int maxScore,
            LearningActivity activity) {
        assertEquals(title, activity.getTitle());
        assertEquals(topic, activity.getTopic());
        assertEquals(difficulty, activity.getDifficulty());
        assertEquals(score, activity.getScore());
        assertEquals(maxScore, activity.getMaxScore());
    }
}
