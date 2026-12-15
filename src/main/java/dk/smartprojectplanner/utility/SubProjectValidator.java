package dk.smartprojectplanner.utility;

import dk.smartprojectplanner.model.Project;
import dk.smartprojectplanner.model.SubProject;
import org.springframework.stereotype.Component;

@Component
public class SubProjectValidator {

    /**
     * Checks the fields of a subproject before it is saved.
     *
     * @param subProject the subproject to validate
     * @throws IllegalArgumentException with the first rule that is broken
     */
    public void validate(SubProject subProject) {
        if (subProject.getTitle() == null || subProject.getTitle().isBlank()) {
            throw new IllegalArgumentException("Title must be filled out.");
        }
        if (subProject.getTitle().length() > 100) {
            throw new IllegalArgumentException("Title must not be greater than 100 characters.");
        }
        if (subProject.getDescription() != null && subProject.getDescription().length() > 250) {
            throw new IllegalArgumentException("Description must not be greater than 250 characters.");
        }
        if (subProject.getStartDate() == null) {
            throw new IllegalArgumentException("Start date must be filled out.");
        }
        if (subProject.getEndDate() == null) {
            throw new IllegalArgumentException("End date must be filled out.");
        }
        if (subProject.getEndDate().isBefore(subProject.getStartDate())) {
            throw new IllegalArgumentException("End date cannot be before the subprojects start date.");
        }
    }

    /**
     * Checks that the dates of a subproject lie within the start date and deadline of its project.
     *
     * @param subProject the subproject to validate
     * @param project    the project the subproject belongs to
     * @throws IllegalArgumentException with the first rule that is broken
     */
    public void validateProjectDates(SubProject subProject, Project project) {
        if (subProject.getStartDate().isBefore(project.getStartDate())) {
            throw new IllegalArgumentException("Start date cannot be before the projects start date.");
        }
        if (subProject.getEndDate().isAfter(project.getDeadline())) {
            throw new IllegalArgumentException("End date cannot be after the projects deadline.");
        }
    }
}