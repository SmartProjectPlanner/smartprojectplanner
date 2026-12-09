package dk.smartprojectplanner.utility;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests working day calculations
 */
class WorkingDaysTest {
    private WorkingDays workingDays;

    @BeforeEach
    void setUp(){
        workingDays = new WorkingDays();
    }

    @Test
    void givenMonday_whenCheckingIfWorkingDay_thenReturnTrue(){
        LocalDate monday = LocalDate.of(2026,12,7);

        boolean result = workingDays.isWorkingDay(monday);

        assertTrue(result);
    }

    @Test
    void givenSaturday_whenCheckingIfWorkingDay_thenReturnFalse(){
        LocalDate saturday = LocalDate.of(2026,12,12);

        boolean result = workingDays.isWorkingDay(saturday);

        assertFalse(result);
    }

    @Test
    void givenSunday_whenCheckingIfWorkingDay_thenReturnFalse() {
        LocalDate sunday = LocalDate.of(2026, 12, 13);

        boolean result = workingDays.isWorkingDay(sunday);

        assertFalse(result);
    }

    @Test
    void givenMondayToFriday_whenCountingWorkingDays_thenReturnFive(){
        LocalDate monday = LocalDate.of(2026,12,7);
        LocalDate friday = LocalDate.of(2026,12,11);

        int result = workingDays.countDaysBetween(monday, friday);

        assertEquals(5, result);
    }

    @Test
    void givenFridayToMonday_whenCountingWorkingDays_thenReturnTwo(){
        LocalDate friday = LocalDate.of(2026, 12, 11);
        LocalDate monday = LocalDate.of(2026,12,14);

        int result = workingDays.countDaysBetween(friday, monday);

        assertEquals(2, result);
    }

    @Test
    void givenSaturdayToSunday_whenCountingWorkingDays_thenReturnZero(){
        LocalDate saturday = LocalDate.of(2026,12,12);
        LocalDate sunday = LocalDate.of(2026,12,13);

        int result = workingDays.countDaysBetween(saturday, sunday);

        assertEquals(0, result);
    }

    @Test
    void givenMondayAndOneRequiredWorkingDay_whenCalculatingEndDate_thenReturnMonday(){
        LocalDate monday = LocalDate.of(2026,12,7);

        LocalDate result = workingDays.calculateEndDate(monday, 1);

        assertEquals(monday, result);
    }

    @Test
    void givenFridayAndTwoRequiredWorkingDays_whenCalculatingEndDate_thenReturnMonday(){
        LocalDate friday = LocalDate.of(2026,12,11);
        LocalDate expectedMonday = LocalDate.of(2026,12,14);

        LocalDate result = workingDays.calculateEndDate(friday, 2);

        assertEquals(expectedMonday, result);
    }

    @Test
    void givenSaturdayAndOneRequiredWorkingDay_whenCalculatingEndDate_thenReturnMonday(){
        LocalDate saturday = LocalDate.of(2026,12,12);
        LocalDate expectedMonday = LocalDate.of(2026,12,14);

        LocalDate result = workingDays.calculateEndDate(saturday, 1);

        assertEquals(expectedMonday, result);
    }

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
