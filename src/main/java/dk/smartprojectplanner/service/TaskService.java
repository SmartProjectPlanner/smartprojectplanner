package dk.smartprojectplanner.service;


import dk.smartprojectplanner.model.Project;
import dk.smartprojectplanner.model.Task;
import dk.smartprojectplanner.repository.ProjectRepository;
import dk.smartprojectplanner.repository.TaskRepository;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Business logic for tasks. Validates a task before it is saved.
 */
@Service
public class TaskService {

    private final TaskRepository taskRepository;
    private final ProjectRepository projectRepository;


    /**
     * Creates the service with the repositories it needs.
     * TaskRepository saves, updates and deletes tasks. ProjectRepository is used
     * to check that the project of a task exists and to read its start date.
     *
     * @param taskRepository    the repository for tasks
     * @param projectRepository the repository for projects
     */
    public TaskService(TaskRepository taskRepository, ProjectRepository projectRepository) {
        this.taskRepository = taskRepository;
        this.projectRepository = projectRepository;
    }

    /**
     * Validates and saves a new task.
     *
     * @param task              the task to create
     * @param projectManagerId  the id of the logged in project manager
     * @throws IllegalArgumentException if the task has invalid values or the project is not owned by the manager
     */
    public void createTask(Task task, int projectManagerId) {
        validate(task, projectManagerId);
        taskRepository.save(task);
    }

    /**
     * Validates and updates an existing task. The project of a task cannot be changed,
     * so the project id is always taken from the stored task, not the form.
     *
     * @param task              the task with the new values - its id says which task to update
     * @param projectManagerId  the id of the logged in project manager
     * @throws IllegalArgumentException if the task does not exist, is invalid or is not owned by the manager
     */
    public void updateTask(Task task, int projectManagerId) {
        Task existing = taskRepository.findById(task.getId())
                .orElseThrow(() -> new IllegalArgumentException("Opgaven findes ikke."));
        task.setProjectId(existing.getProjectId());
        validate(task, projectManagerId);
        taskRepository.update(task);
    }

    /**
     * Deletes a task. Anything that belongs to the task is deleted with it (ON DELETE CASCADE).
     *
     * @param id                the id of the task to delete
     * @param projectManagerId  the id of the logged in project manager
     * @throws IllegalArgumentException if no task has that id, or the project is not owned by the manager
     */
    public void deleteTask(int id, int projectManagerId) {
        Task existing = taskRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Opgaven findes ikke."));
        getOwnedProject(existing.getProjectId(), projectManagerId);
        taskRepository.delete(id);
    }

    /**
     * Finds a project and checks that it belongs to the given project manager.
     *
     * @param projectId         the id of the project
     * @param projectManagerId  the id of the project manager that must own it
     * @return                  the project
     * @throws IllegalArgumentException if the project does not exist or belong to someone else
     */
    private Project getOwnedProject(int projectId, int projectManagerId) {
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new IllegalArgumentException("The project does not exist."));

        if (project.getProjectManagerId() != projectManagerId) {
            throw new IllegalArgumentException("You do not have access to the project.");
        }
        return project;
    }

    /**
     * Checks all rules for a task before it is saved.
     * TODO: check that the subproject belongs to the same project, when SubProjectRepository exists.
     *
     * @param task              the task to validate
     * @param projectManagerId  the id of the project manager
     * @throws IllegalArgumentException with the first rule that is broken
     */
    private void validate(Task task, int projectManagerId) {
        if (task.getTitle() == null || task.getTitle().isBlank()) {
            throw new IllegalArgumentException("Titel skal være udfyldt.");
        }
        if (task.getTitle().length() > 100) {
            throw new IllegalArgumentException("Titlen må højst være 100 tegn.");
        }
        if (task.getDescription() != null && task.getDescription().length() > 250) {
            throw new IllegalArgumentException("Beskrivelsen må højst være 250 tegn.");
        }
        if (task.getTimeEstimate() <= 0) {
            throw new IllegalArgumentException("Tidsestimatet skal være større end 0.");
        }
        if (task.getTimeEstimate() > 99999.99) {
            throw new IllegalArgumentException("Tidsestimatet må højst være 99999,99 timer.");
        }
        if (task.getStartDate() == null) {
            throw new IllegalArgumentException("Startdato skal være udfyldt.");
        }

        Project project = getOwnedProject(task.getProjectId(), projectManagerId);

        if (task.getStartDate().isBefore(project.getStartDate())) {
            throw new IllegalArgumentException("Startdatoen kan ikke ligge før projektets startdato.");
        }
        if (task.getStartDate().isAfter(project.getDeadline())) {
            throw new IllegalArgumentException("Startdatoen kan ikke ligge efter projektets deadline.");
        }
    }

    /**
     * Finds all tasks in a project owned by the logged in project manager.
     *
     * @param projectId         the id of the project
     * @param projectManagerId  the id of the logged in project manager
     * @return                  the task of the project ordered by start date, or an empty list of there are none
     * @throws IllegalArgumentException if the project does not exist or belongs to another manager
     */
    public List<Task> getTasksForProject(int projectId, int projectManagerId) {
        getOwnedProject(projectId, projectManagerId);
        return taskRepository.findByProjectId(projectId);
    }


    /**
     * Finds task by task id and validates if the tasks project id matches the actual project id
     *
     * @param projectId the id of the project, used for validating if the task project id matches the actual project id
     * @param taskId the id of the task, used for calling repository method findById
     * @param projectManagerId the id of the project manager, used for getOwnedProject method which
     *                        validates if the manager id matches to the project matches the manager id of the logged in user
     * @throws IllegalArgumentException if the project id of task does not match actual project id
     * @return the task object from repository
     */
    public Task getTaskById(int projectId , int taskId, int projectManagerId) {

        Task task = taskRepository.findById(taskId).orElseThrow(() -> new IllegalArgumentException("task could not be found. "));

        getOwnedProject(task.getProjectId(), projectManagerId);

        if (task.getProjectId() != projectId) {
            throw new IllegalArgumentException("This task does not belong to this project. ");
        }

        return task;
    }



}
