package dk.smartprojectplanner.service;

import dk.smartprojectplanner.model.SubTask;
import dk.smartprojectplanner.repository.SubTaskRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;


/**
 * Unit test for SubTaskService
 */
@ExtendWith(MockitoExtension.class)
public class SubTaskServiceTest {


    @Mock
    private SubTaskRepository subTaskRepository;

    @Mock
    private TaskService taskService;

    @InjectMocks
    private SubTaskService subTaskService;

    public SubTask validSubTask() {
        SubTask subTask = new SubTask();
        subTask.setId(1);
        subTask.setTaskId(1);
        subTask.setTitle("Stor opgave");
        subTask.setDescription("Beskrivelsen");

        return subTask;
    }

    /**
     * throws exception when trying to create subtask because title is null and subtask is not saved in repository
     */
    @Test
    void createSubTask_titleIsNull_throwsAndDoesNotSave() {
        SubTask subTask = validSubTask();
        subTask.setTitle(null);

        IllegalArgumentException e = assertThrows(
                IllegalArgumentException.class,
                () -> subTaskService.save(subTask));

        assertEquals("Title has to be filled out. ", e.getMessage());
        verify(subTaskRepository, never()).save(any(SubTask.class));
    }

    /**
     *  throws exception when trying to create subtask because title is blank and subtask is not saved in repository
     */
    @Test
    void createSubTask_titleIsBlank_throwsAndDoesNotSave() {
        SubTask subTask = validSubTask();
        subTask.setTitle(" ");

        IllegalArgumentException e = assertThrows(
                IllegalArgumentException.class,
                () -> subTaskService.save(subTask));

        assertEquals("Title has to be filled out. ", e.getMessage());
        verify(subTaskRepository, never()).save(any(SubTask.class));
    }

    /**
     *  throws exception when trying to create subtask because title is over 100 characters and subtask is not saved in repository
     */
    @Test
    void createSubTask_titleIsToLong_throwsAndDoesNotSave() {
        SubTask subTask = validSubTask();
        subTask.setTitle("m".repeat(101));

        IllegalArgumentException e = assertThrows(
                IllegalArgumentException.class,
                () -> subTaskService.save(subTask));

        assertEquals("Title can not be more then 100 characters. ", e.getMessage());
        verify(subTaskRepository, never()).save(any(SubTask.class));
    }

    /**
     * valid subtask in service calls repository class and saves subtask
     */
    @Test
    void createSubTask_validSubTask_DoesSave() {
        SubTask subTask = validSubTask();

        subTaskService.save(subTask);

        verify(subTaskRepository).save(subTask);
    }

    /**
     * valid subtasks are returned with a specific task id
     */
    @Test
    void getAllSubTasks_validSubTasks_subTasksReturned() {
        List<SubTask> subTasks = List.of(validSubTask());

        when(subTaskRepository.findAllById(1)).thenReturn(subTasks);

        List<SubTask> result = subTaskService.getAllSubTaskForTask(1, 1, 1);

        assertThat(result).isEqualTo(subTasks);

        verify(subTaskRepository).findAllById(1);
        verify(taskService).getTaskById(1, 1, 1);

    }










}


