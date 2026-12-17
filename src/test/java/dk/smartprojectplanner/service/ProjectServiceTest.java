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
import dk.smartprojectplanner.utility.ProjectValidator;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Unit tests for ProjectService. The repository is mocked, so no database is needed.
 */
@ExtendWith(MockitoExtension.class)
class ProjectServiceTest {

    @Mock
    private ProjectRepository projectRepository;

    @Mock
    private ProjectAssociateRepository projectAssociateRepository;

    @Mock
    private AssociateRepository associateRepository;

    @Mock
    private TaskRepository taskRepository;

    @Mock
    private TaskService taskService;

    @Spy
    private ProjectValidator projectValidator;

    @InjectMocks
    private ProjectService projectService;

    //----testData----

    /**
     * Builds a project that passes all validation rules.
     *
     * @return a valid project
     */
    private Project validProject() {
        Project project = new Project();
        project.setProjectManagerId(1);
        project.setTitle("My project");
        project.setDescription("A Description");
        project.setStartDate(LocalDate.of(2026, 12, 1));
        project.setDeadline(LocalDate.of(2026, 12, 23));
        return project;
    }

    /**
     * Builds a task that has planned hours, so it has an expected end date.
     *
     * @param delayed   whether the task is expected to finish too late
     * @return          a planned task
     */
    private Task plannedTask(boolean delayed) {
        Task task = new Task();
        task.setExpectedEndDate(LocalDate.of(2026, 12, 10));
        task.setDelayed(delayed);
        return task;
    }

    /**
     * Gives one project the given tasks and finds the status it is shown with.
     * The repository and the task service are mocked.
     *
     * @param tasks the tasks of the project, an empty list for a project without tasks
     * @return the calculated status of the project
     */
    private ProjectStatus statusFor(List<Task> tasks) {
        Project project = validProject();
        project.setId(10);

        when(projectRepository.findByProjectManagerId(1))
                .thenReturn(List.of(project));
        when(taskService.getTasksForProject(10, 1))
                .thenReturn(tasks);

        List<Project> projects = projectService.getProjectsForManager(1);

        return projects.get(0).getStatus();
    }

    /**
     * Private helping method to create an associate for testing
     * @return the created associate object
     */
    private Associate associate() {
        Associate associate = new Associate();
        associate.setId(5);
        associate.setName("Tester Torsten");
        associate.setEmail("TT@spp.dk");
        associate.setWorkingHoursPerDay(8.0);
        return associate;
    }

    //----createProject----

    /**
     * A valid project is passed on to the repository and saved.
     */
    @Test
    void createProject_validProject_savesProject() {
        Project project = validProject();

        projectService.createProject(project);

        verify(projectRepository).save(project);
    }

    /**
     * The description is optional, so a project without one is still saved.
     */
    @Test
    void createProject_descriptionIsOptional_savesProject() {
        Project project = validProject();
        project.setDescription(null);

        projectService.createProject(project);

        verify(projectRepository).save(project);
    }

    /**
     * A blank title is rejected and nothing is saved.
     */
    @Test
    void createProject_emptyTitle_throwsAndDoesNotSave() {
        Project project = validProject();
        project.setTitle("  ");

        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> projectService.createProject(project));

