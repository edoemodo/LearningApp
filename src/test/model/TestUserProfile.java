package model;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import ca.ubc.cs.ExcludeFromJacocoGeneratedReport;

@ExcludeFromJacocoGeneratedReport
public class TestUserProfile {
   
    private UserProfile profile;

    @BeforeEach
    void setUp() {
        profile = new UserProfile();
    }

    @Test
    void testConstructorAndGetters() {
        assertEquals(1, profile.getLevel());
        assertEquals(0, profile.getXp());
        assertEquals(100, profile.xpToNextLevel());
    }

    @Test
    void testXPgainMultipleTimes() {
        profile.gainXp(90);  
        profile.gainXp(20);  
        assertEquals(2, profile.getLevel());
        assertEquals(10, profile.getXp());
        assertEquals(190, profile.xpToNextLevel());

        profile.gainXp(190); 
        assertEquals(3, profile.getLevel());
        assertEquals(0, profile.getXp());
        assertEquals(300, profile.xpToNextLevel());
    }

    @Test
    void testGainXpNegative() {
        assertEquals(1, profile.getLevel());
        assertEquals(0, profile.getXp());
        assertEquals(100, profile.xpToNextLevel());

        profile.gainXp(-5); 

        assertEquals(1, profile.getLevel());
        assertEquals(0, profile.getXp());
        assertEquals(100, profile.xpToNextLevel());
    }


}
