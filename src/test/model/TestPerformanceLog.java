package model;

import static org.junit.jupiter.api.Assertions.*;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import ca.ubc.cs.ExcludeFromJacocoGeneratedReport;

@ExcludeFromJacocoGeneratedReport
public class TestPerformanceLog {
    
    private PerformanceLog testPerformanceLog;

    private LearningActivity a1; 
    private LearningActivity a2; 
    private LearningActivity a3; 

    @BeforeEach
    void runBefore() {
        testPerformanceLog = new PerformanceLog();
        a1 = new LearningActivity("Quiz 1", "Math", 100, 100, 3);
        a2 = new LearningActivity("Read 1", "CS", 80, 100, 1);
        a3 = new LearningActivity("Flash 1", "Math", 50, 100, 2);
    }

    @Test
    void testConstructor() {
        assertEquals(0, testPerformanceLog.size());
        assertTrue(testPerformanceLog.getActivities().isEmpty());
    }

    @Test
    void testAddActivityAndOrder() {
        testPerformanceLog.addActivity(a1);
        testPerformanceLog.addActivity(a2);

        assertEquals(2, testPerformanceLog.size());
        List<LearningActivity> view = testPerformanceLog.getActivities();
        assertSame(a1, view.get(0));
        assertSame(a2, view.get(1));
    }

    @Test
    void testAddActivityNull() {
        testPerformanceLog.addActivity(null); 
        assertEquals(0, testPerformanceLog.size());
    }

    @Test
    void testTotalXp() {
        testPerformanceLog.addActivity(a1);
        testPerformanceLog.addActivity(a2);
        assertEquals(135 + 64, testPerformanceLog.totalXp());
    }

    @Test
    void testFilterByTopic() {
        testPerformanceLog.addActivity(a1);
        testPerformanceLog.addActivity(a2);
        testPerformanceLog.addActivity(a3);

        List<LearningActivity> mathOnly = testPerformanceLog.filterByTopic("Math");
        assertEquals(2, mathOnly.size());
        assertTrue(mathOnly.contains(a1));
        assertTrue(mathOnly.contains(a3));
    }

    @Test
    void testFilterByTopicNoMatch() {
        testPerformanceLog.addActivity(a1);
        List<LearningActivity> none = testPerformanceLog.filterByTopic("History");
        assertTrue(none.isEmpty());
    }

    @Test
    void testFilterByTopicNullOnEmptyLog() {
        List<LearningActivity> out = testPerformanceLog.filterByTopic(null);
        assertNotNull(out);
        assertTrue(out.isEmpty());
    }


}