        assertEquals("Title must be filled out.", e.getMessage());
        verify(projectRepository, never()).save(any(Project.class));
    }

    /**
     * A title longer than 100 characters is rejected and nothing is saved.
     */
    @Test
    void createProject_titleTooLong_ThrowsAndDoesNotSave() {
        Project project = validProject();
        project.setTitle("a".repeat(101));

        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> projectService.createProject(project));

        assertEquals("Title must not be greater than 100 characters.", e.getMessage());
        verify(projectRepository, never()).save(any(Project.class));
    }

    /**
     * A description longer than 250 characters is rejected and nothing is saved.
     */
    @Test
    void createProject_descriptionTooLong_ThrowsAndDoesNotSave() {
        Project project = validProject();
        project.setDescription("a".repeat(251));

        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> projectService.createProject(project));

        assertEquals("Description must not be greater than 250 characters.", e.getMessage());
        verify(projectRepository, never()).save(any(Project.class));
    }

    /**
     * A missing start date is rejected and nothing is saved.
     */
    @Test
    void createProject_missingStartDate_throwsAndDoesNotSave() {
        Project project = validProject();
        project.setStartDate(null);

        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> projectService.createProject(project));

        assertEquals("Start date must be filled out.", e.getMessage());
        verify(projectRepository, never()).save(any(Project.class));
    }

    /**
     * A missing deadline is rejected and nothing is saved.
     */
    @Test
    void createProject_missingDeadline_throwsAndDoesNotSave() {
        Project project = validProject();
        project.setDeadline(null);

        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> projectService.createProject(project));

        assertEquals("Deadline must be filled out.", e.getMessage());
        verify(projectRepository, never()).save(any(Project.class));
    }

    /**
     * A deadline before the startdate is rejected and nothing is saved.
     */
    @Test
    void createProject_deadlineBeforeStartDAte_throwsAndDoesNotSave() {
        Project project = validProject();
        project.setStartDate(LocalDate.of(2026, 12, 31));
        project.setDeadline(LocalDate.of(2026, 12, 5));

        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> projectService.createProject(project));

        assertEquals("Deadline cannot be before the start date.", e.getMessage());
        verify(projectRepository, never()).save(any(Project.class));
    }

    //----delete----

    /**
     * A project is deleted when the repository returns one deleted row.
     */
    @Test
    void delete_existingProject_deletesProject() {
        when(projectRepository.delete(10, 1)).thenReturn(1);

        projectService.delete(10, 1);

        verify(projectRepository).delete(10, 1);
    }

    /**
     * An unknown project causes an exception when no row is deleted.
     */
    @Test
    void delete_unknownProject_throwsException(){
        when(projectRepository.delete(677, 1)).thenReturn(0);

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> projectService.delete(677, 1)
        );

        assertEquals("The project was not found.", exception.getMessage());
        verify(projectRepository).delete(677, 1);
    }

    //----getProjectById----

    /**
     * A project is returned when it belongs to the project manager.
     */
    @Test
    void getProjectById_projectOwnedByManager_returnsProject(){
        Project project = validProject();
        project.setId(10);

        when(projectRepository.findById(10)).thenReturn(Optional.of(project));

        Project result = projectService.getProjectById(10, 1);

        assertEquals(project, result);
        verify(projectRepository).findById(10);
    }

    /**
     * An unknown project causes an exception.
     */
    @Test
    void getProjectById_unknownProject_throwsException(){
        when(projectRepository.findById(677)).thenReturn(Optional.empty());

        IllegalArgumentException exception =
                assertThrows(
                        IllegalArgumentException.class,
                        () -> projectService.getProjectById(677, 1)
                );

        assertEquals("The project does not exist.", exception.getMessage());
        verify(projectRepository).findById(677);
    }

    /**
     * A project manager cannot get a project owned by another project manager.
     */
    @Test
    void getProjectById_projectOwnedByOtherManager_throwsException(){
        Project project = validProject();
        project.setId(10);

        when(projectRepository.findById(10)).thenReturn(Optional.of(project));

        IllegalArgumentException exception =
                assertThrows(
                        IllegalArgumentException.class,
                        () -> projectService.getProjectById(10, 2)
                );

        assertEquals("You do not have access to the project.", exception.getMessage());
        verify(projectRepository).findById(10);
    }

    //----getProjectsForManager----

    /**
     * Projects returned for a manager shows their calculated total time estimates.
     */
    @Test
    void getProjectsForManager_setTotalTimeEstimateForEachProject(){
        Project project1 = validProject();
        project1.setId(10);

        Project project2 = validProject();
        project2.setId(20);

        when(projectRepository.findByProjectManagerId(1))
                .thenReturn(List.of(project1, project2));
        when(taskRepository.calculateTotalTimeEstimateByProjectId(10))
                .thenReturn(12.5);
        when(taskRepository.calculateTotalTimeEstimateByProjectId(20))
                .thenReturn(8.0);

        List<Project> result = projectService.getProjectsForManager(1);

        assertEquals(2, result.size());
        assertEquals(12.5, result.get(0).getTotalTimeEstimate());
        assertEquals(8.0, result.get(1).getTotalTimeEstimate());

        verify(taskRepository).calculateTotalTimeEstimateByProjectId(10);
        verify(taskRepository).calculateTotalTimeEstimateByProjectId(20);
    }

    //----getTotalTimeEstimate----

    /**
     * Returns the total time estimate when the project belongs to the logged in project manager.
     */
    @Test
    void getTotalTimeEstimate_ownProject_returnsTotal(){
        Project project = validProject();
        project.setId(10);

        when(projectRepository.findById(10))
                .thenReturn(Optional.of(project));
        when(taskRepository.calculateTotalTimeEstimateByProjectId(10))
                .thenReturn(20.5);

        double result = projectService.getTotalTimeEstimate(10,1);

        assertEquals(20.5, result);
        verify(projectRepository).findById(10);
        verify(taskRepository).calculateTotalTimeEstimateByProjectId(10);
    }

    /**
     * A project manager cant get the total time estimate for another project managers project.
     */
    @Test
    void getTotalTimeEstimate_otherProjectManager_throwsException() {
        Project project = validProject();
        project.setId(10);

        when(projectRepository.findById(10))
                .thenReturn(Optional.of(project));

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> projectService.getTotalTimeEstimate(10, 2)
        );

        assertEquals("You do not have access to the project.", exception.getMessage());

        verify(taskRepository, never()).calculateTotalTimeEstimateByProjectId(anyInt());
    }

    //----updateProject----

    /**
     * Verifies that updating a project with a blank title throws an exception
     * and does not save the project.
     */
    @Test
    void updateProject_titleIsBlankOrNull_throwsAndDoesNotSave() {
        Project project = validProject();
        project.setTitle("");

        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> projectService.updateProject(project, 1));

        assertEquals("Title must be filled out.", e.getMessage());
        verify(projectRepository, never()).save(any(Project.class));
    }

    /**
     * Verifies that updating a project with a title greater than 100 characters throws an exception
     * and does not save the project.
     */
    @Test
    void updateProject_titleLengthTooLong_throwsAndDoesNotSave() {
        Project project = validProject();
        project.setTitle("t".repeat(101));

        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> projectService.updateProject(project, 1));

        assertEquals("Title must not be greater than 100 characters.", e.getMessage());
        verify(projectRepository, never()).save(any(Project.class));
    }

    /**
     * Verifies that updating a project with a description greater than 250 characters throws an exception
     * and does not save the project.
     */
    @Test
    void updateProject_descriptionTooLong_throwsAndDoesNotSave() {
        Project project = validProject();
        project.setDescription("t".repeat(251));

        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> projectService.updateProject(project, 1));

        assertEquals("Description must not be greater than 250 characters.", e.getMessage());
        verify(projectRepository, never()).save(any(Project.class));
    }

    /**
     * Verifies that updating a project with a start date throws an exception
     * and does not save the project.
     */
    @Test
    void updateProject_startDateNull_throwsAndDoesNotSave() {
        Project project = validProject();
        project.setStartDate(null);

        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> projectService.updateProject(project, 1));

        assertEquals("Start date must be filled out.", e.getMessage());
        verify(projectRepository, never()).save(any(Project.class));
    }

    /**
     * Verifies that updating a project without a deadline throws an exception
     * and does not save the project.
     */
    @Test
    void updateProject_deadlineNull_throwsAndDoesNotSave() {
        Project project = validProject();
        project.setDeadline(null);

        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> projectService.updateProject(project, 1));

        assertEquals("Deadline must be filled out.", e.getMessage());
        verify(projectRepository,never()).save(any(Project.class));
    }

    /**
     * Verifies that updating a project with a deadline before the start date throws an exception
     * and does not save the project.
     */
    @Test
    void updateProject_deadlineBeforeStartDate_throwsAndDoesNotSave() {
        Project project = validProject();
        project.setStartDate(LocalDate.of(2026, 12, 12));
        project.setDeadline(LocalDate.of(2026, 1, 1));

        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> projectService.updateProject(project, 1));

        assertEquals("Deadline cannot be before the start date.", e.getMessage());
        verify(projectRepository, never()).save(any(Project.class));
    }

    //----addAssociate----

    /**
     * Tests that an existing associate is assigned to the project managers own project.
     */
    @Test
    void addAssociate_withValidInput_assignsAssociate(){
        when(projectRepository.findById(10)).thenReturn(Optional.of(validProject()));
        when((associateRepository).findById(5)).thenReturn(Optional.of(associate()));
        when(projectAssociateRepository.isAssigned(10,5)).thenReturn(false);

        projectService.addAssociate(10,5,1);

        verify(projectAssociateRepository).assign(10,5);
    }

    /**
     * Tests that an unknown(not found) associate throws exception and nothing is assigned.
     */
    @Test
    void addAssociate_unknownAssociate_throwsAndDoesNotAssign() {
        when(projectRepository.findById(10)).thenReturn(Optional.of(validProject()));
        when(associateRepository.findById(5)).thenReturn(Optional.empty());

        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> projectService.addAssociate(10,5,1));

        assertEquals("Associate with id: 5 was not found", e.getMessage());
        verify(projectAssociateRepository, never()).assign(anyInt(), anyInt());
    }

    /**
     * Tests that an associate already on a project throws exception and is not assigned again.
     */
    @Test
    void addAssociate_alreadyAssigned_throwsAndDoesNotAssignAgain() {
        when(projectRepository.findById(10)).thenReturn(Optional.of(validProject()));
        when(associateRepository.findById(5)).thenReturn(Optional.of(associate()));
        when(projectAssociateRepository.isAssigned(10, 5)).thenReturn(true);

        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> projectService.addAssociate(10, 5, 1));

        assertEquals("The associate you are trying to assign, is already assigned to this project.", e.getMessage());
        verify(projectAssociateRepository, never()).assign(anyInt(), anyInt());

    }

    /**
     * Tests that a manager cannot add associates to another manager's project.
     */
    @Test
    void addAssociate_projectOwnedByOtherManager_throwsAndDoesNotAssign() {
        when(projectRepository.findById(10)).thenReturn(Optional.of(validProject()));

        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> projectService.addAssociate(10, 5, 2));

        assertEquals("You do not have access to the project.", e.getMessage());
        verify(projectAssociateRepository, never()).assign(anyInt(), anyInt());
    }

    /**
     * Tests that an unknown project is rejected and no associate is assigned.
     */
    @Test
    void addAssociate_unknownProject_throwsAndDoesNotAssign() {
        when(projectRepository.findById(10)).thenReturn(Optional.empty());

        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> projectService.addAssociate(10, 5, 1));

        assertEquals("The project does not exist.", e.getMessage());
        verify(projectAssociateRepository, never()).assign(anyInt(), anyInt());
    }

    //----removeAssociate----

    /**
     * Tests that an associate on the project is removed correctly from it.
     */
    @Test
    void removeAssociate_assignedAssociate_unassignsAssociate() {
        when(projectRepository.findById(10)).thenReturn(Optional.of(validProject()));
        when(projectAssociateRepository.unassign(10, 5)).thenReturn(true);

        projectService.removeAssociate(10, 5, 1);

        verify(projectAssociateRepository).unassign(10, 5);
    }

    /**
     * Tests that removing an associate who is not on the project throws exception.
     */
    @Test
    void removeAssociate_associateNotOnProject_throwsException() {
        when(projectRepository.findById(10)).thenReturn(Optional.of(validProject()));
        when(projectAssociateRepository.unassign(10, 5)).thenReturn(false);

        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> projectService.removeAssociate(10, 5, 1));

        assertEquals("The associate is not assigned to this project.", e.getMessage());
    }

    /**
     * Tests that a project manager cannot remove associates from another project manager's project.
     */
    @Test
    void removeAssociate_projectOwnedByOtherManager_throwsAndDoesNotUnassign() {
        when(projectRepository.findById(10)).thenReturn(Optional.of(validProject()));

        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> projectService.removeAssociate(10, 5, 2));

        assertEquals("You do not have access to the project.", e.getMessage());
        verify(projectAssociateRepository, never()).unassign(anyInt(), anyInt());
    }

    //----getAssociates----

    /**
     * Tests that the associates on the manager's own project are returned.
     */
    @Test
    void getAssociates_ownProject_returnsAssociates() {
        Associate associate = associate();
        when(projectRepository.findById(10)).thenReturn(Optional.of(validProject()));
        when(projectAssociateRepository.findAssociatesByProjectId(10)).thenReturn(List.of(associate));

        List<Associate> result = projectService.getAssociates(10, 1);

        assertEquals(1, result.size());
        assertEquals("TT@spp.dk", result.getFirst().getEmail());
    }

    /**
     * Tests that a project without associates throws a custom exception.
     */
    @Test
    void getAssociates_noAssociatesOnProject_throwsNoAssociatesOnProjectException() {
        when(projectRepository.findById(10)).thenReturn(Optional.of(validProject()));
        when(projectAssociateRepository.findAssociatesByProjectId(10)).thenReturn(List.of());

        NoAssociatesOnProjectException e = assertThrows(NoAssociatesOnProjectException.class,
                () -> projectService.getAssociates(10, 1));

        assertEquals("There are not yet any associates assigned to this project.", e.getMessage());
    }

    /**
     * Tests that a project manager cannot see the associates of another project managers project.
     */
    @Test
    void getAssociates_projectOwnedByOtherManager_throwsAndDoesNotLookUpAssociates() {
        when(projectRepository.findById(10)).thenReturn(Optional.of(validProject()));

        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> projectService.getAssociates(10, 2));

        assertEquals("You do not have access to the project.", e.getMessage());
        verify(projectAssociateRepository, never()).findAssociatesByProjectId(anyInt());
    }

    //----getProjectsForManager----

    /**
     * A project without tasks is not planned.
     */
    @Test
    void getProjectsForManager_noTasks_statusNotPlanned() {
        ProjectStatus status = statusFor(List.of());

        assertEquals(ProjectStatus.NOT_PLANNED, status);
    }

    /**
     * A project where all tasks are planned and on time is on track.
     */
    @Test
    void getProjectsForManager_allTasksOnTime_statusOnTrack() {
        ProjectStatus status = statusFor(List.of(plannedTask(false)));

        assertEquals(ProjectStatus.ON_TRACK, status);
    }

    /**
     * A project where a task without planned hours is not planned.
     */
    @Test
    void getProjectsForManager_unplannedTask_statusNotPlanned() {
        ProjectStatus status = statusFor(List.of(plannedTask(false), new Task()));

        assertEquals(ProjectStatus.NOT_PLANNED, status);
    }

    /**
     * A delayed task wins over an unplanned one.
     */
    @Test
    void getProjectsForManager_delayedAndUnplanned_statusAtRisk() {
        ProjectStatus status = statusFor(List.of(new Task(), plannedTask(true)));

        assertEquals(ProjectStatus.AT_RISK, status);
    }

    /**
     * One done task out of two gives progress of 50 percent.
     */
    @Test
    void getProjectsForManager_halfOfTasksDone_progressIsFifty() {
        Project project = validProject();
        project.setId(10);

        Task doneTask = new Task();
        doneTask.setDone(true);

        when(projectRepository.findByProjectManagerId(1))
                .thenReturn(List.of(project));
        when(taskService.getTasksForProject(10, 1))
                .thenReturn(List.of(doneTask, new Task()));

        List<Project> projects = projectService.getProjectsForManager(1);

        assertEquals(50, projects.get(0).getProgress());
    }
}