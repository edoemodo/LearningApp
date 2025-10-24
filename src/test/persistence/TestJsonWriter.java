package persistence;

import model.LearnState;
import model.PerformanceLog;
import model.LearningActivity;
import model.UserProfile;
import org.junit.jupiter.api.Test;

import ca.ubc.cs.ExcludeFromJacocoGeneratedReport;

import java.io.IOException;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@ExcludeFromJacocoGeneratedReport
class TestJsonWriter {

    @Test
    public void testWriterInvalidFile() {
        try {
            JsonWriter writer = new JsonWriter("./data/my\0illegal:fileName.json");
            writer.open();
            fail("IOException was expected");
        } catch (IOException e) {
            // pass
        } catch (Exception e) {
            fail("Expected IOException, got: " + e.getClass().getSimpleName());
        }
    }

    @Test
    void testWriterEmptyLearnState() {
        try {
            UserProfile profile = new UserProfile(); // level=1, xp=0
            PerformanceLog log = new PerformanceLog();
            LearnState state = new LearnState(profile, log);

            JsonWriter writer = new JsonWriter("./data/testWriterEmptyLearnState.json");
            writer.open();
            writer.write(state);
            writer.close();

            JsonReader reader = new JsonReader("./data/testWriterEmptyLearnState.json");
            LearnState readState = reader.read();

            assertEquals(1, readState.getUserProfile().getLevel());
            assertEquals(0, readState.getUserProfile().getXp());
            assertEquals(0, readState.getPerformanceLog().getActivities().size());
        } catch (IOException e) {
            fail("IOException should not have been thrown");
        } catch (Exception e) {
            fail("Unexpected exception: " + e.getClass().getSimpleName());
        }
    }

    @Test
    void testWriterGeneralLearnState() {
        try {
            UserProfile profile = new UserProfile();
            PerformanceLog log = new PerformanceLog();
            log.addActivity(new LearningActivity("What is the capital of Canada?", "Geography", 1, 1, 2));
            log.addActivity(new LearningActivity("Derivative of x^2?", "Calculus", 1, 1, 3));


            LearnState state = new LearnState(profile, log);

            JsonWriter writer = new JsonWriter("./data/testWriterGeneralLearnState.json");
            writer.open();
            writer.write(state);
            writer.close();

            JsonReader reader = new JsonReader("./data/testWriterGeneralLearnState.json");
            LearnState readState = reader.read();

            assertEquals(1, readState.getUserProfile().getLevel());
            assertEquals(0, readState.getUserProfile().getXp());

            List<LearningActivity> acts = readState.getPerformanceLog().getActivities();
            assertEquals(2, acts.size());
            checkActivity("What is the capital of Canada?", "Geography", 2, 1, 1, acts.get(0));
            checkActivity("Derivative of x^2?", "Calculus", 3, 1, 1, acts.get(1));

        } catch (IOException e) {
            fail("IOException should not have been thrown");
        } catch (Exception e) {
            fail("Unexpected exception: " + e.getClass().getSimpleName());
        }
    }

    @Test
    void testWriterGetDestination() {
        String path = "./data/getDest_learn.json";
        JsonWriter w = new JsonWriter(path);
        assertEquals(path, w.getDestination());
    }



    private void checkActivity(String title, String topic, int difficulty, int score, int maxScore,
                               LearningActivity activity) {
        assertEquals(title, activity.getTitle());
        assertEquals(topic, activity.getTopic());
        assertEquals(difficulty, activity.getDifficulty());
        assertEquals(score, activity.getScore());
        assertEquals(maxScore, activity.getMaxScore());
    }


}

