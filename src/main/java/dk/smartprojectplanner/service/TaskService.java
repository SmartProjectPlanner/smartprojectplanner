package dk.smartprojectplanner.service;


import dk.smartprojectplanner.model.Project;
import dk.smartprojectplanner.model.SubProject;
import dk.smartprojectplanner.model.Task;
import dk.smartprojectplanner.repository.ProjectRepository;
import dk.smartprojectplanner.repository.SubProjectRepository;
import dk.smartprojectplanner.repository.TaskRepository;
import dk.smartprojectplanner.utility.WorkingDays;
import org.springframework.stereotype.Service;
import java.time.LocalDate;
import java.util.List;

/**
 * Business logic for tasks. Validates a task before it is saved.
 */
@Service
public class TaskService {

    private final TaskRepository taskRepository;
    private final ProjectRepository projectRepository;
    private final WorkingDays workingDays;
    private final SubProjectRepository subprojectRepository;


    /**
     * Creates the service with the repositories it needs.
     * TaskRepository saves, updates and deletes tasks. ProjectRepository is used
     * to check that the project of a task exists and to read its start date.
     *
     * @param taskRepository    the repository for tasks
     * @param projectRepository the repository for projects
     * @param workingDays the utility for calculating working days
     * @param subprojectRepository the repository to find subprojects
     */
    public TaskService(TaskRepository taskRepository, ProjectRepository projectRepository,
                       WorkingDays workingDays, SubProjectRepository subprojectRepository) {
        this.taskRepository = taskRepository;
        this.projectRepository = projectRepository;
        this.workingDays = workingDays;
        this.subprojectRepository = subprojectRepository;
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
                .orElseThrow(() -> new IllegalArgumentException("The task does not exist."));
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
                .orElseThrow(() -> new IllegalArgumentException("The task does not exist."));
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
     * If the task belongs to a subproject, the subproject must exist, belong to the same project
     * and the start date of the task must lie within the start and end date of the subproject.
     *
     * @param task              the task to validate
     * @param projectManagerId  the id of the project manager
     * @throws IllegalArgumentException with the first rule that is broken
     */
    private void validate(Task task, int projectManagerId) {
        if (task.getTitle() == null || task.getTitle().isBlank()) {
            throw new IllegalArgumentException("Title must be filled out.");
        }
        if (task.getTitle().length() > 100) {
            throw new IllegalArgumentException("Title cannot be longer than 100 characters.");
        }
        if (task.getDescription() != null && task.getDescription().length() > 250) {
            throw new IllegalArgumentException("Description cannot be longer than 250 characters.");
        }
        if (task.getTimeEstimate() <= 0) {
            throw new IllegalArgumentException("Time estimate must be greater than 0.");
        }
        if (task.getTimeEstimate() > 99999.99) {
            throw new IllegalArgumentException("Time estimate cannot be higher than 99999.99 timer.");
        }
        if (task.getStartDate() == null) {
            throw new IllegalArgumentException("Start date must be filled out.");
        }

        Project project = getOwnedProject(task.getProjectId(), projectManagerId);

        if (task.getStartDate().isBefore(project.getStartDate())) {
            throw new IllegalArgumentException("Start date cannot be before the projects start date.");
        }
        if (task.getStartDate().isAfter(project.getDeadline())) {
            throw new IllegalArgumentException("Start date cannot be after the projects deadline.");
        }
        if (task.getSubprojectId() != null) {
            SubProject subProject = subprojectRepository.findById(task.getSubprojectId())
                    .orElseThrow(() -> new IllegalArgumentException("Subproject does not exist."));

            if (subProject.getProjectId() != task.getProjectId()) {
                throw new IllegalArgumentException("Subproject does not belong to this project.");
            }
            if (task.getStartDate().isBefore(subProject.getStartDate())
                            || task.getStartDate().isAfter(subProject.getEndDate())) {
                throw new IllegalArgumentException(
                        "Start date must be within the subprojects start and end date.");
            }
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
     * Finds all tasks in a subproject owned by the logged in project manager
     *
     * @param subprojectId the id of the subproject
     * @param projectManagerId the id of the logged in project manager
     * @return the tasks for the subproject ordered by start date or an empty list if there are none
     * @throws IllegalArgumentException if the subproject does not exist or its project belongs to another manager
     */
    public List<Task> getTasksForSubproject(int subprojectId, int projectManagerId){
        SubProject subproject = subprojectRepository.findById(subprojectId)
                .orElseThrow(() ->
                        new IllegalArgumentException("The subproject does not exist."));

        getOwnedProject(subproject.getProjectId(), projectManagerId);

        return taskRepository.findBySubprojectId(subprojectId);
    }

    public double calculateRequiredDailyHoursForTask(Task task, int projectManagerId){
        Project project = getOwnedProject(task.getProjectId(), projectManagerId);

        LocalDate relevantEndDate = project.getDeadline();

        if(task.getSubprojectId() != null){
            SubProject subproject = subprojectRepository
                    .findById(task.getSubprojectId())
                    .orElseThrow(() ->
                            new IllegalArgumentException("The subproject does not exist."));

            if(subproject.getProjectId() != task.getProjectId()){
                throw new IllegalArgumentException("The subproject does not belong to the project.");
            }

            relevantEndDate = subproject.getEndDate();
        }
        return calculateRequiredDailyHours(task, relevantEndDate);
    }

    /**
     * Calculates the daily number of hours required to complete a task before the relevant end date
     *
     * @param task the task with the start date and time estimate
     * @param relevantEndDate the projects deadline or subprojects end date
     * @return the required number of working hours per day
     * @throws IllegalArgumentException if the period contains no working days
     */
    public double calculateRequiredDailyHours(Task task, LocalDate relevantEndDate){
        int numberOfWorkingDays = workingDays.countDaysBetween(task.getStartDate(), relevantEndDate);

        if(numberOfWorkingDays <= 0){
            throw new IllegalArgumentException("The period must contain at least one working day.");
        }
        return task.getTimeEstimate() / numberOfWorkingDays;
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
