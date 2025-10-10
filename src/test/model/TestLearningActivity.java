package model;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class TestLearningActivity {
    
    private LearningActivity testActivity;

    @BeforeEach
    void runBefore() {
        testActivity = new LearningActivity("TestTitle", "TestTopic", 100, 100, 3);
    }

    @Test
    void testConstructorAndGetters() {
        assertEquals("TestTitle", testActivity.getTitle());
        assertEquals("TestTopic", testActivity.getTopic());
        assertEquals(100, testActivity.getScore());
        assertEquals(100, testActivity.getMaxScore());
        assertEquals(3, testActivity.getDifficulty());
    }

    @Test
    void testSetters() {
        testActivity.setTitle("NewTitle");
        testActivity.setTopic("NewTopic");
        testActivity.setScore(42);
        testActivity.setMaxScore(50);
        testActivity.setDifficulty(2);

        assertEquals("NewTitle", testActivity.getTitle());
        assertEquals("NewTopic", testActivity.getTopic());
        assertEquals(42, testActivity.getScore());
        assertEquals(50, testActivity.getMaxScore());
        assertEquals(2, testActivity.getDifficulty());
    }


    @Test
    void testComputeXP() {
        assertEquals(((100 * 1.25) + 10), testActivity.computeEarnedXp());
    }

    @Test
    void testComputeXpHardWithBonus() {
        testActivity = new LearningActivity("t","t",100,100,3); 
        assertEquals(135, testActivity.computeEarnedXp());
    }

    @Test
    void testComputeXpMediumWithBonus90() {
        testActivity = new LearningActivity("t","t",90,100,2); 
        assertEquals(100, testActivity.computeEarnedXp());
    }

    @Test
    void testComputeXpEasyWithNoBonus() {
        testActivity = new LearningActivity("t","t",80,100,1);  
        assertEquals(64, testActivity.computeEarnedXp());
    }

    @Test
    void testComputeXpWithInvalidDifficultyD() {
        testActivity = new LearningActivity("t","t",50,100,99); 
        assertEquals(50, testActivity.computeEarnedXp());
    }

    @Test
    void testComputeXpNoBonus() {
        testActivity = new LearningActivity("t","t",89,100,3); 
        assertEquals(111, testActivity.computeEarnedXp());
    }



}
