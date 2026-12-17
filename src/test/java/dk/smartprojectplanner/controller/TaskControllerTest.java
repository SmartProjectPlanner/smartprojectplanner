package dk.smartprojectplanner.controller;

import dk.smartprojectplanner.model.Task;
import dk.smartprojectplanner.service.SubTaskService;
import dk.smartprojectplanner.service.TaskService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;


import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;


/**
 * Tests the endpoints of TaskController with MockMvc.
 * The service is mocked, so only the controller's own work is tested:
 * reading the request, calling the service and redirecting.
 *
 */
@WebMvcTest(TaskController.class)
class TaskControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private TaskService taskService;

    @MockitoBean
    private SubTaskService subTaskService;

    //----createTask----

    /**
     * A valid form is sent to the service with the logged in manager's id,
     * and the user is redirected to the project page.
     *
     * @throws Exception if the request fails
     */
    @Test
    void createTask_validTask_redirectsToProject() throws Exception {
        mockMvc.perform(post("/projects/5/tasks")
                .sessionAttr("userId", 1)
                .param("title", "My Task")
                .param("timeEstimate", "8")
                .param("startDate", "2026-12-15"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/projects/5"));

        verify(taskService).createTask(any(Task.class), eq(1));
    }

    /**
     * A time estimate that is not a number can't be converted, so BindingResult
     * catches it: the service is never called and the user gets an error message.
     *
     * @throws Exception if the request fails
     */
    @Test
    void createTask_serviceThrows_redirectedWithError() throws Exception {
        doThrow(new IllegalArgumentException("Title must be filled out."))
                .when(taskService).createTask(any(Task.class), eq(1));

        mockMvc.perform(post("/projects/5/tasks")
                .sessionAttr("userId", 1)
                .param("title", "")
                .param("timeEstimate", "8")
                .param("startDate", "2026-12-15"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/projects/5"))
                .andExpect(flash().attribute("error", "Title must be filled out."));
    }

    /**
     * A time estimate that is not a number can't be converted, so BindingResult cathes it:
     * the service is never called and the user gets an error message.
     *
     * @throws Exception if the request fails
     */
    @Test
    void createTask_invalidTimeEstimate_redirectWithError() throws Exception {
        mockMvc.perform(post("/projects/5/tasks")
                .sessionAttr("userId", 1)
                .param("title", "My Task")
                .param("timeEstimate", "abc")
                .param("startDate", "2026-12-15"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/projects/5"))
                .andExpect(flash().attribute("error", "Check, that all fields are filled out correctly."));

        verify(taskService, never()).createTask(any(Task.class), anyInt());
    }

    /**
     * When the task is created on the subproject page, the user is sent back to that page.
     *
     * @throws Exception if the request fails
     */
    @Test
    void createTask_fromSubProjectPage_redirectsToSubProjectPage() throws Exception {
        mockMvc.perform(post("/projects/5/tasks")
                        .sessionAttr("userId", 1)
                        .param("returnTo", "subproject")
                        .param("subprojectId", "3")
                        .param("title", "My Task")
                        .param("timeEstimate", "8")
                        .param("startDate", "2026-12-15"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/projects/5/subprojects/3"));

        verify(taskService).createTask(any(Task.class), eq(1));
    }

    /**
     * When the service rejects a task created on the subproject page, the error is shown on that page.
     *
     * @throws Exception if the request fails
     */
    @Test
    void createTask_fromSubProjectPageServiceThrows_redirectedWithError() throws Exception {
        doThrow(new IllegalArgumentException("Start date must be within the subprojects start and end date."))
                .when(taskService).createTask(any(Task.class), eq(1));

        mockMvc.perform(post("/projects/5/tasks")
                        .sessionAttr("userId", 1)
                        .param("returnTo", "subproject")
                        .param("subprojectId", "3")
                        .param("title", "My Task")
                        .param("timeEstimate", "8")
                        .param("startDate", "2026-12-15"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/projects/5/subprojects/3"))
                .andExpect(flash().attribute("error", "Start date must be within the subprojects start and end date."));
    }

    //----updateTask----

    /**
     * A valid update form is sent to the service, and the user is redirected
     * to the project page. The task id comes from the URL.
     *
     * @throws Exception if the request fails
     */
    @Test
    void updateTask_validTask_redirectsToProject() throws Exception {
        mockMvc.perform(post("/projects/5/tasks/7/update")
                .sessionAttr("userId", 1)
                .param("title", "New Title")
                .param("timeEstimate", "4")
                .param("startDate", "2026-12-20"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/projects/5"));

        verify(taskService).updateTask(any(Task.class), eq(1));
    }

    /**
     * When the update is made on the subproject page, the user is sent back to that page.
     *
     * @throws Exception if the request fails
     */
    @Test
    void updateTask_fromSubProjectPage_redirectsToSubProjectPage() throws Exception {
        mockMvc.perform(post("/projects/5/tasks/7/update")
                        .sessionAttr("userId", 1)
                        .param("returnTo", "subproject")
                        .param("subprojectId", "3")
                        .param("title", "New title")
                        .param("timeEstimate", "4")
                        .param("startDate", "2026-12-20"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/projects/5/subprojects/3"));

        verify(taskService).updateTask(any(Task.class), eq(1));
    }

    //----deleteTask----

    /**
     * Deleting sends the task id from the URL and the manager's id to the service
     * and the user is redirected to the project page.
     *
     * @throws Exception    if the request fails
     */
    @Test
    void deleteTask_existingTask_redirectToProject() throws Exception {
        mockMvc.perform(post("/projects/5/tasks/7/delete")
                .sessionAttr("userId", 1))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/projects/5"));

        verify(taskService).deleteTask(7, 1);
    }

    /**
     * When the delete is made on the subproject page, the user is sent back to that page.
     *
     * @throws Exception if the request fails
     */
    @Test
    void deleteTask_fromSubProjectPage_redirectsToSubProjectPage() throws Exception {
        mockMvc.perform(post("/projects/5/tasks/7/delete")
                        .sessionAttr("userId", 1)
                        .param("returnTo", "subproject")
                        .param("subprojectId", "3"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/projects/5/subprojects/3"));

        verify(taskService).deleteTask(7, 1);
    }

    //----showTask----

    /**
     * Show a task page with the specific task attributes.
     *
     * @throws Exception if the request or response fails
     */
    @Test
    void showTask_existingTask_returnsTaskWithView() throws Exception{
        when(taskService.getTaskById(3, 5, 7)).thenReturn(new Task());

        mockMvc.perform(get("/projects/{id}/tasks/{taskId}", 3, 5).sessionAttr("userId", 7))
                .andExpect(status().isOk())
                .andExpect(view().name("task"))
                .andExpect(model().attributeExists("task"));

        verify(taskService).getTaskById(3, 5, 7);
    }

    /**
     * Show a task pag but throws an exception because project id does not match the tasks project id.
     *
     * @throws Exception if the request or response fails
     */
    @Test
    void showTask_existingTask_redirectedWithError() throws Exception {

        when(taskService.getTaskById(3,5,7)).thenThrow(new IllegalArgumentException("This task does not belong to this project. "));

        mockMvc.perform(get("/projects/{id}/tasks/{taskId}", 3, 5).sessionAttr("userId", 7))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/projects/" + 3))
                .andExpect(flash().attribute("error", "This task does not belong to this project. "));

        verify(taskService).getTaskById(3, 5, 7);
    }
}