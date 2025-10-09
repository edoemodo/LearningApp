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
    void testComputeXP() {
        assertEquals(((100*1.25)+10),testActivity.computeEarnedXp());
    }


}
