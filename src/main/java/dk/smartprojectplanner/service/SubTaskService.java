package dk.smartprojectplanner.service;

import dk.smartprojectplanner.model.Project;
import dk.smartprojectplanner.model.SubProject;
import dk.smartprojectplanner.model.SubTask;
import dk.smartprojectplanner.model.Task;
import dk.smartprojectplanner.repository.SubTaskRepository;
import dk.smartprojectplanner.utility.SubTaskValidator;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Class that handles the business logic of subtask, validates it before action is taken
 * */
@Service
public class SubTaskService {


    /**
     * The dependency spring injects
     *
     * Spring creates and manages the beans
     */
    private final SubTaskRepository subTaskRepository;
    private final TaskService taskService;
    private final SubTaskValidator subTaskValidator;

    /**
     * Initializes the SubTaskService class with the required dependencies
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
     * Receives subTask object with data from controller class and calls validate method for validating and for throwing exceptions
     *
     * @param subTask the parameter variable which holds the subtask object with data
     * @param projectId the id of the project the subtask will be saved to
     * @param projectManagerId the id of the project manager
     */
    public void save(SubTask subTask, int projectId, int projectManagerId) {
        validate(subTask, projectId, projectManagerId);
        subTaskRepository.save(subTask);
    }

    /**
     * gets all subtasks in a list from a specific task id.
     *
     * @param projectId id of the project the task belong to
     * @param taskId id of the task the subtasks belong to
     * @param projectManagerId id of the project manager
     * @return list of subtasks by task id
     */
    public List<SubTask> getAllSubTaskForTask(int projectId, int taskId, int projectManagerId) {
        taskService.getTaskById(projectId, taskId, projectManagerId);
        return subTaskRepository.findAllById(taskId);
    }

    /**
     * Receives a newly edited subtask and checks if the supplied subtasks task id matches the old id.
     * Calls update method in repository
     *
     * @param subTask the newly updated subtask object
     * @param projectId the id of the project the subtask belong to
     * @param taskId the id of the task the subtask belongs to
     * @param subtaskId the id of the subtask being updated
     * @param projectManagerId the id of the project manager
     */
    public void editSubTask(SubTask subTask, int projectId, int taskId, int subtaskId, int projectManagerId) {
        SubTask oldSubTask = subTaskRepository.findSubTaskById(subtaskId).orElseThrow(() -> new IllegalArgumentException("Subtask could not be found "));

        if (taskId != oldSubTask.getTaskId()) {
            throw new IllegalArgumentException("Task id does not match subtask. ");
        }

        validate(subTask, projectId, projectManagerId);

        subTaskRepository.update(subTask, subtaskId);
    }

    /**
     * Finds the subtask in the database through its id and checks if its task id matches the current task id. Validates the subtask
     * and calls repository to delete the subtask
     *
     * @param projectId id of the project the subtask belongs to
     * @param taskId id of the task the subtask belongs to
     * @param subtaskId id of subtask that is being deleted
     * @param projectManagerId id of the project manager
     */
    public void deleteSubTask(int projectId, int taskId, int subtaskId, int projectManagerId) {
        SubTask oldSubTask = subTaskRepository.findSubTaskById(subtaskId).orElseThrow(() -> new IllegalArgumentException("Subtask could not be found "));

        if (taskId != oldSubTask.getTaskId()) {
            throw new IllegalArgumentException("Task id does not match subtask. ");
        }

        validate(oldSubTask, projectId, projectManagerId);
        subTaskRepository.delete(subtaskId);
    }

    /**
     * Validates a subtask through subTaskValidator and checks if its task id matches the tasks id
     *
     * @param subTask the object being validated
     * @param projectId id of the project the subtask belongs to
     * @param projectManagerId the logged in project manager
     */
    private void validate(SubTask subTask, int projectId, int projectManagerId) {
        subTaskValidator.validate(subTask);

        Task task = taskService.getTaskById(projectId, subTask.getTaskId(), projectManagerId);

        if(subTask.getTaskId() != task.getId()) {
            throw new IllegalArgumentException("The subtask does not belong to the task.");
    }
}
}
