package dk.smartprojectplanner.service;

import dk.smartprojectplanner.model.SubTask;
import dk.smartprojectplanner.repository.SubTaskRepository;
import dk.smartprojectplanner.utility.SubTaskValidator;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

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

    @Spy
    private SubTaskValidator subTaskValidator;

    @InjectMocks
    private SubTaskService subTaskService;

    public SubTask validSubTask() {
        SubTask subTask = new SubTask();
        subTask.setId(1);
        subTask.setTaskId(1);
        subTask.setTitle("Stor opgave");
        subTask.setDescription("Beskrivelsen");
        subTask.setDone(false);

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

    /**
     * Test if an edited valid subtask is saved in database
     */
    @Test
    void editSubTask_validSubTask_subTaskUpdated() {

        SubTask subTask = validSubTask();

        when(subTaskRepository.findSubTaskById(1)).thenReturn(Optional.of(subTask));

        subTask.setTitle("Ny title");
        subTask.setDescription("Ny beskrivelse");
        subTask.setDone(true);

        subTaskService.editSubTask(subTask, subTask.getTaskId(), subTask.getId());

        ArgumentCaptor<SubTask> captor = ArgumentCaptor.forClass(SubTask.class);
        ArgumentCaptor<Integer> captorId = ArgumentCaptor.forClass(Integer.class);
        verify(subTaskRepository).update(captor.capture(), captorId.capture());

        assertThat(captorId.getValue()).isEqualTo(1);
        assertThat(captor.getValue().getTitle()).isEqualTo("Ny title");
        assertThat(captor.getValue().getDescription()).isEqualTo("Ny beskrivelse");
        assertThat(captor.getValue().getDone()).isEqualTo(true);

    }

    /**
     * Task id does not match the subtasks task id and throws an exception
     */
    @Test
    void editSubTask_taskIdDoesNotMatch_throwsException() {

        SubTask subTask = validSubTask();

        when(subTaskRepository.findSubTaskById(1)).thenReturn(Optional.of(subTask));

        subTask.setTaskId(33);

        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> subTaskService.editSubTask(subTask, 1, 1)
        );

        assertThat(e.getMessage()).isEqualTo("Task id does not match subtask. ");

        verify(subTaskRepository, never()).update(any(SubTask.class), any(int.class));

    }

    /**
     * findSubTaskById can not find the subtask provided with its id in the database, and throws an exception
     */
    @Test
    void editSubTask_SubTaskByIdCanNotBeFound_throwsException() {

        SubTask subTask = validSubTask();
        subTask.setId(5);

        when(subTaskRepository.findSubTaskById(1)).thenReturn(Optional.empty());

        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> subTaskService.editSubTask(subTask, 1, 1));

        assertThat(e.getMessage()).isEqualTo("Subtask could not be found ");


        verify(subTaskRepository, never()).update(any(SubTask.class), any(int.class));
    }


    /**
     * Finds old subtask in database, validates if task id matches old subtask task id and calls delete in repository
     */
    @Test
    void deleteSubTask_validSubTask_deletesFromDatabase() {

        SubTask subTask = validSubTask();

        when(subTaskRepository.findSubTaskById(1)).thenReturn(Optional.of(subTask));

        subTaskService.deleteSubTask(subTask.getTaskId(), subTask.getId());

        verify(subTaskRepository).delete(subTask.getId());

    }

    /**
     * Finds old subtask in database, it does not find it and throws exception
     */
    @Test
    void deleteSubTask_SubTaskByIdCanNotBeFound_throwsException() {


        when(subTaskRepository.findSubTaskById(1)).thenReturn(Optional.empty());

        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> subTaskService.deleteSubTask(1, 1));

        assertThat(e.getMessage()).isEqualTo("Subtask could not be found ");


        verify(subTaskRepository, never()).delete(any(int.class));

    }

    /**
     * Task id does not match the subtasks task id and throws an exception
     */
    @Test
    void deleteSubTask_taskIdDoesNotMatch_throwsException() {

        SubTask subTask = validSubTask();
        subTask.setTaskId(22);

        when(subTaskRepository.findSubTaskById(1)).thenReturn(Optional.of(subTask));


        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> subTaskService.deleteSubTask(1, 1)
        );

        assertThat(e.getMessage()).isEqualTo("Task id does not match subtask. ");

        verify(subTaskRepository, never()).delete(any(int.class));

    }

}


