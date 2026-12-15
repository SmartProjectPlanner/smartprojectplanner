package dk.smartprojectplanner.service;

import dk.smartprojectplanner.model.Project;
import dk.smartprojectplanner.model.SubProject;
import dk.smartprojectplanner.model.Task;
import dk.smartprojectplanner.repository.SubProjectRepository;
import dk.smartprojectplanner.repository.TaskRepository;
import dk.smartprojectplanner.utility.SubProjectValidator;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.assertj.core.api.AssertionsForClassTypes.assertThatThrownBy;
import static org.mockito.Mockito.*;

/**
 * Unit tests for SubProjectService.
 * The repositories and ProjectService are mocked, while the validator is a spy,
 * so the real validation rules run in the tests.
 *
 */
@ExtendWith(MockitoExtension.class)
public class SubProjectServiceTest {

    @Mock
    private SubProjectRepository subProjectRepository;

    @Mock
    private ProjectService projectService;

    @Mock
    private TaskRepository taskRepository;

    @Spy
    private SubProjectValidator subProjectValidator;

    @InjectMocks
    private SubProjectService subProjectService;

    //----testData----

    /**
     * Builds a project that runs from 1st to 31st December 2026.
     *
     * @return  a project owned by project manager 1
     */
    private Project project() {
        Project project = new Project();
        project.setProjectManagerId(1);
        project.setStartDate(LocalDate.of(2026, 12, 1));
        project.setDeadline(LocalDate.of(2026, 12, 31));
        return project;
    }

    /**
     * Builds a subproject that passes all validation rules.
     *
     * @return  a valid subproject in project 1
     */
    private SubProject validSubProject() {
        SubProject subProject = new SubProject();
        subProject.setProjectId(1);
        subProject.setTitle("My SubProject");
        subProject.setStartDate(LocalDate.of(2026, 12, 5));
        subProject.setEndDate(LocalDate.of(2026, 12, 20));
        return subProject;
    }

    /**
     * Builds a stored subproject with id 7 in project 1, as the repository would return it.
     *
     * @return a stored subproject
     */
    private SubProject storedSubProject() {
        SubProject stored = validSubProject();
        stored.setId(7);
        return stored;
    }

    /**
     * Builds a task in subproject 7 that starts on the given date.
     *
     * @param start the start date of the task
     * @return      a task in the subproject
     */
    private Task taskStartingOn(LocalDate start) {
        Task task = new Task();
        task.setSubprojectId(7);
        task.setStartDate(start);
        return task;
    }

    //----createSubProject----

    /**
     * A valid subproject is validated and saved.
     */
    @Test
    void createSubProject_validSubProject_savesSubProject() {
        SubProject subProject = validSubProject();
        when(projectService.getProjectById(1, 1)).thenReturn(project());

        subProjectService.createSubProject(subProject, 1);

        verify(subProjectRepository).save(subProject);
    }

    /**
     * A subproject that starts on the project's start date and ends on its deadline is valid.
     */
    @Test
    void createSubProject_sameDatesAsProject_savesSubProject() {
        SubProject subProject= validSubProject();
        subProject.setStartDate(LocalDate.of(2026, 12, 1));
        subProject.setEndDate(LocalDate.of(2026, 12, 31));
        when(projectService.getProjectById(1, 1)).thenReturn(project());

        subProjectService.createSubProject(subProject, 1);

        verify(subProjectRepository).save(subProject);
    }

    /**
     * A blank title is rejected and nothing is saved.
     */
    @Test
    void createSubProject_blankTitle_throws() {
        SubProject subProject = validSubProject();
        subProject.setTitle("  ");

        assertThatThrownBy(() -> subProjectService.createSubProject(subProject, 1))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Title must be filled out.");
        verify(subProjectRepository, never()).save(any());
    }

    /**
     * A title of more than 100 characters is rejected.
     */
    @Test
    void createSubProject_titleTooLong_throws() {
        SubProject subProject = validSubProject();
        subProject.setTitle("a".repeat(101));

        assertThatThrownBy(() -> subProjectService.createSubProject(subProject, 1))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Title must not be greater than 100 characters.");
        verify(subProjectRepository, never()).save(any());
    }

