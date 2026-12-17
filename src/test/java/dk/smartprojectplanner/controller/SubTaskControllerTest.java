package dk.smartprojectplanner.controller;

import dk.smartprojectplanner.model.Project;
import dk.smartprojectplanner.model.SubTask;
import dk.smartprojectplanner.model.Task;
import dk.smartprojectplanner.service.SubTaskService;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Tests the SubTaskController endpoints using MockMVC.
 * The service class is mocked so it is only the controller being tested.
 */
@WebMvcTest(SubTaskController.class)
public class SubTaskControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private SubTaskService subTaskService;

    //----testData----

    /**
     * Creates a valid subtask to use as test data.
     *
     * @param taskId    the id of the task the subtask belongs to
     * @return          a subtask with an id, a title and a description
     */
    public SubTask validSubTask(int taskId) {
        SubTask subTask = new SubTask();
        subTask.setId(1);
        subTask.setTaskId(taskId);
        subTask.setTitle("Big Task");
        subTask.setDescription("Description");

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
        task.setTitle("Big Task");
        task.setDescription("Big Description");
        task.setTimeEstimate(4);
        task.setStartDate(LocalDate.of(2030, 12, 30));
        return task;
    }

    /**
     * Creates a valid project to use as test data.
     *
     * @return a project with an id, a project manager id, a title, a description, a start date and a deadline
     */
    private Project validProject() {
        Project project = new Project();
        project.setId(1);
        project.setProjectManagerId(1);
        project.setTitle("A project");
        project.setDescription("Description");
        project.setStartDate(LocalDate.of(2030, 6, 1));
        project.setDeadline(LocalDate.of(2030, 12, 1));
        return project;
    }

    //----createSubTask----

    /**
     * Creates a valid subtask and redirects to task view.
     *
     * @throws Exception if the request fails
     */
    @Test
    void createSubTask_validSubTask_redirectToTask() throws Exception{

        mockMvc.perform(post("/projects/{projectId}/tasks/{taskId}", 1, 1)
                .sessionAttr("userId", 1)
                .param("title", "Big Task")
                .param("description", "Description")
                .param("done", "false"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/projects/1/tasks/1"));

        ArgumentCaptor<SubTask> captor = ArgumentCaptor.forClass(SubTask.class);
        ArgumentCaptor<Integer> projectId = ArgumentCaptor.forClass(int.class);
        ArgumentCaptor<Integer> projectManagerId = ArgumentCaptor.forClass(int.class);
        verify(subTaskService).save(captor.capture(), projectId.capture(), projectManagerId.capture());
        assertEquals(1, projectId.getValue());
        assertEquals(1, projectManagerId.getValue());
        assertEquals("Big Task", captor.getValue().getTitle());
        assertEquals("Description", captor.getValue().getDescription());
        assertEquals(false, captor.getValue().getDone());
    }

    /**
     * Tests if an exception is thrown when creating a subtask with no title.
     *
     * @throws Exception if the request fails
     */
    @Test
    void createSubTask_noTitle_exceptionThrownAndRedirected() throws Exception {
        doThrow(new IllegalArgumentException("Title has to be filled out.")).when(subTaskService).save(any(SubTask.class), any(int.class), any(int.class));

        mockMvc.perform(post("/projects/{projectId}/tasks/{taskId}", 1, 1)
                .sessionAttr("userId", 1)
                .param("title", "")
                .param("description", "Description")
                .param("done", "false"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/projects/1/tasks/1"))
                .andExpect(flash().attribute("error", "Title has to be filled out."));

        verify(subTaskService).save(any(SubTask.class), any(int.class), any(int.class));

    }

    //----editSubtask----

    /**
     * Tests valid subtask has updated attributes, and redirects to task view.
     *
     * @throws Exception if the request fails
     */
    @Test
    void editSubtask_validSubTask_redirectToTask() throws Exception {
        Project project = validProject();
        Task task = validTask(project.getId());
        SubTask subTask = validSubTask(task.getId());

        subTask.setTitle("New Task");
        subTask.setDescription("New Description");
        subTask.setDone(true);

        mockMvc.perform(post("/projects/" + project.getId() + "/tasks/" + task.getId() + "/subtask/" + subTask.getId() + "/update")
                        .sessionAttr("userId", 1)
                        .param("title", "New Task")
                        .param("description", "New Description")
                        .param("done", "true"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/projects/1/tasks/1"));

        ArgumentCaptor<SubTask> captor = ArgumentCaptor.forClass(SubTask.class);
        ArgumentCaptor<Integer> captorProjectId = ArgumentCaptor.forClass(int.class);
        ArgumentCaptor<Integer> captorTaskId = ArgumentCaptor.forClass(int.class);
        ArgumentCaptor<Integer> captorSubTaskId = ArgumentCaptor.forClass(int.class);
        ArgumentCaptor<Integer> captorProjectManagerId = ArgumentCaptor.forClass(int.class);

        verify(subTaskService).editSubTask(captor.capture(), captorProjectId.capture(), captorTaskId.capture(),
                captorSubTaskId.capture(), captorProjectManagerId.capture());

        assertEquals(project.getId(), captorProjectId.getValue());
        assertEquals(project.getProjectManagerId(), captorProjectManagerId.getValue());
        assertEquals(task.getId(), captorTaskId.getValue());
        assertEquals(subTask.getId(), captorSubTaskId.getValue());
        assertEquals("New Task", captor.getValue().getTitle());
        assertEquals("New Description", captor.getValue().getDescription());
        assertEquals(true, captor.getValue().getDone());
    }

    /**
     * task id does not match subtasks task id and throws exception in service class when trying to edit a subtask.
     *
     * @throws Exception if request fails
     */
    @Test
    void editSubTask_taskIdDoesNotMatchTheSubTasksTaskId_redirectAndThrowException() throws Exception {
        doThrow(new IllegalArgumentException("Task id does not match subtask.")).when(subTaskService).editSubTask(any(SubTask.class),
                any(int.class),
                any(int.class),
                any(int.class),
                any(int.class));

        mockMvc.perform(post("/projects/{projectId}/tasks/{taskId}/subtask/{subtaskId}/update", 1, 1, 1)
                        .sessionAttr("userId", 1)
                        .param("title", "Title")
                        .param("description", "Description")
                        .param("done", "false"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/projects/1/tasks/1"))
                .andExpect(flash().attribute("error", "Task id does not match subtask."));

        verify(subTaskService).editSubTask(any(SubTask.class), any(int.class), any(int.class), any(int.class), any(int.class));
    }

    //----deleteSubTask----

    /**
     * Deletes a valid subtask and gives a success message.
     *
     * @throws Exception if request fails
     */
    @Test
    void deleteSubTask_validSubTask_redirectToTask() throws Exception {
        Project project = validProject();
        Task task = validTask(project.getId());
        SubTask subTask = validSubTask(task.getId());

        mockMvc.perform(post("/projects/" + project.getId() + "/tasks/" + task.getId() + "/subtask/" + subTask.getId() + "/delete")
                        .sessionAttr("userId", 1))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/projects/1/tasks/1"))
                .andExpect(flash().attribute("successMessage", "Subtask has been deleted. "));

        verify(subTaskService).deleteSubTask(project.getId(), task.getId(), subTask.getId(), project.getProjectManagerId());
    }

    /**
     * task id does not match subtasks task id and throws exception in service class when trying to delete a subtask.
     *
     * @throws Exception if request fails
     */
    @Test
    void deleteSubTask_taskIdDoesNotMatchTheSubTasksTaskId_redirectAndThrowException() throws Exception {
        doThrow(new IllegalArgumentException("Task id does not match subtask. ")).when(subTaskService).deleteSubTask(
                any(int.class),
                any(int.class),
                any(int.class),
                any(int.class));

        mockMvc.perform(post("/projects/{projectId}/tasks/{taskId}/subtask/{subtaskId}/delete", 1, 1, 1)
                        .sessionAttr("userId", 1))

                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/projects/1/tasks/1"))
                .andExpect(flash().attribute("error", "Task id does not match subtask. "));

        verify(subTaskService).deleteSubTask(any(int.class), any(int.class), any(int.class), any(int.class));

    }
}