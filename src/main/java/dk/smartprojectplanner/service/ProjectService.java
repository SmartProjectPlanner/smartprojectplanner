package dk.smartprojectplanner.service;

import dk.smartprojectplanner.exceptions.NoAssociatesOnProjectException;
import dk.smartprojectplanner.model.Associate;
import dk.smartprojectplanner.model.Project;
import dk.smartprojectplanner.model.ProjectStatus;
import dk.smartprojectplanner.model.Task;
import dk.smartprojectplanner.repository.AssociateRepository;
import dk.smartprojectplanner.repository.ProjectAssociateRepository;
import dk.smartprojectplanner.repository.ProjectRepository;
import dk.smartprojectplanner.repository.TaskRepository;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Business logic for projects. Validates input before a project is saved.
 */
@Service
public class ProjectService {

    private final ProjectRepository projectRepository;

    private final ProjectAssociateRepository projectAssociateRepository;

    private final AssociateRepository associateRepository;

    private final TaskRepository taskRepository;

    private final TaskService taskService;


    /**
     * Creates the service with the repositories needed
     *
     * @param projectRepository             the repository used to save and find projects
     * @param projectAssociateRepository    the repository for project associates
     * @param associateRepository           the repository to find associates
     * @param taskRepository                the repository to calculate tasks time estimates
     * @param taskService                   the service used to find the planning status of tasks
     */
    public ProjectService(
            ProjectRepository projectRepository,
            ProjectAssociateRepository projectAssociateRepository,
            AssociateRepository associateRepository,
            TaskRepository taskRepository,
            TaskService taskService) {
        this.projectRepository = projectRepository;
        this.projectAssociateRepository = projectAssociateRepository;
        this.associateRepository = associateRepository;
        this.taskRepository = taskRepository;
        this.taskService = taskService;
    }

    /**
     * Validates and saves a new project.
     *
     * @param project the project to create
     * @throws IllegalArgumentException if the project has invalid values
     */
    public void createProject(Project project) {
        validate(project);
        projectRepository.save(project);
    }

    /**
     * Finds all projects owned by the given project manager.
     * Each project is given its calculated total time estimate
     *
     * @param projectManagerId  the id of the project manager
     * @return                  the projects of that manager with their total time estimate or an empty list if there are none
     */
    public List<Project> getProjectsForManager(int projectManagerId) {
        List<Project> projects = projectRepository.findByProjectManagerId(projectManagerId);

        for(Project project : projects) {
            double totalTimeEstimate = taskRepository.calculateTotalTimeEstimateByProjectId(project.getId());
            project.setTotalTimeEstimate(totalTimeEstimate);
            project.setStatus(calculateStatus(project.getId(), projectManagerId));
            project.setProgress(calculateProgress(project.getId(), projectManagerId));
        }
        return projects;
    }

    /**
     * Checks the project and throws an IllegalArgumentException with a message
     * for the user if something is invalid
     *
     * @param project the project to check
     */
    private void validate(Project project) {
        if (project.getTitle() == null || project.getTitle().isBlank()) {
            throw new IllegalArgumentException("Titel skal være udfyldt.");
        }
        if (project.getTitle().length() > 100) {
            throw new IllegalArgumentException("Titlen må højst være 100 tegn.");
        }
        if (project.getDescription() != null && project.getDescription().length() > 250) {
            throw new IllegalArgumentException("Beskrivelsen må højst være 250 tegn.");
        }
        if (project.getStartDate() == null) {
            throw new IllegalArgumentException("Startdato skal være udfyldt.");
        }
        if (project.getDeadline() == null) {
            throw new IllegalArgumentException("Deadline skal være udfyldt.");
        }
        if (project.getDeadline().isBefore(project.getStartDate())) {
            throw new IllegalArgumentException("Deadline kan ikke være før startdatoen.");
        }
    }

    /**
     * Deletes a project owned by the logged in project manager
     * @param projectId the id of the project to delete
     * @param projectManagerId the id of the project manager who owns the project
     */
    public void delete(int projectId, int projectManagerId) {
        int deletedRows = projectRepository.delete(projectId, projectManagerId);

        if (deletedRows == 0){
            throw new IllegalArgumentException("Projektet blev ikke fundet.");
        }
    }

    /**
     * Finds a project owned by the logged in project manager
     *
     * @param projectId the id of the project
     * @param projectManagerId the id of the project manager who owns the project
     * @return the requested project
     * @throws IllegalArgumentException if the project id does not exist or belongs to the logged in project manager
     */
    public Project getProjectById(int projectId, int projectManagerId){
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new IllegalArgumentException("The project does not exist."));


