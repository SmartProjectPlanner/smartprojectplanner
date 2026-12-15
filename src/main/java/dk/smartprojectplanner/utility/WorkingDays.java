package dk.smartprojectplanner.utility;

import org.springframework.stereotype.Component;

import java.time.DayOfWeek;
import java.time.LocalDate;

/**
 * Utility methods for calculations regarding working days.
 * Working day = Monday to Friday.
 */
@Component
public class WorkingDays {

    /**
     * Checks whether a given date is a working day.
     *
     * @param date the date being checked
     * @return true if the date is Monday to Friday
     *         if not false
     */
    public boolean isWorkingDay(LocalDate date) {
        DayOfWeek day = date.getDayOfWeek();

        return day != DayOfWeek.SATURDAY && day != DayOfWeek.SUNDAY;
    }

    /**
     * Counts working days between the start date of the task and the end date/deadline of the associated project or subproject.
     * Start date and end date are included if they are working days.
     *
     * @param startDate the tasks start date
     * @param endDate   if the task belongs directly to a project then the projects deadline
     *                  if the task belongs to a subproject then the end date of that subproject
     * @return the number of working days in the period. int - the result is a whole number of working days
     */
    public int countDaysBetween(LocalDate startDate, LocalDate endDate) {
        int workingDays = 0;
        LocalDate currentDate = startDate;

        //while loop as long as currentDate isn't after the endDate
        while (!currentDate.isAfter(endDate)) {
            if (isWorkingDay(currentDate)) {
                workingDays++;
            }

            currentDate = currentDate.plusDays(1);
        }
        return workingDays;
    }

    /**
     * Calculates an end date by counting a required number of working days from a given start date.
     * The startDate is included if it is a working day (if the starDate is during a weekend,
     * counting begins on the next Monday).
     *
     * @param startDate the date the calculation begins
     * @param requiredWorkingDays the number of working days required(from dividing tasks total estimated hours
     *                            by the total planned hours pr day and rounding up)
     * @return the date of the final required working day
     * @throws IllegalArgumentException if the requiredWorkingDays is less than or equal to zero
     */
    public LocalDate calculateEndDate(LocalDate startDate, int requiredWorkingDays) {
        if (requiredWorkingDays <= 0) {
            throw new IllegalArgumentException("Required working days must be greater than zero.");
        }
        LocalDate currentDate = startDate;
        int countedWorkingDays = 0;

        while (countedWorkingDays < requiredWorkingDays) {
            if (isWorkingDay(currentDate)) {
                countedWorkingDays++;
            }

            if (countedWorkingDays < requiredWorkingDays) {
                currentDate = currentDate.plusDays(1);
            }
        }
        return currentDate;
    }
}