    /**
     * A description of more than 250 characters is rejected.
     */
    @Test
    void createsSubProject_descriptionTooLong_throws() {
        SubProject subProject = validSubProject();
        subProject.setDescription("a".repeat(251));

        assertThatThrownBy(() -> subProjectService.createSubProject(subProject, 1))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Description must not be greater than 250 characters.");
        verify(subProjectRepository, never()).save(any());
    }

    /**
     * A missing start date is rejected.
     */
    @Test
    void createSubProject_missingStartDate_throws() {
        SubProject subProject = validSubProject();
        subProject.setStartDate(null);

        assertThatThrownBy(() -> subProjectService.createSubProject(subProject, 1))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Start date must be filled out.");
        verify(subProjectRepository, never()).save(any());
    }

    /**
     * A missing end date is rejected.
     */
    @Test
    void createSubProject_missingEndDate_throws() {
        SubProject subProject = validSubProject();
        subProject.setEndDate(null);

        assertThatThrownBy(() -> subProjectService.createSubProject(subProject, 1))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("End date must be filled out.");
        verify(subProjectRepository, never()).save(any());
    }

    /**
     * An end date before the start date of the subproject is rejected.
     */
    @Test
    void createSubProject_endBeforeStart_throws() {
        SubProject subProject = validSubProject();
        subProject.setEndDate(LocalDate.of(2026, 12, 4));

        assertThatThrownBy(() -> subProjectService.createSubProject(subProject, 1))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("End date cannot be before the subprojects start date.");
        verify(subProjectRepository, never()).save(any());
    }

    /**
     * A start date before the project's start date is rejected.
     */
    @Test
    void createSubProject_startBeforeProjectStart_throws() {
        SubProject subProject = validSubProject();
        subProject.setStartDate(LocalDate.of(2026, 11, 30));
        when(projectService.getProjectById(1, 1)).thenReturn(project());

        assertThatThrownBy(() -> subProjectService.createSubProject(subProject, 1))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Start date cannot be before the projects start date.");
        verify(subProjectRepository, never()).save(any());
    }

    /**
     * An end date after the project's deadline is rejected.
     */
    @Test
    void createSubProject_endAfterProjectDeadLine_throws() {
        SubProject subProject = validSubProject();
        subProject.setEndDate(LocalDate.of(2027, 1, 1));
        when(projectService.getProjectById(1, 1)).thenReturn(project());

        assertThatThrownBy(() -> subProjectService.createSubProject(subProject, 1))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("End date cannot be after the projects deadline.");
        verify(subProjectRepository, never()).save(any());
    }

    /**
     * A project that belongs to another manager is rejected - ProjectService throws, and nothing is saved.
     */
    @Test
    void createSubProject_projectOfAnotherManager_throws() {
        SubProject subProject = validSubProject();
        when(projectService.getProjectById(1, 2))
                .thenThrow(new IllegalArgumentException("You do not have access to the project."));

        assertThatThrownBy(() -> subProjectService.createSubProject(subProject, 2))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("You do not have access to the project.");
        verify(subProjectRepository, never()).save(any());
    }

    //----getSubProjectById----

    /**
     * An existing subproject is returned when its project belongs to the logged in project manager.
     */
    @Test
    void getSubprojectById_existingSubproject_returnsSubproject(){
        SubProject subproject = new SubProject();
        subproject.setId(7);
        subproject.setProjectId(10);

        Project project = new Project();
        project.setId(10);
        project.setProjectManagerId(1);

        when(subProjectRepository.findById(7))
                .thenReturn(Optional.of(subproject));
        when(projectService.getProjectById(10,1))
                .thenReturn(project);

        SubProject result = subProjectService.getSubprojectById(7,1);

        assertThat(result).isSameAs(subproject);
        verify(projectService).getProjectById(10,1);
    }

    /**
     * An unknown subproject is rejected.
     */
    @Test
    void getSubprojectById_unknownSubproject_throws(){
        when(subProjectRepository.findById(7))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() ->
                subProjectService.getSubprojectById(7,1))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("The subproject does not exist.");

