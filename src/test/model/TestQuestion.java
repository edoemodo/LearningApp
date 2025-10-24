package model;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import ca.ubc.cs.ExcludeFromJacocoGeneratedReport;

@ExcludeFromJacocoGeneratedReport
public class TestQuestion {

     // A sample Question object used in tests
    private Question easy;
    private Question hard;

    @BeforeEach
    void runBefore() {
        easy = new Question("2 + 2 = ?", "4", "Math", 1);
        hard = new Question("Derivative of x^2?", "2x", "Math", 3);
    }

    @Test
    void testConstructorStoresFields() {
        assertEquals("2 + 2 = ?", easy.getPrompt());
        assertEquals("Math", easy.getTopic());
        assertEquals("4", easy.getCorrectAnswer());
    }

    @Test
    void testIsCorrect() {
        assertTrue(easy.isCorrect("4"));
        assertTrue(easy.isCorrect(" 4 "));
        assertFalse(easy.isCorrect("five"));
        assertFalse(easy.isCorrect(null));
    }

    @Test
    void testAnswerUpdatesScoreAndReturnsXp() {
        int earnedEasy = easy.answer("4");
        assertTrue(earnedEasy >= 70 && earnedEasy <= 110);
        assertEquals(1, easy.getScore());

        int earnedHard = hard.answer("wrong");
        assertEquals(0, earnedHard);
        assertEquals(0, hard.getScore());
    }

    @Test
    void testNullOrBlankInput() {
        Question q1 = new Question("", "yes", "Topic", 2);
        assertTrue(q1.getTitle().contains("Question"));

        Question q2 = new Question("Test", "a", null, 2);
        assertEquals("General", q2.getTopic());

        Question q3 = new Question("Test", null, "Topic", 2);
        assertEquals("", q3.getCorrectAnswer());
    }

    @Test
    void testGetPromptWhenNoPrefix() {
        // empty prompt becomes "Question" (no "Q: " prefix)
        Question q = new Question("", "yes", "Topic", 2);
        // getPrompt() should return the title as-is (no prefix removal)
        assertEquals("Question", q.getPrompt());
    }

    @Test
    void testIsCorrectBlankSubmitted() {
        // blank after trim should be treated as incorrect
        assertFalse(easy.isCorrect("   "));
    }

    @Test
    void testMediumDifficultyXp() {
        Question medium = new Question("1+1=?", "2", "Math", 2);
        int earned = medium.answer("2"); 
        assertEquals(110, earned);
        assertEquals(1, medium.getScore());
    }

    @Test
    void testHardDifficultyXp() {
        Question hard = new Question("1+1=?", "2", "Math", 3);
        int earned = hard.answer("2"); 
        assertEquals(135, earned);
        assertEquals(1, hard.getScore());
    }

    @Test
    void testConstructorPromptNullDefaultsToQuestion() {
        Question q = new Question(null, "ans", "Topic", 2);
        assertEquals("Question", q.getTitle());
        assertEquals("Question", q.getPrompt());
    }

    @Test
    void testConstructorTopicBlankDefaultsToGeneral() {
        Question q = new Question("Any", "a", "", 2);
        assertEquals("General", q.getTopic());
    }

    @Test
    void testConstructorPassageNull() {
        Question q = new Question("Any", "a", "Topic", 2, null);
        assertEquals("", q.getPassage()); 
    }



}
