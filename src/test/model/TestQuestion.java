package model;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class TestQuestion {

     // A sample Question object used in tests
    private Question qEasy;
    private Question qHard;

    @BeforeEach
    void runBefore() {
        qEasy = new Question("2 + 2 = ?", "4", "Math", 1);
        qHard = new Question("Derivative of x^2?", "2x", "Math", 3);
    }

    @Test
    void testConstructorStoresFields() {
        assertEquals("2 + 2 = ?", qEasy.getPrompt());
        assertEquals("Math", qEasy.getTopic());
        assertEquals("4", qEasy.getCorrectAnswer());
    }

    @Test
    void testIsCorrect() {
        assertTrue(qEasy.isCorrect("4"));
        assertTrue(qEasy.isCorrect(" 4 "));
        assertFalse(qEasy.isCorrect("five"));
        assertFalse(qEasy.isCorrect(null));
    }

    @Test
    void testAnswerUpdatesScoreAndReturnsXp() {
        int earnedEasy = qEasy.answer("4");
        assertTrue(earnedEasy >= 70 && earnedEasy <= 110);
        assertEquals(1, qEasy.getScore());

        int earnedHard = qHard.answer("wrong");
        assertEquals(0, earnedHard);
        assertEquals(0, qHard.getScore());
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

}
