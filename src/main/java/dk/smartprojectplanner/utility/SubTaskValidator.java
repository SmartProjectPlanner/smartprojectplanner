package dk.smartprojectplanner.utility;

import dk.smartprojectplanner.model.SubTask;
import org.springframework.stereotype.Component;

/**
 * Validates subtask data before it is used or saved.
 */
@Component
public class SubTaskValidator {

    /**
     * Validates a subtask.
     *
     * @param subTask the variable which holds a subtask object from an http request
     * @throws IllegalArgumentException if the title is null or blank,
     *                                  or if the title is longer than 100 characters
     */
    public void validate(SubTask subTask) {
        if(subTask.getTitle() == null || subTask.getTitle().isBlank()) {
            throw new IllegalArgumentException("Title has to be filled out.");
        } else if(subTask.getTitle().length() > 100) {
            throw new IllegalArgumentException("Title must not be greater than 100 characters.");
        }
    }
}