package dk.smartprojectplanner.utility;

import dk.smartprojectplanner.model.ProjectManager;
import org.springframework.stereotype.Component;

/**
 * Validates project manager data before it is used or saved.
 */
@Component
public class ProjectManagerValidator {

    /**
     * Checks if name is null/blank and checks if email is null or does not contain (@).
     *
     * @param projectManager object variable
     * @throws IllegalArgumentException if name can not be blank
     * @throws IllegalArgumentException if email is invalid
     */
    public void validate(ProjectManager projectManager) {
        if (projectManager.getName() == null || projectManager.getName().isBlank()) {
            throw new IllegalArgumentException("Name can not be blank");

        } else if (projectManager.getEmail() == null || !projectManager.getEmail().contains("@")) {
            throw new IllegalArgumentException("Email is invalid");
        }
    }
}