        if (project.getProjectManagerId() != projectManagerId) {
            throw new IllegalArgumentException("You do not have access to the project.");
        }
        return project;

        }

    /**
     * Gets the total time estimate for all tasks under a project
     * The project must belong to the logged in project manager
     *
     * @param projectId the id of the project
     * @param projectManagerId the id of the logged in project manager
     * @return the projects total time estimate in hours
     * @throws IllegalArgumentException if the project doesnt exist or belongs to another project manager
     */
        public double getTotalTimeEstimate(int projectId, int projectManagerId){
        getProjectById(projectId, projectManagerId);

        return taskRepository.calculateTotalTimeEstimateByProjectId(projectId);
        }

    /**
     * uses validate method to check if user info is okay, then throws exception if project manager id from session does not matche
     * the projects project manager id. Then call repository update method
     *
     * @param project the objects which contains info about newly created project
     * @param projectManagerId id of user session
     */
    public void updateProject(Project project, int projectManagerId) {
        validate(project);
        projectRepository.update(project, projectManagerId);

    }

    /**
     * Adds associate to a project if they are not already assigned to it.
     * @param projectId         project objects id
     * @param associateId       associate objects id
     * @param projectManagerId  projectManager objects id
     */
    public void addAssociate(int projectId, int associateId, int projectManagerId) {

        getProjectById(projectId, projectManagerId);

        associateRepository.findById(associateId)
                .orElseThrow(() -> new IllegalArgumentException("Associate with id: " + associateId + " was not found"));
        if (projectAssociateRepository.isAssigned(projectId, associateId)) {
            throw new IllegalArgumentException("The associate you are trying to assign, is already assigned to this project.");
        }
        projectAssociateRepository.assign(projectId,associateId);
    }


    /**
     * Removes an associate from a project if they are assigned to it.
     * @param projectId         project objects id
     * @param associateId       associate objects id
     * @param projectManagerId  projectManager objects id
     */
    public void removeAssociate(int projectId, int associateId, int projectManagerId) {
        getProjectById(projectId, projectManagerId);

        boolean removed = projectAssociateRepository.unassign(projectId,associateId);

        if (!removed) {
            throw new IllegalArgumentException("The associate is not assigned to this project.");
        }
    }

    /**
     * Gets all associates assigned to a specific project
     * @param projectId         project objects id
     * @param projectManagerId  projectManager objects id
     * @return returns a list of associates that is assigned to a given project
     */
    public List<Associate> getAssociates(int projectId, int projectManagerId) {

        getProjectById(projectId, projectManagerId);

        List<Associate> associates = projectAssociateRepository.findAssociatesByProjectId(projectId);

        if (associates.isEmpty()) {
            throw new NoAssociatesOnProjectException("There are not yet any associates assigned to this project.");
        }

        return associates;
    }

    /**
     * Calculates the status of a project from its tasks. A delayed task outweighs
     * an unplanned one, so a known delay is never hidden
     *
     * @param projectId         the id of the project
     * @param projectManagerId  the id of the project manager who own the project
     * @return                  AT_RISK if any task is delayed, NOT_PLANNED if any task has no planned hours
     *                          or there are no tasks, otherwise ON_TRACK
     */
    public ProjectStatus calculateStatus(int projectId, int projectManagerId) {
        List<Task> tasks = taskService.getTasksForProject(projectId, projectManagerId);
        boolean unplanned = tasks.isEmpty();

        for (Task task : tasks) {
            if (!task.isDone()) {
                taskService.calculateTaskPlanningStatus(task, projectManagerId);

                if (task.isDelayed()) {
                    return ProjectStatus.AT_RISK;
                }
                if (task.getExpectedEndDate() == null) {
                    unplanned = true;
                }
            }
        }

        if (unplanned) {
            return ProjectStatus.NOT_PLANNED;
        }
        return ProjectStatus.ON_TRACK;
    }

    /**
     * Calculates how many of the tasks in a project are done.
     *
     * @param projectId         the id of the project
     * @param projectManagerId  the id of the project manager who owns the project
     * @return                  the percentage of done tasks rounded down or 0 if there are no tasks
     */
    private int calculateProgress(int projectId, int projectManagerId) {
        List<Task> tasks = taskService.getTasksForProject(projectId, projectManagerId);

        if (tasks.isEmpty()) {
            return 0;
        }

        int doneTasks = 0;

        for (Task task : tasks) {
            if (task.isDone()) {
                doneTasks++;
            }
        }
        return doneTasks * 100 / tasks.size();
    }
}