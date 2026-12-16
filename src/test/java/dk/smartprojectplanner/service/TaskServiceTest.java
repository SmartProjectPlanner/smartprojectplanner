package dk.smartprojectplanner.service;


import dk.smartprojectplanner.model.Project;
import dk.smartprojectplanner.model.SubProject;
import dk.smartprojectplanner.model.Task;
import dk.smartprojectplanner.model.Associate;
import dk.smartprojectplanner.model.TaskAssignment;
import dk.smartprojectplanner.repository.*;
import dk.smartprojectplanner.utility.TaskValidator;
import dk.smartprojectplanner.utility.WorkingDays;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

/**
 * Unit tests for TaskService. The repositories are mocked, so no database is needed.
 */
@ExtendWith(MockitoExtension.class)
class TaskServiceTest {

    @Mock
    private TaskRepository taskRepository;

    @Mock
    private ProjectRepository projectRepository;

    @Mock
    private WorkingDays workingDays;

    @Mock
    private SubProjectRepository subprojectRepository;

    @Mock
    private TaskAssignmentRepository taskAssignmentRepository;

    @Mock
    private AssociateRepository associateRepository;

    @Mock
    private ProjectAssociateRepository projectAssociateRepository;

    @Spy
    private TaskValidator taskValidator = new TaskValidator(new WorkingDays());

    @InjectMocks
    private TaskService taskService;

    //----testData----

    /**
     * Builds a project that starts on the 1st December 2026.
     * Used to check that a task cannot start before its project.
     * And to check that a task start date cannot be after the projects deadline.
     *
     * @return  a project with project manager 1 and a start date, and no other values set
     */
    private Project project() {
        Project project = new Project();
        project.setProjectManagerId(1);
        project.setStartDate(LocalDate.of(2026, 12, 1));
        project.setDeadline(LocalDate.of(2026, 12, 31));
        return project;
    }

    /**
     * Builds a task that passes all validation rules.
     *
     * @return a valid task
     */
    private Task validTask() {
        Task task = new Task();
        task.setProjectId(1);
        task.setTitle("My Task");
        task.setTimeEstimate(8);
        task.setStartDate(LocalDate.of(2026, 12, 15));
        return task;
    }

    /**
     * Builds a subproject in project 1 that runs from 10th to 20th December 2026.
     *
     * @return a subproject with id 7
     */
    private SubProject subProject() {
        SubProject subProject = new SubProject();
        subProject.setId(7);
        subProject.setProjectId(1);
        subProject.setStartDate(LocalDate.of(2026, 12, 10));
        subProject.setEndDate(LocalDate.of(2026, 12, 20));
        return subProject;
    }

    /**
     * Creates a task with id 20 in project 1 and sets start date.
     *
     * @return a task in project 1
     */
    private Task task() {
        Task task = new Task();
        task.setId(20);
        task.setProjectId(1);
        task.setTitle("My Task");
        task.setTimeEstimate(8);
        task.setStartDate(LocalDate.of(2026, 12, 15));
        return task;
    }

    /**
     * Creates another task in project 1.
     *
     * @param id the id of the task
     * @param startDate the start date of the task
     * @return a task in project 1
     */
    private Task otherTask(int id, LocalDate startDate) {
        Task task = new Task();
        task.setId(id);
        task.setProjectId(1);
        task.setTitle("Other Task");
        task.setTimeEstimate(8);
        task.setStartDate(startDate);
        return task;
    }

    /**
     * Creates an associate with id 5 who works 8 hours per day.
     *
     * @return an associate
     */
    private Associate associate() {
        Associate associate = new Associate();
        associate.setId(5);
        associate.setName("Tester Torsten");
        associate.setEmail("TT@spp.dk");
        associate.setWorkingHoursPerDay(8.0);
        return associate;
    }

    //----createTask----

    /**
     * A valid task is validated and saved.
     */
    @Test
    void createTask_validTask_savesTask() {
        Task task = validTask();
        when(projectRepository.findById(1)).thenReturn(Optional.of(project()));

        taskService.createTask(task, 1);

        verify(taskRepository).save(task);
    }

    /**
     * A task that starts on the same day as the project is valid - only earlier dates are rejected.
     */
    @Test
    void createTask_startOnProjectStart_savesTask() {
        Task task = validTask();
        task.setStartDate(LocalDate.of(2026, 12, 1));
        when(projectRepository.findById(1)).thenReturn(Optional.of(project()));

        taskService.createTask(task, 1);

        verify(taskRepository).save(task);
    }

    /**
     * A blank title is rejected and nothing is saved.
     * The project is not stubbed, because the title is checked before the project is looked up.
     */
    @Test
    void createTask_blankTitle_throws() {
        Task task = validTask();
        task.setTitle("   ");

        assertThatThrownBy(() -> taskService.createTask(task, 1))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Title must be filled out.");
        verify(taskRepository, never()).save(any());
    }