        verify(projectService, never()).getProjectById(anyInt(), anyInt());
    }

    /**
     * A subproject cant be retrieved when its project belongs to another project manager.
     */
    @Test
    void getSubprojectById_otherProjectManager_throws(){
        SubProject subproject = new SubProject();
        subproject.setId(7);
        subproject.setProjectId(10);

        when(subProjectRepository.findById(7))
                .thenReturn(Optional.of(subproject));
        when(projectService.getProjectById(10,2))
                .thenThrow(new IllegalArgumentException("You do not have access to the project."));

        assertThatThrownBy(() ->
                subProjectService.getSubprojectById(7,2))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("You do not have access to the project.");


    }
    //-----getSubProjectsForProject-----

    /**
     * The subprojects of an owned project are returned from the repository.
     */
    @Test
    void getSubProjectForProject_ownedProject_returnsSubProjects() {
        List<SubProject> subProjects = List.of(validSubProject());
        when(projectService.getProjectById(1, 1)).thenReturn(project());
        when(subProjectRepository.findByProjectId(1)).thenReturn(subProjects);

        assertThat(subProjectService.getSubProjectsForProject(1, 1)).isEqualTo(subProjects);
    }

    /**
     * A project owned by another manager is rejected, and the repository is never asked for subprojects.
     */
    @Test
    void getSubProjectsForProject_projectOfAnotherManager_throws() {
        when(projectService.getProjectById(1, 2))
                .thenThrow(new IllegalArgumentException("You do not have access to the project."));

        assertThatThrownBy(() -> subProjectService.getSubProjectsForProject(1, 2))
                .isInstanceOf(IllegalArgumentException.class);
        verify(subProjectRepository, never()).findByProjectId(anyInt());
    }

    //----updateSubProject----

    /**
     * A valid change is saved, and the project id is taken from the stored subproject.
     */
    @Test
    void updateSubProject_validChange_updatesAndKeepsProject() {
        SubProject changed = validSubProject();
        changed.setId(7);
        changed.setProjectId(99);
        when(subProjectRepository.findById(7)).thenReturn(Optional.of(storedSubProject()));
        when(projectService.getProjectById(1, 1)).thenReturn(project());
        when(taskRepository.findBySubprojectId(7)).thenReturn(List.of());

        subProjectService.updateSubProject(changed, 1);

        assertThat(changed.getProjectId()).isEqualTo(1);
        verify(subProjectRepository).update(changed);
    }

    /**
     * A subproject that does not exist is rejected.
     */
    @Test
    void updateSubProject_unknownId_throws() {
        SubProject changed = validSubProject();
        changed.setId(99);
        when(subProjectRepository.findById(99)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> subProjectService.updateSubProject(changed, 1))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("The subproject does not exist.");
        verify(subProjectRepository, never()).update(any());
    }

    /**
     * New dates that leave an existing task starting outside the subproject are rejected.
     */
    @Test
    void updateSubProject_taskWouldStartBeforeNewStart_throws() {
        SubProject changed = validSubProject();
        changed.setId(7);
        changed.setStartDate(LocalDate.of(2026, 12, 10));
        when(subProjectRepository.findById(7)).thenReturn(Optional.of(storedSubProject()));
        when(projectService.getProjectById(1, 1)).thenReturn(project());
        when(taskRepository.findBySubprojectId(7)).thenReturn(List.of(taskStartingOn(LocalDate.of(2026, 12, 6))));

        assertThatThrownBy(() -> subProjectService.updateSubProject(changed, 1))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("A task in the subproject would start outside the new dates.");
        verify(subProjectRepository, never()).update(any());
    }

    /**
     * A new end date before the start of an existing task is rejected.
     */
    @Test
    void updateSubProject_taskWouldStartAfterNewEnd_throws() {
        SubProject changed = validSubProject();
        changed.setId(7);
        changed.setEndDate(LocalDate.of(2026, 12, 10));
        when(subProjectRepository.findById(7)).thenReturn(Optional.of(storedSubProject()));
        when(projectService.getProjectById(1, 1)).thenReturn(project());
        when(taskRepository.findBySubprojectId(7)).thenReturn(List.of(taskStartingOn(LocalDate.of(2026, 12, 15))));

        assertThatThrownBy(() -> subProjectService.updateSubProject(changed, 1))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("A task in the subproject would start outside the new dates.");
        verify(subProjectRepository, never()).update(any());
    }

    /**
     * Tasks that start on the first or last day of the new dates are allowed.
     */
    @Test
    void updateSubProject_tasksOnTheNewBoundaries_updates() {
        SubProject changed = validSubProject();
        changed.setId(7);
        when(subProjectRepository.findById(7)).thenReturn(Optional.of(storedSubProject()));
        when(projectService.getProjectById(1, 1)).thenReturn(project());
        when(taskRepository.findBySubprojectId(7)).thenReturn(List.of(
                taskStartingOn(LocalDate.of(2026, 12, 5)), taskStartingOn(LocalDate.of(2026, 12, 20))));

        subProjectService.updateSubProject(changed, 1);

        verify(subProjectRepository).update(changed);
    }

    /**
     * A subproject in a project owned by another manager cannot be changed.
     */
    @Test
    void updateSubProject_projectOfAnotherManager_throws() {
        SubProject changed = validSubProject();
        changed.setId(7);
        when(subProjectRepository.findById(7)).thenReturn(Optional.of(storedSubProject()));
        when(projectService.getProjectById(1, 2))
                .thenThrow(new IllegalArgumentException("You do not have access to the project."));

        assertThatThrownBy(() -> subProjectService.updateSubProject(changed, 2))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("You do not have access to the project.");
        verify(subProjectRepository, never()).update(any());
    }

    //----getTotalTimeEstimate----

    /**
     * Returns the total time estimate when the
     * subproject belongs to a project owned by the logged in project manager.
     */
    @Test
    void getTotalTimeEstimate_ownSubProject_returnsTotal(){
        when(subProjectRepository.findById(7))
                .thenReturn(Optional.of(storedSubProject()));
        when(projectService.getProjectById(1,1))
                .thenReturn(project());
        when(taskRepository.calculateTotalTimeEstimateBySubprojectId(7))
                .thenReturn(15.5);

        double result = subProjectService.getTotalTimeEstimate(7,1);

        assertThat(result).isEqualTo(15.5);
        verify(projectService).getProjectById(1,1);
        verify(taskRepository).calculateTotalTimeEstimateBySubprojectId(7);
    }

    /**
     * An unknown subproject is rejected before its time estimate is calculated.
     */
    @Test
    void getTotalTimeEstimate_unknowSubproject_throws(){
        when(subProjectRepository.findById(67))
                .thenReturn(Optional.empty());

        assertThatThrownBy(
                () -> subProjectService.getTotalTimeEstimate(67,1)
        )
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("The subproject does not exist.");

        verify(taskRepository, never()).calculateTotalTimeEstimateBySubprojectId(anyInt());
    }

    /**
     * A project manager cannot get the total time estimate
     * for a subproject belonging to another managers project.
     */
    @Test
    void getTotalTimeEstimate_otherProjectManager_throws(){
        when(subProjectRepository.findById(7))
                .thenReturn(Optional.of(storedSubProject()));
        when(projectService.getProjectById(1,2))
                .thenThrow(new IllegalArgumentException("You do not have access to the project."));

        assertThatThrownBy(
                () -> subProjectService.getTotalTimeEstimate(7,2)
        )
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("You do not have access to the project.");

        verify(taskRepository, never()).calculateTotalTimeEstimateBySubprojectId(anyInt());
    }

    //----deleteSubProject----

    /**
     * A subproject in an owned project is deleted.
     */
    @Test
    void deleteSubProject_ownedProject_deletes() {
        when(subProjectRepository.findById(7)).thenReturn(Optional.of(storedSubProject()));
        when(projectService.getProjectById(1, 1)).thenReturn(project());

        subProjectService.deleteSubProject(7, 1);

        verify(subProjectRepository).delete(7);
    }

    /**
     * A subproject that does not exist is rejected.
     */
    @Test
    void deleteSubProject_unknownId_throws() {
        when(subProjectRepository.findById(99)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> subProjectService.deleteSubProject(99, 1))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("The subproject does not exist.");
        verify(subProjectRepository, never()).delete(anyInt());
    }

    /**
     * A subproject in a project owned by another manager is not deleted.
     */
    @Test
    void deleteSubProject_projectOfAnotherManager_throwsAndDoesNotDelete() {
        when(subProjectRepository.findById(7)).thenReturn(Optional.of(storedSubProject()));
        when(projectService.getProjectById(1, 2))
                .thenThrow(new IllegalArgumentException("You do not have access to the project."));

        assertThatThrownBy(() -> subProjectService.deleteSubProject(7, 2))
                .isInstanceOf(IllegalArgumentException.class);
        verify(subProjectRepository, never()).delete(anyInt());
    }
}