package dk.smartprojectplanner.utility;

import dk.smartprojectplanner.model.Project;
import dk.smartprojectplanner.model.SubProject;
import dk.smartprojectplanner.model.Task;
import org.springframework.stereotype.Component;

/**
 * Validates task data before it is saves, including that the task fits within
 * the dates of its project or subproject.
 * Uses WorkingDays to check that the period contains at least one working day.
 */
@Component
public class TaskValidator {

    private final WorkingDays workingDays;

    /**
     * Creates the validator.
     *
     * @param workingDays   the utility used to count working days between two dates
     */
    public TaskValidator(WorkingDays workingDays){
        this.workingDays = workingDays;
    }

    /**
     * Checks the fields of a task before it is saved.
     *
     * @param task the task to validate
     * @throws IllegalArgumentException with the first rule that is broken
     */
    public void validate(Task task) {
        if (task.getTitle() == null || task.getTitle().isBlank()) {
            throw new IllegalArgumentException("Title must be filled out.");
        }
        if (task.getTitle().length() > 100) {
            throw new IllegalArgumentException("Title must not be greater than 100 characters.");
        }
        if (task.getDescription() != null && task.getDescription().length() > 250) {
            throw new IllegalArgumentException("Description must not be greater than 250 characters.");
        }
        if (task.getTimeEstimate() <= 0) {
            throw new IllegalArgumentException("Time estimate must be greater than 0.");
        }
        if (task.getTimeEstimate() > 99999.99) {
            throw new IllegalArgumentException("Time estimate most not be higher than 99999.99 hours.");
        }
        if (task.getStartDate() == null) {
            throw new IllegalArgumentException("Start date must be filled out.");
        }
    }

    /**
     * Checks that the start date of a task lies within the start date and deadline of its project.
     *
     * @param task    the task to validate
     * @param project the project the task belongs to
     * @throws IllegalArgumentException with the first rule that is broken
     */
    public void validateProjectDates(Task task, Project project) {
        if (task.getStartDate().isBefore(project.getStartDate())) {
            throw new IllegalArgumentException("Start date cannot be before the projects start date.");
        }
        if (task.getStartDate().isAfter(project.getDeadline())) {
            throw new IllegalArgumentException("Start date cannot be after the projects deadline.");
        }
        if(task.getSubprojectId() == null && workingDays.countDaysBetween(task.getStartDate(), project.getDeadline()) <= 0){
            throw new IllegalArgumentException("The period must contain at least one working day.");
        }
    }

    /**
     * Checks that the subproject belongs to the same project as the task
     * and that the start date of the task lies within the start and end date of the subproject.
     *
     * @param task       the task to validate
     * @param subProject the subproject the task belongs to
     * @throws IllegalArgumentException with the first rule that is broken
     */
    public void validateSubProjectDates(Task task, SubProject subProject) {
        if (subProject.getProjectId() != task.getProjectId()) {
            throw new IllegalArgumentException("Subproject does not belong to this project.");
        }
        if (task.getStartDate().isBefore(subProject.getStartDate())
                || task.getStartDate().isAfter(subProject.getEndDate())) {
            throw new IllegalArgumentException(
                    "Start date must be within the subprojects start and end date.");
        }
        if(workingDays.countDaysBetween(task.getStartDate(), subProject.getEndDate()) <= 0){
            throw new IllegalArgumentException("The period must contain at least one working day.");
        }
    }

    /**
     * Validates planned hours, they must be greater than 0.
     *
     * @param plannedHoursPerDay the planned hours per day for an associate on a task
     * @throws IllegalArgumentException if planned hours per day is 0 or less
     */
    public void validatePlannedHours(double plannedHoursPerDay) {
        if (plannedHoursPerDay <= 0) {
            throw new IllegalArgumentException("Planned hours per day must be greater than 0.");
        }
    }
}