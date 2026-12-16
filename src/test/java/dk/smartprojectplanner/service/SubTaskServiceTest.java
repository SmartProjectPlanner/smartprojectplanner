package dk.smartprojectplanner.service;

import dk.smartprojectplanner.model.Project;
import dk.smartprojectplanner.model.SubTask;
import dk.smartprojectplanner.model.Task;
import dk.smartprojectplanner.repository.SubTaskRepository;
import dk.smartprojectplanner.utility.SubTaskValidator;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Unit tests for SubTaskService.
 * The repository and TaskService are mocked, while the validation is a spy,
 * so the real validation rules run in the tests.
 */
@ExtendWith(MockitoExtension.class)
public class SubTaskServiceTest {

    @Mock
    private SubTaskRepository subTaskRepository;

    @Mock
    private TaskService taskService;

    @Spy
    private SubTaskValidator subTaskValidator;

    @InjectMocks
    private SubTaskService subTaskService;

    //----testData----

    /**
     * Creates a valid subtask to use as test data.
     *
     * @param taskId    the id of the task the subtask belongs to
     * @return          a subtask with an id, a title and a description, marked as not done
     */
    public SubTask validSubTask(int taskId) {
        SubTask subTask = new SubTask();
        subTask.setId(1);
        subTask.setTaskId(taskId);
        subTask.setTitle("Stor opgave");
        subTask.setDescription("Beskrivelsen");
        subTask.setDone(false);

        return subTask;
    }

    /**
     * Creates a valid task to use as test data.
     *
     * @param projectId the id of the project the task belongs to
     * @return          a task with an id, a title, a description, a time estimate of 4 hours and a start date
     */
    private Task validTask(int projectId) {
        Task task = new Task();
        task.setId(1);
        task.setProjectId(projectId);
        task.setTitle("Stor Opgave");
        task.setDescription("Stor Beskrivelse");
        task.setTimeEstimate(4);
        task.setStartDate(LocalDate.of(2030, 12, 30));
        return task;
    }

    /**
     * Creates a valid project to use as test data.
     *
     * @return a project with an id, a project manager id, a title, a description, a start date and a dealine
     */
    private Project validProject() {
        Project project = new Project();
        project.setId(1);
        project.setProjectManagerId(1);
        project.setTitle("Et projekt");
        project.setDescription("Beksrivelse");
        project.setStartDate(LocalDate.of(2030, 6, 1));
        project.setDeadline(LocalDate.of(2030, 12, 1));
        return project;
    }

    //----createSubTask----

    /**
     * Throws exception when trying to create subtask because title is null and subtask is not saved in repository.
     */
    @Test
    void createSubTask_titleIsNull_throwsAndDoesNotSave() {
        Project project = validProject();

        Task task = validTask(project.getId());

        SubTask subTask = validSubTask(task.getId());
        subTask.setTitle(null);

        IllegalArgumentException e = assertThrows(
                IllegalArgumentException.class,
                () -> subTaskService.save(subTask, project.getId(), project.getProjectManagerId()));

        assertEquals("Title has to be filled out.", e.getMessage());
        verify(subTaskRepository, never()).save(any(SubTask.class));
    }

    /**
     * Throws exception when trying to create subtask because title is blank and subtask is not saved in repository.
     */
    @Test
    void createSubTask_titleIsBlank_throwsAndDoesNotSave() {
        Project project = validProject();

        Task task = validTask(project.getId());

        SubTask subTask = validSubTask(task.getId());
        subTask.setTitle(" ");

        IllegalArgumentException e = assertThrows(
                IllegalArgumentException.class,
                () -> subTaskService.save(subTask, project.getId(), project.getProjectManagerId()));

        assertEquals("Title has to be filled out.", e.getMessage());
        verify(subTaskRepository, never()).save(any(SubTask.class));
    }

    /**
     * Throws exception when trying to create subtask because title is over 100 characters and subtask is not saved in repository.
     */
    @Test
    void createSubTask_titleIsToLong_throwsAndDoesNotSave() {
        Project project = validProject();

        Task task = validTask(project.getId());

        SubTask subTask = validSubTask(task.getId());
        subTask.setTitle("m".repeat(101));

        IllegalArgumentException e = assertThrows(
                IllegalArgumentException.class,
                () -> subTaskService.save(subTask, project.getId(), project.getProjectManagerId()));

        assertEquals("Title must not be greater than 100 characters.", e.getMessage());
        verify(subTaskRepository, never()).save(any(SubTask.class));
    }

    /**
     * Valid subtask in service calls repository class and saves subtask.
     */
    @Test
    void createSubTask_validSubTask_DoesSave() {
        Project project = validProject();

        Task task = validTask(project.getId());

        SubTask subTask = validSubTask(task.getId());

        when(taskService.getTaskById(project.getId(), task.getId(), project.getProjectManagerId())).thenReturn(task);

        subTaskService.save(subTask, project.getId(), project.getProjectManagerId());

        verify(subTaskRepository).save(subTask);
    }

    //----getAllSubTasks----

