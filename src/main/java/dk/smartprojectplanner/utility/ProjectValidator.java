package dk.smartprojectplanner.utility;

import dk.smartprojectplanner.model.Project;
import org.springframework.stereotype.Component;

/**
 * Utility class used to validate projects.
 */
@Component
public class ProjectValidator {

    /**
     * Checks the project and throws an IllegalArgumentException with a message
     * for the user if something is invalid.
     *
     * @param project the project to check
     * @throws IllegalArgumentException with the first rule that is broken
     */
    public void validate(Project project) {
        if (project.getTitle() == null || project.getTitle().isBlank()) {
            throw new IllegalArgumentException("Title must be filled out.");
        }
        if (project.getTitle().length() > 100) {
            throw new IllegalArgumentException("Title must not be greater than 100 characters.");
        }
        if (project.getDescription() != null && project.getDescription().length() > 250) {
            throw new IllegalArgumentException("Description must not be greater than 250 characters.");
        }
        if (project.getStartDate() == null) {
            throw new IllegalArgumentException("Start date must be filled out.");
        }
        if (project.getDeadline() == null) {
            throw new IllegalArgumentException("Deadline must be filled out.");
        }
        if (project.getDeadline().isBefore(project.getStartDate())) {
            throw new IllegalArgumentException("Deadline cannot be before the start date.");
        }
    }
}