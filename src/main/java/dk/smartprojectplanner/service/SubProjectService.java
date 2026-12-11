package dk.smartprojectplanner.service;

import dk.smartprojectplanner.model.Project;
import dk.smartprojectplanner.model.SubProject;
import dk.smartprojectplanner.model.Task;
import dk.smartprojectplanner.repository.SubProjectRepository;
import dk.smartprojectplanner.repository.TaskRepository;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Business logic for subprojects. Validates a subproject before it is saved.
 */
@Service
public class SubProjectService {

    private final SubProjectRepository subProjectRepository;
    private final ProjectService projectService;
    private final TaskRepository taskRepository;


    /**
     * Creates the service with what it needs.
     * ProjectService is used to check that the project exists and belongs to the
     * project manager, and to read the start date and deadline of the project.
     *
     * @param subProjectRepository  the repository for subprojects
     * @param projectService        the service used to find a project owned by the manager
     * @param taskRepository the repository to find tasks and calculate time estimates
     */
    public SubProjectService(SubProjectRepository subProjectRepository, ProjectService projectService,
                             TaskRepository taskRepository) {
        this.subProjectRepository = subProjectRepository;
        this.projectService = projectService;
        this.taskRepository = taskRepository;
    }

    /**
     * Validates and saves a new subproject.
     *
     * @param subProject        the subproject to create
     * @param projectManagerId  the id of the logged in project manager
     * @throws IllegalArgumentException if the subproject has invalid values or the project is not owned by the manager
     */
    public void createSubProject(SubProject subProject, int projectManagerId) {
        validate(subProject, projectManagerId);
        subProjectRepository.save(subProject);
    }

    /**
     * Finds a subproject and checks that its project belongs to the logged in project manager
     *
     * @param subprojectId the id of the subproject
     * @param projectManagerId the id of the logged in project manager
     * @return the requested subproject
     * @throws IllegalArgumentException if the subproject does not exist or access is denied
     */
    public SubProject getSubprojectById(int subprojectId, int projectManagerId){
        SubProject subproject = subProjectRepository.findById(subprojectId)
                .orElseThrow(() ->
                        new IllegalArgumentException("The subproject does not exist."));

        projectService.getProjectById(subproject.getProjectId(), projectManagerId);

        return subproject;
    }

    /**
     * Validates and updates an existing subproject. The project of a subproject cannot be changed,
     * so the project id is always taken from the stored subproject, not the form.
     * The change is rejected if a task in the subproject would start outside the ned dates.
     *
     * @param subProject        the subproject with the new values, its id says which one to update
     * @param projectManagerId  the id of the logged in project manager
     * @throws IllegalArgumentException if the subproject does not exist, is invalid, is not owned by the
     *                                  manager, or a task would start outside the new dates
     */
    public void updateSubProject(SubProject subProject, int projectManagerId) {
        SubProject existing = subProjectRepository.findById(subProject.getId())
                .orElseThrow(() -> new IllegalArgumentException("The subproject does not exist."));
        subProject.setProjectId(existing.getProjectId());
        validate(subProject, projectManagerId);

        for (Task task : taskRepository.findBySubprojectId(subProject.getId())) {
            if (task.getStartDate().isBefore(subProject.getStartDate())
                    || task.getStartDate().isAfter(subProject.getEndDate())) {
                throw new IllegalArgumentException("A task in the subproject would start outside the new dates.");
            }
        }
        subProjectRepository.update(subProject);
    }

    /**
     * Delete a subproject in a project owned by the logged in project manager.
     * Tasks in the subproject are deleted with it (DELETE ON CASCADE).
     *
     * @param id                the id of the subproject to delete
     * @param projectManagerId  the id of the logged in project manager
     * @throws IllegalArgumentException if no subproject has that id, or the project is not owned by the manager
     */
    public void deleteSubProject(int id, int projectManagerId) {
        SubProject existing = subProjectRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("The subproject does not exist."));
        projectService.getProjectById(existing.getProjectId(), projectManagerId);
        subProjectRepository.delete(id);
    }

    /**
     * Finds all subprojects in a project owned by the logged in project manager.
     *
     * @param projectId         the id of the project
     * @param projectManagerId  the id of the logged in project manager
     * @return                  the subprojects of the project ordered by start date, or an empty list if there are none
     * @throws IllegalArgumentException if the project does not exist or belongs to another manager
     */
    public List<SubProject> getSubProjectsForProject(int projectId, int projectManagerId) {
        projectService.getProjectById(projectId, projectManagerId);
        return subProjectRepository.findByProjectId(projectId);
    }

    /**
     * Gets the total time estimate for tasks under a subproject
     * The subproject must belong to a project owned by the logged in project manager
     * @param subprojectId the id of the subproject
     * @param projectManagerId the id of the logged in project manager
     * @return the subprojects total time estimate in hours
     * @throws IllegalArgumentException if the subproject does not exist or its project belongs to another manager
     */
    public double getTotalTimeEstimate(int subprojectId, int projectManagerId){
        SubProject subproject = subProjectRepository.findById(subprojectId)
                .orElseThrow(() ->
                        new IllegalArgumentException("The subproject does not exist.")
                );

        projectService.getProjectById(subproject.getProjectId(), projectManagerId);

        return taskRepository.calculateTotalTimeEstimateBySubprojectId(subprojectId);
    }

    /**
     * Checks all rules for a subproject before it is saved.
     *
     * @param subProject        the subproject to validate
     * @param projectManagerId  the id of the project manager
     * @throws IllegalArgumentException with the first rule that is broken
     */
    private void validate(SubProject subProject, int projectManagerId) {
        if (subProject.getTitle() == null || subProject.getTitle().isBlank()) {
            throw new IllegalArgumentException("Title must be filled out.");
        }
        if (subProject.getTitle().length() > 100) {
            throw new IllegalArgumentException("Title cannot be higher than 100 characters.");
        }
        if (subProject.getDescription() != null && subProject.getDescription().length() > 250) {
            throw new IllegalArgumentException("Description cannot be higher than 250 characters.");
        }
        if (subProject.getStartDate() == null) {
            throw new IllegalArgumentException("Start date must be filled out.");
        }
        if (subProject.getEndDate() == null) {
            throw new IllegalArgumentException("End date must be filled out.");
        }
        if (subProject.getEndDate().isBefore(subProject.getStartDate())) {
            throw new IllegalArgumentException("End date cannot be before the subprojects start date.");
        }

        Project project = projectService.getProjectById(subProject.getProjectId(), projectManagerId);

        if (subProject.getStartDate().isBefore(project.getStartDate())) {
            throw new IllegalArgumentException("Start date cannot be before the projects start date.");
        }
        if (subProject.getEndDate().isAfter(project.getDeadline())) {
            throw new IllegalArgumentException("End date cannot be after the projects deadline.");
        }
    }
}