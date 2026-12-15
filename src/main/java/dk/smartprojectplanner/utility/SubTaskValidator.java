package dk.smartprojectplanner.utility;

import dk.smartprojectplanner.model.SubTask;
import org.springframework.stereotype.Component;

@Component
public class SubTaskValidator {

    /**
     * Validates and throws an exception if a title is blank/null/100 + characters
     *
     * @param subTask the variable which holds a subtask object from an http responds
     */
    public void validate(SubTask subTask) {
        if(subTask.getTitle() == null || subTask.getTitle().isBlank()) {
            throw new IllegalArgumentException("Title has to be filled out. ");
        } else if(subTask.getTitle().length() > 100) {
            throw new IllegalArgumentException("Title can not be more then 100 characters. ");
        }
    }
}