package dk.smartprojectplanner.service;

import dk.smartprojectplanner.model.SubTask;
import dk.smartprojectplanner.repository.SubTaskRepository;
import org.springframework.stereotype.Service;

import java.util.List;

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
    private final TaskService taskService;

    /**
     * Initializes the SubTaskRepository object with start values
     *
     * @param subTaskRepository the repository object that spring injects when needed
     */
    public SubTaskService(SubTaskRepository subTaskRepository, TaskService taskService) {
        this.subTaskRepository = subTaskRepository;
        this.taskService = taskService;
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

    /**
     * gets all tasks in a list from a specific task id
     *
     * @param projectId id of the project
     * @param taskId id of the task
     * @param projectManagerId id of the project manager
     * @return list of tasks by task id
     */
    public List<SubTask> getAllSubTaskForTask(int projectId, int taskId, int projectManagerId) {
        taskService.getTaskById(projectId, taskId, projectManagerId);
        return subTaskRepository.findAllById(taskId);
    }

    

}
