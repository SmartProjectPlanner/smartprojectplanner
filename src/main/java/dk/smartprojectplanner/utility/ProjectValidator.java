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
     * for the user if something is invalid
     * @param project the project to check
     * @throws IllegalArgumentException with the first rule that is broken
     */
    public void validate(Project project) {
        if (project.getTitle() == null || project.getTitle().isBlank()) {
            throw new IllegalArgumentException("Titel skal være udfyldt.");
        }
        if (project.getTitle().length() > 100) {
            throw new IllegalArgumentException("Titlen må højst være 100 tegn.");
        }
        if (project.getDescription() != null && project.getDescription().length() > 250) {
            throw new IllegalArgumentException("Beskrivelsen må højst være 250 tegn.");
        }
        if (project.getStartDate() == null) {
            throw new IllegalArgumentException("Startdato skal være udfyldt.");
        }
        if (project.getDeadline() == null) {
            throw new IllegalArgumentException("Deadline skal være udfyldt.");
        }
        if (project.getDeadline().isBefore(project.getStartDate())) {
            throw new IllegalArgumentException("Deadline kan ikke være før startdatoen.");
        }
    }
}