    /**
     * A time estimate of 0 is rejected - it must be greater than 0.
     */
    @Test
    void createTask_timeEstimateZero_throws() {
        Task task = validTask();
        task.setTimeEstimate(0);

        assertThatThrownBy(() -> taskService.createTask(task, 1))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Time estimate must be greater than 0.");
        verify(taskRepository, never()).save(any());
    }

    /**
     * A task for a project that does not exist is rejected.
     */
    @Test
    void createTask_projectDoesNotExist_throws() {
        Task task = validTask();
        when(projectRepository.findById(1)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> taskService.createTask(task, 1))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("The project does not exist.");
        verify(taskRepository, never()).save(any());
    }

    /**
     * A task that starts before its project starts is rejected.
     */
    @Test
    void createTask_startBeforeProjectStart_throws() {
        Task task = validTask();
        task.setStartDate(LocalDate.of(2026, 11, 30));
        when(projectRepository.findById(1)).thenReturn(Optional.of(project()));

        assertThatThrownBy(() -> taskService.createTask(task, 1))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Start date cannot be before the projects start date.");
        verify(taskRepository, never()).save(any());
    }

    /**
     * A task can't be created in a project owned by another project manager.
     */
    @Test
    void createTask_otherManagersProject_throws() {
        Task task = validTask();
        when(projectRepository.findById(1)).thenReturn(Optional.of(project()));

        assertThatThrownBy(() -> taskService.createTask(task, 2))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("You do not have access to the project.");
        verify(taskRepository, never()).save(any());
    }

    /**
     * A task can't start after the deadline of the project.
     */
    @Test
    void createTask_startAfterDeadline_throws() {
        Task task = validTask();
        task.setStartDate(LocalDate.of(2027, 1, 3));
        when(projectRepository.findById(1)).thenReturn(Optional.of(project()));

        assertThatThrownBy(() -> taskService.createTask(task, 1))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Start date cannot be after the projects deadline.");

        verify(taskRepository, never()).save(any(Task.class));
    }

    /**
     * A task that starts inside its subproject is saved.
     */
    @Test
    void createTask_startInsideSubProject_savesTask() {
        Task task = validTask();
        task.setSubprojectId(7);
        when(projectRepository.findById(1)).thenReturn(Optional.of(project()));
        when(subprojectRepository.findById(7)).thenReturn(Optional.of(subProject()));

        taskService.createTask(task, 1);

        verify(taskRepository).save(task);
    }

    /**
     * A task that starts on the first or the last day of the subproject is valid.
     */
    @Test
    void createTask_startOnSubProjectBoundaries_savesTask() {
        SubProject subProject = subProject();
        subProject.setEndDate(LocalDate.of(2026,12,18));
        Task first = validTask();
        first.setSubprojectId(7);
        first.setStartDate(LocalDate.of(2026, 12, 10));
        Task last = validTask();
        last.setSubprojectId(7);
        last.setStartDate(LocalDate.of(2026, 12, 18));
        when(projectRepository.findById(1)).thenReturn(Optional.of(project()));
        when(subprojectRepository.findById(7)).thenReturn(Optional.of(subProject));

        taskService.createTask(first, 1);
        taskService.createTask(last, 1);

        verify(taskRepository).save(first);
        verify(taskRepository).save(last);
    }

    /**
     * A task that starts before its subproject is rejected.
     */
    @Test
    void createTask_startBeforeSubProject_throws() {
        Task task = validTask();
        task.setSubprojectId(7);
        task.setStartDate(LocalDate.of(2026, 12, 9));
        when(projectRepository.findById(1)).thenReturn(Optional.of(project()));
        when(subprojectRepository.findById(7)).thenReturn(Optional.of(subProject()));

        assertThatThrownBy(() -> taskService.createTask(task, 1))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Start date must be within the subprojects start and end date.");
        verify(taskRepository, never()).save(any());
    }

    /**
     * A task that starts after its subproject has ended is rejected.
     */
    @Test
    void createTask_startAfterSubProject_throws() {
        Task task = validTask();
        task.setSubprojectId(7);
        task.setStartDate(LocalDate.of(2026, 12, 21));
        when(projectRepository.findById(1)).thenReturn(Optional.of(project()));
        when(subprojectRepository.findById(7)).thenReturn(Optional.of(subProject()));

        assertThatThrownBy(() -> taskService.createTask(task, 1))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Start date must be within the subprojects start and end date.");
        verify(taskRepository, never()).save(any());
    }

    /**
     * A subproject that does not exist is rejected.
     */
    @Test
    void createTask_unknownSubProject_throws() {
        Task task = validTask();
        task.setSubprojectId(99);
        when(projectRepository.findById(1)).thenReturn(Optional.of(project()));
        when(subprojectRepository.findById(99)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> taskService.createTask(task, 1))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Subproject does not exist.");
        verify(taskRepository, never()).save(any());
    }