    /**
     * Valid subtasks are returned with a specific task id.
     */
    @Test
    void getAllSubTasks_validSubTasks_subTasksReturned() {
        Project project = validProject();

        Task task = validTask(project.getId());

        List<SubTask> subTasks = List.of(validSubTask(task.getId()));

        when(subTaskRepository.findAllById(1)).thenReturn(subTasks);

        List<SubTask> result = subTaskService.getAllSubTaskForTask(1, 1, 1);

        assertThat(result).isEqualTo(subTasks);

        verify(subTaskRepository).findAllById(1);
        verify(taskService).getTaskById(1, 1, 1);
    }

    //----editSubTask----

    /**
     * Test if an edited valid subtask is saved in database.
     */
    @Test
    void editSubTask_validSubTask_subTaskUpdated() {

        Project project = validProject();

        Task task = validTask(project.getId());

        SubTask subTask = validSubTask(task.getId());

        when(subTaskRepository.findSubTaskById(1)).thenReturn(Optional.of(subTask));

        when(taskService.getTaskById(project.getId(), task.getId(), project.getProjectManagerId())).thenReturn(task);

        subTask.setTitle("New Title");
        subTask.setDescription("New Description");
        subTask.setDone(true);

        subTaskService.editSubTask(subTask, project.getId(), subTask.getTaskId(), subTask.getId(), project.getProjectManagerId());

        ArgumentCaptor<SubTask> captor = ArgumentCaptor.forClass(SubTask.class);
        ArgumentCaptor<Integer> captorId = ArgumentCaptor.forClass(Integer.class);
        verify(subTaskRepository).update(captor.capture(), captorId.capture());

        assertThat(captorId.getValue()).isEqualTo(1);
        assertThat(captor.getValue().getTitle()).isEqualTo("New Title");
        assertThat(captor.getValue().getDescription()).isEqualTo("New Description");
        assertThat(captor.getValue().getDone()).isEqualTo(true);
    }

    /**
     * Task id does not match the subtasks task id and throws an exception.
     */
    @Test
    void editSubTask_taskIdDoesNotMatch_throwsException() {
        Project project = validProject();

        Task task = validTask(project.getId());

        SubTask subTask = validSubTask(task.getId());

        when(subTaskRepository.findSubTaskById(1)).thenReturn(Optional.of(subTask));

        subTask.setTaskId(33);

        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> subTaskService.editSubTask(subTask, 1, 1, 1, 1)
        );

        assertThat(e.getMessage()).isEqualTo("Task id does not match subtask. ");

        verify(subTaskRepository, never()).update(any(SubTask.class), any(int.class));

    }

    /**
     * FindSubTaskById can not find the subtask provided with its id in the database, and throws an exception.
     */
    @Test
    void editSubTask_SubTaskByIdCanNotBeFound_throwsException() {
        Project project = validProject();

        Task task = validTask(project.getId());

        SubTask subTask = validSubTask(task.getId());
        subTask.setId(5);

        when(subTaskRepository.findSubTaskById(1)).thenReturn(Optional.empty());

        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> subTaskService.editSubTask(subTask, 1, 1, 1, 1));

        assertThat(e.getMessage()).isEqualTo("Subtask could not be found ");


        verify(subTaskRepository, never()).update(any(SubTask.class), any(int.class));
    }

    //----deleteSubTask----

    /**
     * Finds old subtask in database, validates if task id matches old subtask task id and calls delete in repository.
     */
    @Test
    void deleteSubTask_validSubTask_deletesFromDatabase() {
        Project project = validProject();

        Task task = validTask(project.getId());

        SubTask subTask = validSubTask(task.getId());

        when(subTaskRepository.findSubTaskById(1)).thenReturn(Optional.of(subTask));

        when(taskService.getTaskById(project.getId(), task.getId(), project.getProjectManagerId())).thenReturn(task);

        subTaskService.deleteSubTask(project.getId(), subTask.getTaskId(), subTask.getId(), project.getProjectManagerId());

        verify(subTaskRepository).delete(subTask.getId());

    }

    /**
     * Finds old subtask in database, it does not find it and throws exception.
     */
    @Test
    void deleteSubTask_SubTaskByIdCanNotBeFound_throwsException() {


        when(subTaskRepository.findSubTaskById(1)).thenReturn(Optional.empty());

        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> subTaskService.deleteSubTask(1, 1, 1, 1));

        assertThat(e.getMessage()).isEqualTo("Subtask could not be found ");


        verify(subTaskRepository, never()).delete(any(int.class));
    }

    /**
     * Task id does not match the subtasks task id and throws an exception.
     */
    @Test
    void deleteSubTask_taskIdDoesNotMatch_throwsException() {

        Project project = validProject();

        Task task = validTask(project.getId());

        SubTask subTask = validSubTask(task.getId());
        subTask.setTaskId(22);

        when(subTaskRepository.findSubTaskById(1)).thenReturn(Optional.of(subTask));


        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> subTaskService.deleteSubTask(1, 1, 1, 1)
        );

        assertThat(e.getMessage()).isEqualTo("Task id does not match subtask. ");

        verify(subTaskRepository, never()).delete(any(int.class));
    }
}