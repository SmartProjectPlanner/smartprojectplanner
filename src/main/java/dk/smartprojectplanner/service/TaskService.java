package dk.smartprojectplanner.service;


import dk.smartprojectplanner.model.Project;
import dk.smartprojectplanner.model.Task;
import dk.smartprojectplanner.repository.ProjectRepository;
import dk.smartprojectplanner.repository.TaskRepository;
import org.springframework.stereotype.Service;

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
     * @param task  the task to create
     * @throws IllegalArgumentException if the task has invalid values
     */
    public void createTask(Task task) {
        validate(task);
        taskRepository.save(task);
    }

    /**
     * Validates and updates an existing task. The project of a task cannot be changed,
     * so the project id is always taken from the stored task, not the form.
     *
     * @param task  the task with the new values - its id says which task to update
     * @throws IllegalArgumentException if the task does not exist or is invalid
     */
    public void updateTask(Task task) {
        Task existing = taskRepository.findById(task.getId())
                .orElseThrow(() -> new IllegalArgumentException("Opgaven findes ikke."));
        task.setProjectId(existing.getProjectId());
        validate(task);
        taskRepository.update(task);
    }

    /**
     * Deletes a task. Anything that belongs to the task is deleted with it (ON DELETE CASCADE).
     *
     * @param id    the id of the task to delete
     * @throws IllegalArgumentException if no task has that id
     */
    public void deleteTask(int id) {
        if (taskRepository.delete(id) == 0) {
            throw new IllegalArgumentException("Opgaven findes ikke.");
        }
    }

    /**
     * Checks all rules for a task before it is saved.
     * TODO: check that the subproject belongs to the same project, when SubProjectRepository exists.
     *
     * @param task the task to validate
     * @throws IllegalArgumentException with the first rule that is broken
     */
    private void validate(Task task) {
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

        Project project = projectRepository.findById(task.getProjectId());
        if (project == null) {
            throw new IllegalArgumentException("Projektet findes ikke.");
        }
        if (task.getStartDate().isBefore(project.getStartDate())) {
            throw new IllegalArgumentException("Startdatoen kan ikke ligge før projektets startdato.");
        }
    }
}
