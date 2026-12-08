package dk.smartprojectplanner.service;

import dk.smartprojectplanner.model.SubTask;
import dk.smartprojectplanner.repository.SubTaskRepository;
import org.springframework.stereotype.Service;

/**
 * Class that handles the business logic of http requests/responds from controller before calling repository methods
 * */
@Service
public class SubTaskService {


    /**
     * The dependency spring injects
     *
     * Spring creates and manages the SubTaskRepository bean
     */
    private final SubTaskRepository subTaskRepository;

    /**
     * Initializes the SubTaskRepository object with start values
     *
     * @param subTaskRepository the repository object that spring injects when needed
     */
    public SubTaskService(SubTaskRepository subTaskRepository) {
        this.subTaskRepository = subTaskRepository;
    }

    /**
     * Validates and throws an exception if a title is blank/null/100 + characters
     *
     * @param subTask the variable which holds a subtask object from a http responds
     */
    public void validate(SubTask subTask) {
        if(subTask.getTitle() == null || subTask.getTitle().isBlank()) {
            throw new IllegalArgumentException("Title has to be filled out. ");
        } else if(subTask.getTitle().length() > 100) {
            throw new IllegalArgumentException("Title can not be more then 100 characters. ");
        }
    }

    /**
     * Receives subTask object with data from controller class and calls validate method for exception handling
     *
     * @param subTask the parameter variable which holds the subtask object with data
     */
    public void save(SubTask subTask) {
        validate(subTask);
        subTaskRepository.save(subTask);
    }



}
