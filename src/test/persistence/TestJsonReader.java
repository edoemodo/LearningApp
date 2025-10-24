package persistence;

import model.LearnState;
import model.PerformanceLog;
import model.LearningActivity;
import model.UserProfile;
import ca.ubc.cs.ExcludeFromJacocoGeneratedReport;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@ExcludeFromJacocoGeneratedReport
class TestJsonReader {

    @Test
    public void testReaderNonExistentFile() {
        JsonReader reader = new JsonReader("./data/noSuchFile.json");
        try {
            reader.read();
            fail("IOException expected");
        } catch (IOException e) {
            // pass
        } catch (Exception e) {
            fail("Expected IOException, got: " + e.getClass().getSimpleName());
        }
    }

    @Test
    void testReaderEmptyLearnState() {
        JsonReader reader = new JsonReader("./data/testReaderEmptyLearnState.json");
        try {
            LearnState state = reader.read();

            assertEquals(1, state.getUserProfile().getLevel());
            assertEquals(0, state.getUserProfile().getXp());
            assertEquals(0, state.getPerformanceLog().getActivities().size());

        } catch (IOException e) {
            fail("Couldn't read from file");
        } catch (Exception e) {
            fail("Unexpected exception: " + e.getClass().getSimpleName());
        }
    }

    @Test
    void testReaderGeneralLearnState() {
        JsonReader reader = new JsonReader("./data/testReaderGeneralLearnState.json");
        try {
            LearnState state = reader.read();

            UserProfile profile = state.getUserProfile();
            assertEquals(1, profile.getLevel());
            assertEquals(0, profile.getXp());

            PerformanceLog log = state.getPerformanceLog();
            List<LearningActivity> acts = log.getActivities();
            assertEquals(2, acts.size());
            checkActivity("What is the capital of Canada?", "Geography", 2, 1, 1, acts.get(0));
            checkActivity("Derivative of x^2?", "Calculus", 3, 1, 1, acts.get(1));

        } catch (IOException e) {
            fail("Couldn't read from file");
        } catch (Exception e) {
            fail("Unexpected exception: " + e.getClass().getSimpleName());
        }
    }

    

    private void checkActivity(String title, String topic, int difficulty, int score, int maxScore,
                               LearningActivity a) {
        assertEquals(title, a.getTitle());
        assertEquals(topic, a.getTopic());
        assertEquals(difficulty, a.getDifficulty());
        assertEquals(score, a.getScore());
        assertEquals(maxScore, a.getMaxScore());
    }
}