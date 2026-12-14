package dk.smartprojectplanner.service;

import dk.smartprojectplanner.model.SubTask;
import dk.smartprojectplanner.repository.SubTaskRepository;
import dk.smartprojectplanner.utility.SubTaskValidator;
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
    private final SubTaskValidator subTaskValidator;

    /**
     * Initializes the SubTaskRepository object with start values
     *
     * @param subTaskRepository the repository object that spring injects when needed
     * @param taskService the service class for tasks
     * @param subTaskValidator the utility class used to validate subtasks
     */
    public SubTaskService(SubTaskRepository subTaskRepository, TaskService taskService, SubTaskValidator subTaskValidator) {
        this.subTaskRepository = subTaskRepository;
        this.taskService = taskService;
        this.subTaskValidator = subTaskValidator;
    }


    /**
     * Receives subTask object with data from controller class and calls validate method for exception handling
     *
     * @param subTask the parameter variable which holds the subtask object with data
     */
    public void save(SubTask subTask) {
        subTaskValidator.validate(subTask);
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

    /**
     * Receives a newly edited subtask and validates if it exists in the database, checks if the updated subtask task id matches
     * the old subtask task id.
     *
     * Calls update method in repository
     *
     * @param subTask the newly updated subtask object
     */
    public void editSubTask(SubTask subTask, int taskId, int subtaskId) {
        SubTask oldSubTask = subTaskRepository.findSubTaskById(subtaskId).orElseThrow(() -> new IllegalArgumentException("Subtask could not be found "));

        if (taskId != oldSubTask.getTaskId()) {
            throw new IllegalArgumentException("Task id does not match subtask. ");
        }

        subTaskValidator.validate(subTask);

        subTaskRepository.update(subTask, subtaskId);
    }

    /**
     * Receives subtask and validates if it exists in the database, checks if the subtask task id matches
     * the old subtask task id and then deletes the subtask
     *
     * @param taskId id of the task
     * @param subtaskId id of subtaskId
     */
    public void deleteSubTask(int taskId, int subtaskId) {
        SubTask oldSubTask = subTaskRepository.findSubTaskById(subtaskId).orElseThrow(() -> new IllegalArgumentException("Subtask could not be found "));

        if (taskId != oldSubTask.getTaskId()) {
            throw new IllegalArgumentException("Task id does not match subtask. ");
        }

        subTaskRepository.delete(subtaskId);
    }
}