    /**
     * A subproject in another project is rejected, so a task cannot be attached to someone else's subproject.
     */
    @Test
    void createTask_subProjectInAnotherProject_throws() {
        Task task = validTask();
        task.setSubprojectId(7);
        SubProject other = subProject();
        other.setProjectId(2);
        when(projectRepository.findById(1)).thenReturn(Optional.of(project()));
        when(subprojectRepository.findById(7)).thenReturn(Optional.of(other));

        assertThatThrownBy(() -> taskService.createTask(task, 1))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Subproject does not belong to this project.");
        verify(taskRepository, never()).save(any());
    }

    //----updateTask----

    /**
     * An existing task with valid values is updated.
     */
    @Test
    void updateTask_validTask_updatesTask() {
        Task existing = validTask();
        existing.setId(5);
        Task task = validTask();
        task.setId(5);
        task.setTitle("New Title");
        when(taskRepository.findById(5)).thenReturn(Optional.of(existing));
        when(projectRepository.findById(1)).thenReturn(Optional.of(project()));

        taskService.updateTask(task, 1);

        verify(taskRepository).update(task);
    }

    /**
     * The project of a task cannot be changed - the project id is always taken
     * from the stored task, even if the form sends another one.
     */
    @Test
    void updateTask_otherProjectId_usesStoredProjectId() {
        Task existing = validTask();
        existing.setId(5);
        Task task = validTask();
        task.setId(5);
        task.setProjectId(99);
        when(taskRepository.findById(5)).thenReturn(Optional.of(existing));
        when(projectRepository.findById(1)).thenReturn(Optional.of(project()));

        taskService.updateTask(task, 1);

        assertThat(task.getProjectId()).isEqualTo(1);
        verify(taskRepository).update(task);
    }

    /**
     * Updating a task that does not exist is rejected and nothing is updated.
     */
    @Test
    void updateTask_unknownId_throws() {
        Task task = validTask();
        task.setId(5);
        when(taskRepository.findById(5)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> taskService.updateTask(task, 1))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("The task does not exist.");
        verify(taskRepository, never()).update(any());
    }

    /**
     * A task in a project owned by another project manager can't be updated.
     */
    @Test
    void updateTask_otherManagersProject_throws() {
        Task existing = validTask();
        existing.setId(5);
        Task task = validTask();
        task.setId(5);
        when(taskRepository.findById(5)).thenReturn(Optional.of(existing));
        when(projectRepository.findById(1)).thenReturn(Optional.of(project()));

        assertThatThrownBy(() -> taskService.updateTask(task, 2))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("You do not have access to the project.");
        verify(taskRepository, never()).save(any());
    }

    //----deleteTask----

    /**
     * An existing task is deleted.
     */
    @Test
    void deleteTask_existingId_deletesTask() {
        Task existing = validTask();
        when(taskRepository.findById(5)).thenReturn(Optional.of(existing));
        when(projectRepository.findById(1)).thenReturn(Optional.of(project()));
        when(taskRepository.delete(5)).thenReturn(1);

        taskService.deleteTask(5, 1);

        verify(taskRepository).delete(5);
    }

    /**
     * Deleting a task that does not exist is rejected, because no task has that id.
     */
    @Test
    void deleteTask_unknownId_throws() {
        when(taskRepository.findById(5)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> taskService.deleteTask(5, 1))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("The task does not exist.");
    }

    /**
     * A task in a project owned by another project manager can't be deleted.
     */
    @Test
    void deleteTask_otherManagersProject_throws() {
        when(taskRepository.findById(5)).thenReturn(Optional.of(validTask()));
        when(projectRepository.findById(1)).thenReturn(Optional.of(project()));

        assertThatThrownBy(() -> taskService.deleteTask(5, 2))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("You do not have access to the project.");
        verify(taskRepository, never()).save(any());
    }

    // ----getTasksForProject----

    /**
     * Tasks of a project owned by the manager are returned from the repository.
     */
    @Test
    void getTasksForProject_ownProject_returnsTasks() {
        List<Task> tasks = List.of(validTask());
        when(projectRepository.findById(1)).thenReturn(Optional.of(project()));
        when(taskRepository.findByProjectId(1)).thenReturn(tasks);

        List<Task> result = taskService.getTasksForProject(1, 1);

        assertThat(result).isEqualTo(tasks);
    }

    /**
     * A manager can't see the tasks of another manager's project,
     * and the repository is never asked for them.
     */
    @Test
    void getTasksForProject_otherManagersProject_throws() {
        when(projectRepository.findById(1)).thenReturn(Optional.of(project()));

        assertThatThrownBy(() -> taskService.getTasksForProject(1, 2))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("You do not have access to the project.");

        verify(taskRepository, never()).findByProjectId(anyInt());
    }

    //----getTasksForSubproject----

    /**
     * Tasks belonging to a subproject are returned when its project is owned by the logged in project manager.
     */
    @Test
    void getTasksForSubproject_ownedProject_returnsTasks() {
        SubProject subproject = new SubProject();
        subproject.setId(7);
        subproject.setProjectId(10);

        Project project = new Project();
        project.setId(10);
        project.setProjectManagerId(1);

        Task task = new Task();
        task.setSubprojectId(7);

        when(subprojectRepository.findById(7))
                .thenReturn(Optional.of(subproject));
        when(projectRepository.findById(10))
                .thenReturn(Optional.of(project));
        when(taskRepository.findBySubprojectId(7))
                .thenReturn(List.of(task));

        List<Task> result = taskService.getTasksForSubproject(7,1);

        assertThat(result).containsExactly(task);
        verify(taskRepository).findBySubprojectId(7);
    }

