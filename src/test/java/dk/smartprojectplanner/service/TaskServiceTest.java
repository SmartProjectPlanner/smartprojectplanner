package dk.smartprojectplanner.service;


import dk.smartprojectplanner.model.Project;
import dk.smartprojectplanner.model.Task;
import dk.smartprojectplanner.repository.ProjectRepository;
import dk.smartprojectplanner.repository.TaskRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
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

    @InjectMocks
    private TaskService taskService;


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
        task.setTitle("Min Opgave");
        task.setTimeEstimate(8);
        task.setStartDate(LocalDate.of(2026, 12, 15));
        return task;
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
                .hasMessage("Titel skal være udfyldt.");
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
                .hasMessage("Tidsestimatet skal være større end 0.");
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
                .hasMessage("Startdatoen kan ikke ligge før projektets startdato.");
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
                .hasMessage("Startdatoen kan ikke ligge efter projektets deadline.");

        verify(taskRepository, never()).save(any(Task.class));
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
        task.setTitle("Ny Titel");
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
                .hasMessage("Opgaven findes ikke.");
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
     * Deleting a task that does not exist is rejected, because no task has that id
     */
    @Test
    void deleteTask_unknownId_throws() {
        when(taskRepository.findById(5)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> taskService.deleteTask(5, 1))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Opgaven findes ikke.");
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

    /**
     * Sets task and project ids and finds task by id when calling service class, and checks if the id's matches
     *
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
     * throws exception because task does not exist
     */
    @Test
    void getTaskById_nonExistingTask_throwException() {

        when(taskRepository.findById(1)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> taskService.getTaskById(1, 1, 1))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("task could not be found. ");

        verify(taskRepository).findById(anyInt());
    }

    /**
     * throws exception if project id and the tasks project id does not match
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
                .hasMessage("This task does not belong to this project. ");

        verify(taskRepository).findById(2);
    }

}
