package dk.smartprojectplanner.utility;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for WorkingDays, which calculates working days (Monday to Friday)
 */
class WorkingDaysTest {
    private WorkingDays workingDays;

    /**
     * Creates a new WorkingDays before each test.
     */
    @BeforeEach
    void setUp(){
        workingDays = new WorkingDays();
    }

    //----given----

    /**
     * Verifies that a Monday is a working day.
     */
    @Test
    void givenMonday_whenCheckingIfWorkingDay_thenReturnTrue(){
        LocalDate monday = LocalDate.of(2026,12,7);

        boolean result = workingDays.isWorkingDay(monday);

        assertTrue(result);
    }

    /**
     * Verifies that a Saturday is not a working day.
     */
    @Test
    void givenSaturday_whenCheckingIfWorkingDay_thenReturnFalse(){
        LocalDate saturday = LocalDate.of(2026,12,12);

        boolean result = workingDays.isWorkingDay(saturday);

        assertFalse(result);
    }

    /**
     * Verifies that a Sunday is not a working day.
     */
    @Test
    void givenSunday_whenCheckingIfWorkingDay_thenReturnFalse() {
        LocalDate sunday = LocalDate.of(2026, 12, 13);

        boolean result = workingDays.isWorkingDay(sunday);

        assertFalse(result);
    }

    /**
     * Verifies that counting from Monday to Friday of the same week gives five working days,
     * so both the start date and the end date are included.
     */
    @Test
    void givenMondayToFriday_whenCountingWorkingDays_thenReturnFive(){
        LocalDate monday = LocalDate.of(2026,12,7);
        LocalDate friday = LocalDate.of(2026,12,11);

        int result = workingDays.countDaysBetween(monday, friday);

        assertEquals(5, result);
    }

    /**
     * Verifies that counting from a friday to the following monday gives two working days,
     * so the weekend is skipped.
     */
    @Test
    void givenFridayToMonday_whenCountingWorkingDays_thenReturnTwo(){
        LocalDate friday = LocalDate.of(2026, 12, 11);
        LocalDate monday = LocalDate.of(2026,12,14);

        int result = workingDays.countDaysBetween(friday, monday);

        assertEquals(2, result);
    }

    /**
     * Verifies that counting from a Saturday to a Sunday gives zero working days.
     */
    @Test
    void givenSaturdayToSunday_whenCountingWorkingDays_thenReturnZero(){
        LocalDate saturday = LocalDate.of(2026,12,12);
        LocalDate sunday = LocalDate.of(2026,12,13);

        int result = workingDays.countDaysBetween(saturday, sunday);

        assertEquals(0, result);
    }

    /**
     * Verifies that one required day starting on a Monday ends on the same Monday.
     */
    @Test
    void givenMondayAndOneRequiredWorkingDay_whenCalculatingEndDate_thenReturnMonday(){
        LocalDate monday = LocalDate.of(2026,12,7);

        LocalDate result = workingDays.calculateEndDate(monday, 1);

        assertEquals(monday, result);
    }

    /**
     * Verifies that two required days starting on a Friday end on the following Monday,
     * so the weekend is skipped.
     */
    @Test
    void givenFridayAndTwoRequiredWorkingDays_whenCalculatingEndDate_thenReturnMonday(){
        LocalDate friday = LocalDate.of(2026,12,11);
        LocalDate expectedMonday = LocalDate.of(2026,12,14);

        LocalDate result = workingDays.calculateEndDate(friday, 2);

        assertEquals(expectedMonday, result);
    }

    /**
     * Verifies that one required working day starting on a Saturday ends on the following Monday,
     * since the start date is not a working day.
     */
    @Test
    void givenSaturdayAndOneRequiredWorkingDay_whenCalculatingEndDate_thenReturnMonday(){
        LocalDate saturday = LocalDate.of(2026,12,12);
        LocalDate expectedMonday = LocalDate.of(2026,12,14);

        LocalDate result = workingDays.calculateEndDate(saturday, 1);

        assertEquals(expectedMonday, result);
    }

    /**
     * Verifies that calculating the end date with zero required working days throws an exception.
     */
    @Test
    void givenZeroRequiredWorkingDays_whenCalculatingEndDate_thenThrowException(){
        LocalDate startDate = LocalDate.of(2026,12,7);

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> workingDays.calculateEndDate(startDate, 0)
        );

        assertEquals("Required working days must be greater than zero.", exception.getMessage());
    }
}