    /**
     * An unknown subproject is rejected and its tasks are not retrieved.
     */
    @Test
    void getTasksForSubproject_unknownSubproject_throws(){
        when(subprojectRepository.findById(67))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() -> taskService.getTasksForSubproject(67, 1))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("The subproject does not exist.");

        verify(taskRepository, never()).findBySubprojectId(anyInt());
    }

    /**
     * A project manager cannot get tasks from a subproject belonging to another managers project.
     */
    @Test
    void getTasksForSubproject_otherProjectManager_throws(){
        SubProject subproject = new SubProject();
        subproject.setId(7);
        subproject.setProjectId(10);

        Project project = new Project();
        project.setId(10);
        project.setProjectManagerId(1);

        when(subprojectRepository.findById(7))
                .thenReturn(Optional.of(subproject));
        when(projectRepository.findById(10))
                .thenReturn(Optional.of(project));


        assertThatThrownBy(() -> taskService.getTasksForSubproject(7, 2))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("You do not have access to the project.");

        verify(taskRepository, never()).findBySubprojectId(anyInt());
    }

    //----calculateRequiredDailyHours----

    /**
     * Calculates the required daily hours: the tasks time estimate / the number of working days.
     */
    @Test
    void calculateRequiredDailyHours_validPeriod_returnsRequiredDailyHours(){
        Task task = validTask();
        task.setTimeEstimate(30);
        LocalDate relevantEndDate = LocalDate.of(2026,12,21);

        when(workingDays.countDaysBetween(task.getStartDate(), relevantEndDate
        )).thenReturn(5);

        double result = taskService.calculateRequiredDailyHours(task, relevantEndDate);

        assertThat(result).isEqualTo(6.0);
    }

    /**
     * The result may contain decimals when
     * the time estimate cannot be divided evenly by the number of working days.
     */
    @Test
    void calculateRequiredDailyHours_decimalResult_returnsDecimal(){
        Task task = validTask();
        task.setTimeEstimate(10);
        LocalDate relevantEndDate = LocalDate.of(2026,12,21);

        when(workingDays.countDaysBetween(task.getStartDate(), relevantEndDate
        )).thenReturn(3);

        double result = taskService.calculateRequiredDailyHours(task, relevantEndDate);

        assertThat(result).isEqualTo(10.0 / 3);
    }

    /**
     * A period without working days is rejected because the time estimate cannot
     * be divided by zero working days.
     */
    @Test
    void calculateRequiredDailyHours_noWorkingDays_throws(){
        Task task = validTask();
        LocalDate relevantEndDate = LocalDate.of(2026,12,20);

        when(workingDays.countDaysBetween(task.getStartDate(), relevantEndDate
        )).thenReturn(0);

        assertThatThrownBy(() -> taskService.calculateRequiredDailyHours(task, relevantEndDate))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("The period must contain at least one working day.");
    }

    /**
     * A task without a subproject uses the projects deadline when calculating
     * the required daily hours per day.
     */
    @Test
    void calculateRequiredDailyHours_directProjectTask_usesProjectDeadline(){
        Task task = validTask();
        task.setSubprojectId(null);
        task.setTimeEstimate(30);

        Project project = project();
        LocalDate projectDeadline = project.getDeadline();

        when(projectRepository.findById(task.getProjectId()))
                .thenReturn(Optional.of(project));

        when(workingDays.countDaysBetween(task.getStartDate(), projectDeadline
        )).thenReturn(5);

        double result = taskService.calculateRequiredDailyHoursForTask(task, 1);

        assertThat(result).isEqualTo(6.0);

        verify(subprojectRepository, never()).findById(anyInt());
    }

    /**
     * A task belonging to a subproject uses the subprojects end date
     * instead of the projects deadline.
     */
    @Test
    void calculateRequiredDailyHours_subProjectTask_subProjectEndDate(){
        Task task = validTask();
        task.setSubprojectId(7);
        task.setTimeEstimate(30);

        Project project = project();

        SubProject subproject = mock(SubProject.class);
        LocalDate subprojectEndDate = LocalDate.of(2026,12,19);

        when(projectRepository.findById(task.getProjectId()))
                .thenReturn(Optional.of(project));

        when(subprojectRepository.findById(7))
                .thenReturn(Optional.of(subproject));

        when(subproject.getProjectId())
                .thenReturn(task.getProjectId());

        when(subproject.getEndDate())
                .thenReturn(subprojectEndDate);

        when(workingDays.countDaysBetween(
                task.getStartDate(),
                subprojectEndDate
        )).thenReturn(3);

        double result = taskService.calculateRequiredDailyHoursForTask(task, 1);

        assertThat(result).isEqualTo(10.0);

        verify(workingDays).countDaysBetween(task.getStartDate(), subprojectEndDate);
    }

    /**
     * A task referring to a subproject that does not exist gets rejected.
     */
    @Test
    void calculateRequiredDailyHours_unknownSubproject_throws(){
        Task task = validTask();
        task.setSubprojectId(7);

        when(projectRepository.findById(task.getProjectId()))
                .thenReturn(Optional.of(project()));

        when(subprojectRepository.findById(7))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() -> taskService.calculateRequiredDailyHoursForTask(task, 1))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("The subproject does not exist.");

        //verifies that the calculation never starts because the subproject is never found
        verifyNoInteractions(workingDays);
    }

    /**
     * Tests that a task cannot use the end date of a subproject belonging to
     * another project and no calculation is performed.
     */
    @Test
    void calculateRequiredDailyHours_wrongSubproject_throws(){
        Task task = validTask();
        task.setSubprojectId(7);

        SubProject subproject = mock(SubProject.class);

        when(projectRepository.findById(task.getProjectId()))
                .thenReturn(Optional.of(project()));

        when(subprojectRepository.findById(7))
                .thenReturn(Optional.of(subproject));

        when(subproject.getProjectId())
                .thenReturn(2);

        assertThatThrownBy(() -> taskService.calculateRequiredDailyHoursForTask(task, 1))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("The subproject does not belong to the project.");

        verifyNoInteractions(workingDays);
    }

    //----calculateTaskPlanningStatus----

    /**
     * Tests that a task without assigned associates has no expected end date,
     * is not delayed and has no calculated missing hours.
     */
    @Test
    void calculateTaskPlanningStatus_noAssignments_returnsNoExpectedEndDate(){
        Task task = validTask();
        Project project = project();

        when(projectRepository.findById(task.getProjectId()))
                .thenReturn(Optional.of(project));

        when(taskAssignmentRepository.findAssignmentsByTaskId(task.getId()))
                .thenReturn(List.of());

        taskService.calculateTaskPlanningStatus(task, 1);

        assertThat(task.getExpectedEndDate()).isNull();
        assertThat(task.isDelayed()).isFalse();
        assertThat(task.getMissingHours()).isZero();
    }

    /**
     * Tests that a task expected to finish before the project deadline is not delayed
     * and has no missing hours.
     */
    @Test
    void calculateTaskPlanningStatus_beforeDeadline_isNotDelayed(){
        Task task = validTask();
        Project project = project();

        LocalDate expectedEndDate = LocalDate.of(2026, 12, 16);

        when(projectRepository.findById(task.getProjectId()))
                .thenReturn(Optional.of(project));

        when(taskAssignmentRepository.findAssignmentsByTaskId(task.getId()))
                .thenReturn(List.of(new TaskAssignment(associate(), 4.0)));

        when(workingDays.calculateEndDate(task.getStartDate(), 2))
                .thenReturn(expectedEndDate);

        taskService.calculateTaskPlanningStatus(task, 1);

        assertThat(task.getExpectedEndDate()).isEqualTo(expectedEndDate);
        assertThat(task.isDelayed()).isFalse();
        assertThat(task.getMissingHours()).isZero();
    }

    /**
     * Tests that a task expected to finish exactly on the project deadline is not delayed
     * and has no missing hours.
     */
    @Test
    void calculateTaskPlanningStatus_onDeadline_isNotDelayed() {
        Task task = validTask();
        Project project = project();

        LocalDate expectedEndDate = LocalDate.of(2026, 12, 16);

        when(projectRepository.findById(task.getProjectId()))
                .thenReturn(Optional.of(project));

        when(taskAssignmentRepository.findAssignmentsByTaskId(task.getId()))
                .thenReturn(List.of(new TaskAssignment(associate(), 4.0)));

        when(workingDays.calculateEndDate(task.getStartDate(), 2))
                .thenReturn(project.getDeadline());

        taskService.calculateTaskPlanningStatus(task, 1);

        assertThat(task.getExpectedEndDate()).isEqualTo(project.getDeadline());
        assertThat(task.isDelayed()).isFalse();
        assertThat(task.getMissingHours()).isZero();
    }

    /**
     * Tests that planned hours from more associates are added
     * together and required working days are rounded up.
     * A task exceeding the project deadline will be delayed and have
     * the correct number of missing hours.
     */
    @Test
    void calculateTaskPlanningStatus_afterProjectDeadline_returnsMissingHours() {
        Task task = validTask();
        Project project = project();

        task.setTimeEstimate(23);
        project.setDeadline(LocalDate.of(2026, 12, 18));

        Associate associate1 = associate();
        Associate associate2 = associate();
        associate2.setId(6);

        LocalDate expectedEndDate = LocalDate.of(2026, 12, 21);

        when(projectRepository.findById(task.getProjectId()))
                .thenReturn(Optional.of(project));

        when(taskAssignmentRepository.findAssignmentsByTaskId(task.getId()))
                .thenReturn(List.of(new TaskAssignment(associate1, 3.0), new TaskAssignment(associate2, 2.0)));

        when(workingDays.calculateEndDate(task.getStartDate(), 5))
                .thenReturn(expectedEndDate);

        when(workingDays.countDaysBetween(task.getStartDate(), project.getDeadline()))
                .thenReturn(4);

        taskService.calculateTaskPlanningStatus(task, 1);

        assertThat(task.getExpectedEndDate()).isEqualTo(expectedEndDate);
        assertThat(task.isDelayed()).isTrue();
        assertThat(task.getMissingHours()).isEqualTo(3.0);
    }

    /**
     * Tests that a task under a subproject is compared with the
     * subproject end date.
     */
    @Test
    void calculateTaskPlanningStatus_afterSubprojectDeadline_returnsMissingHours() {
        Task task = validTask();
        Project project = project();
        SubProject subproject = subProject();

        task.setSubprojectId(subproject.getId());
        task.setTimeEstimate(25);

        LocalDate expectedEndDate = LocalDate.of(2026, 12, 21);

        when(projectRepository.findById(task.getProjectId()))
                .thenReturn(Optional.of(project));

        when(subprojectRepository.findById(task.getSubprojectId()))
                .thenReturn(Optional.of(subproject));

        when(taskAssignmentRepository.findAssignmentsByTaskId(task.getId()))
                .thenReturn(List.of(new TaskAssignment(associate(), 5.0)));

        when(workingDays.calculateEndDate(task.getStartDate(), 5))
                .thenReturn(expectedEndDate);

        when(workingDays.countDaysBetween(task.getStartDate(), subproject.getEndDate()))
                .thenReturn(4);

        taskService.calculateTaskPlanningStatus(task, 1);

        assertThat(task.getExpectedEndDate()).isEqualTo(expectedEndDate);
        assertThat(task.isDelayed()).isTrue();
        assertThat(task.getMissingHours()).isEqualTo(5.0);
    }

    //----getTasksById----

    /**
     * Sets task and project ids and finds task by id when calling service class, and checks if the id's matches.
     */
    @Test
    void getTaskById_existingProject_returnsTask() {
        Task task = validTask();
        task.setId(1);
        Project project = project();
        project.setId(1);
        project.setProjectManagerId(1);

        when(taskRepository.findById(1)).thenReturn(Optional.of(task));
        when(projectRepository.findById(1)).thenReturn(Optional.of(project));

        Task found = taskService.getTaskById(1, 1, 1);

        assertThat(found.getId()).isEqualTo(1);
        assertThat(found.getProjectId()).isEqualTo(1);

        verify(taskRepository).findById(task.getId());
    }

    /**
     * Throws exception because task does not exist,
     */
    @Test
    void getTaskById_nonExistingTask_throwException() {

        when(taskRepository.findById(1)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> taskService.getTaskById(1, 1, 1))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("The task could not be found.");

        verify(taskRepository).findById(anyInt());
    }

    /**
     * Throws exception if project id and the tasks project id does not match.
     */
    @Test
    void getTaskById_projectIdDoesNotMatch_throwException() {
        Task task = validTask();
        task.setId(1);
        task.setProjectId(3);
        Project project = project();
        project.setId(3);
        project.setProjectManagerId(2);

        when(taskRepository.findById(2)).thenReturn(Optional.of(task));
        when(projectRepository.findById(3)).thenReturn(Optional.of(project));

        assertThatThrownBy(() -> taskService.getTaskById(2, 2, 2))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("This task does not belong to this project.");

        verify(taskRepository).findById(2);
    }

    //----assignAssociate----

    /**
     * Tests that an associate on the project with no other tasks is assigned correctly.
     */
    @Test
    void assignAssociate_validInput_assignsAssociate() {
        when(taskRepository.findById(20)).thenReturn(Optional.of(task()));
        when(projectRepository.findById(1)).thenReturn(Optional.of(project()));
        when(associateRepository.findById(5)).thenReturn(Optional.of(associate()));
        when(projectAssociateRepository.isAssigned(1, 5)).thenReturn(true);
        when(workingDays.isWorkingDay(any())).thenReturn(true);
        when(workingDays.calculateEndDate(LocalDate.of(2026, 12, 15), 2)).thenReturn(LocalDate.of(2026, 12, 16));

        taskService.assignAssociate(20, 5, 4.0, 1);

        verify(taskAssignmentRepository).assign(20, 5, 4.0);
    }

    /**
     * Tests that two tasks on the same days that add up to 8 hours still assigns and is allowed.
     */
    @Test
    void assignAssociate_capacityExactlyReached_assignsAssociate() {
        Task other = otherTask(30, LocalDate.of(2026, 12, 14));
        when(taskRepository.findById(20)).thenReturn(Optional.of(task()));
        when(projectRepository.findById(1)).thenReturn(Optional.of(project()));
        when(associateRepository.findById(5)).thenReturn(Optional.of(associate()));
        when(projectAssociateRepository.isAssigned(1, 5)).thenReturn(true);
        when(workingDays.isWorkingDay(any())).thenReturn(true);
        when(workingDays.calculateEndDate(LocalDate.of(2026, 12, 15), 2)).thenReturn(LocalDate.of(2026, 12, 16));
        when(workingDays.calculateEndDate(LocalDate.of(2026, 12, 14), 2)).thenReturn(LocalDate.of(2026, 12, 15));
        when(taskAssignmentRepository.findUnfinishedTasksByAssociateId(5)).thenReturn(List.of(other));
        when(taskAssignmentRepository.findAssignmentsByTaskId(20)).thenReturn(List.of());
        when(taskAssignmentRepository.findAssignmentsByTaskId(30))
                .thenReturn(List.of(new TaskAssignment(associate(), 4.0)));

        taskService.assignAssociate(20, 5, 4.0, 1);

        verify(taskAssignmentRepository).assign(20, 5, 4.0);
    }

    /**
     * Tests that planned hours higher than the associate's daily capacity throws exception.
     */
    @Test
    void assignAssociate_plannedHoursHigherThanDailyCapacity_throwsAndDoesNotAssign() {
        when(taskRepository.findById(20)).thenReturn(Optional.of(task()));
        when(projectRepository.findById(1)).thenReturn(Optional.of(project()));
        when(associateRepository.findById(5)).thenReturn(Optional.of(associate()));

        assertThatThrownBy(() -> taskService.assignAssociate(20, 5, 9.0, 1))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Planned hours per day cannot be higher than the daily capacity of Tester Torsten (8.0 hours).");

        verify(taskAssignmentRepository, never()).assign(anyInt(), anyInt(), anyDouble());
    }

    /**
     * Tests that an unknown task throws exception and nothing is assigned.
     */
    @Test
    void assignAssociate_unknownTask_throwsAndDoesNotAssign() {
        when(taskRepository.findById(20)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> taskService.assignAssociate(20, 5, 4.0, 1))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("The task does not exist.");

        verify(taskAssignmentRepository, never()).assign(anyInt(), anyInt(), anyDouble());
    }

    /**
     * Tests that a project manager cannot assign associates to tasks in another manager's project.
     */
    @Test
    void assignAssociate_projectOwnedByOtherManager_throwsAndDoesNotAssign() {
        when(taskRepository.findById(20)).thenReturn(Optional.of(task()));
        when(projectRepository.findById(1)).thenReturn(Optional.of(project()));

        assertThatThrownBy(() -> taskService.assignAssociate(20, 5, 4.0, 2))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("You do not have access to the project.");

        verify(taskAssignmentRepository, never()).assign(anyInt(), anyInt(), anyDouble());
    }

    /**
     * Tests that planned hours of 0 throws exception.
     */
    @Test
    void assignAssociate_plannedHoursZero_throwsAndDoesNotAssign() {
        when(taskRepository.findById(20)).thenReturn(Optional.of(task()));
        when(projectRepository.findById(1)).thenReturn(Optional.of(project()));

        assertThatThrownBy(() -> taskService.assignAssociate(20, 5, 0, 1))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Planned hours per day must be greater than 0.");

        verify(taskAssignmentRepository, never()).assign(anyInt(), anyInt(), anyDouble());
    }

    /**
     * Tests that an unknown associate is throws exception and nothing is assigned.
     */
    @Test
    void assignAssociate_unknownAssociate_throwsAndDoesNotAssign() {
        when(taskRepository.findById(20)).thenReturn(Optional.of(task()));
        when(projectRepository.findById(1)).thenReturn(Optional.of(project()));
        when(associateRepository.findById(5)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> taskService.assignAssociate(20, 5, 4.0, 1))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Associate with id: 5 was not found");

        verify(taskAssignmentRepository, never()).assign(anyInt(), anyInt(), anyDouble());
    }

    /**
     * Tests that an associate who is not on the project cannot be assigned to one of its tasks.
     */
    @Test
    void assignAssociate_associateNotOnProject_throwsAndDoesNotAssign() {
        when(taskRepository.findById(20)).thenReturn(Optional.of(task()));
        when(projectRepository.findById(1)).thenReturn(Optional.of(project()));
        when(associateRepository.findById(5)).thenReturn(Optional.of(associate()));
        when(projectAssociateRepository.isAssigned(1, 5)).thenReturn(false);

        assertThatThrownBy(() -> taskService.assignAssociate(20, 5, 4.0, 1))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("The associate must be assigned to the project before being assigned to a task.");

        verify(taskAssignmentRepository, never()).assign(anyInt(), anyInt(), anyDouble());
    }

    /**
     * Tests that an associate who is already on the task is not assigned twice.
     */
    @Test
    void assignAssociate_alreadyAssignedToTask_throwsAndDoesNotAssign() {
        when(taskRepository.findById(20)).thenReturn(Optional.of(task()));
        when(projectRepository.findById(1)).thenReturn(Optional.of(project()));
        when(associateRepository.findById(5)).thenReturn(Optional.of(associate()));
        when(projectAssociateRepository.isAssigned(1, 5)).thenReturn(true);
        when(taskAssignmentRepository.isAssigned(20, 5)).thenReturn(true);

        assertThatThrownBy(() -> taskService.assignAssociate(20, 5, 4.0, 1))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("The associate is already assigned to this task.");

        verify(taskAssignmentRepository, never()).assign(anyInt(), anyInt(), anyDouble());
    }

    //----updatePlannedHours----

    /**
     * Tests that new hours from task together with another task's hours exceed the working day throws exception.
     */
    @Test
    void updatePlannedHours_exceedsCapacity_throwsAndDoesNotUpdate() {
        Task other = otherTask(30, LocalDate.of(2026, 12, 15));
        when(taskRepository.findById(20)).thenReturn(Optional.of(task()));
        when(projectRepository.findById(1)).thenReturn(Optional.of(project()));
        when(associateRepository.findById(5)).thenReturn(Optional.of(associate()));
        when(taskAssignmentRepository.isAssigned(20, 5)).thenReturn(true);
        when(workingDays.isWorkingDay(any())).thenReturn(true);
        when(workingDays.calculateEndDate(LocalDate.of(2026, 12, 15), 2)).thenReturn(LocalDate.of(2026, 12, 16));
        when(taskAssignmentRepository.findUnfinishedTasksByAssociateId(5)).thenReturn(List.of(other));
        when(taskAssignmentRepository.findAssignmentsByTaskId(20))
                .thenReturn(List.of(new TaskAssignment(associate(), 4.0)));
        when(taskAssignmentRepository.findAssignmentsByTaskId(30))
                .thenReturn(List.of(new TaskAssignment(associate(), 5.0)));

        assertThatThrownBy(() -> taskService.updatePlannedHours(20, 5, 4.0, 1))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Capacity exceeded on 2026-12-15");

        verify(taskAssignmentRepository, never()).updatePlannedHours(anyInt(), anyInt(), anyDouble());
    }

    /**
     * An associate who is not on the task cannot get new planned hours.
     */
    @Test
    void updatePlannedHours_associateNotOnTask_throwsAndDoesNotUpdate() {
        when(taskRepository.findById(20)).thenReturn(Optional.of(task()));
        when(projectRepository.findById(1)).thenReturn(Optional.of(project()));
        when(associateRepository.findById(5)).thenReturn(Optional.of(associate()));
        when(taskAssignmentRepository.isAssigned(20, 5)).thenReturn(false);

        assertThatThrownBy(() -> taskService.updatePlannedHours(20, 5, 4.0, 1))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("The associate is not assigned to this task.");

        verify(taskAssignmentRepository, never()).updatePlannedHours(anyInt(), anyInt(), anyDouble());
    }

    //----unassignAssociate----

    /**
     * An associate on the task is removed from it.
     */
    @Test
    void unassignAssociate_assignedAssociate_removesAssociate() {
        when(taskRepository.findById(20)).thenReturn(Optional.of(task()));
        when(projectRepository.findById(1)).thenReturn(Optional.of(project()));
        when(taskAssignmentRepository.unassign(20, 5)).thenReturn(true);

        taskService.unassignAssociate(20, 5, 1);

        verify(taskAssignmentRepository).unassign(20, 5);
    }

    /**
     * Removing an associate who is not on the task throws exception.
     */
    @Test
    void unassignAssociate_associateNotOnTask_throwsException() {
        when(taskRepository.findById(20)).thenReturn(Optional.of(task()));
        when(projectRepository.findById(1)).thenReturn(Optional.of(project()));
        when(taskAssignmentRepository.unassign(20, 5)).thenReturn(false);

        assertThatThrownBy(() -> taskService.unassignAssociate(20, 5, 1))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("The associate is not assigned to this task.");
    }

    //----getAssignmentsForTask----

    /**
     * The assignments of a task in the manager's own project are returned.
     */
    @Test
    void getAssignmentsForTask_ownTask_returnsAssignments() {
        TaskAssignment assignment = new TaskAssignment(associate(), 4.0);
        when(taskRepository.findById(20)).thenReturn(Optional.of(task()));
        when(projectRepository.findById(1)).thenReturn(Optional.of(project()));
        when(taskAssignmentRepository.findAssignmentsByTaskId(20)).thenReturn(List.of(assignment));

        List<TaskAssignment> result = taskService.getAssignmentsForTask(20, 1);

        assertThat(result).containsExactly(assignment);
    }

    /**
     * A manager cannot see the assignments of a task in another manager's project.
     */
    @Test
    void getAssignmentsForTask_projectOwnedByOtherManager_throwsAndDoesNotLookUp() {
        when(taskRepository.findById(20)).thenReturn(Optional.of(task()));
        when(projectRepository.findById(1)).thenReturn(Optional.of(project()));

        assertThatThrownBy(() -> taskService.getAssignmentsForTask(20, 2))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("You do not have access to the project.");

        verify(taskAssignmentRepository, never()).findAssignmentsByTaskId(anyInt());
    }
}