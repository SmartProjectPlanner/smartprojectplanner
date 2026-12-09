package dk.smartprojectplanner.controller;

import dk.smartprojectplanner.model.SubTask;
import dk.smartprojectplanner.service.SubTaskService;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Tests the SubTaskController endpoints using MockMVC
 * The service class is mocked so it is only the controller being tested
 */

@WebMvcTest(SubTaskController.class)
public class SubTaskControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private SubTaskService subTaskService;

    public SubTask validSubTask() {
        SubTask subTask = new SubTask();
        subTask.setId(77);
        subTask.setTaskId(77);
        subTask.setTitle("Stor opgave");
        subTask.setDescription("Beskrivelsen");

        return subTask;
    }

    /**
     * Creates a valid subtask and redirects to task view
     *
     * @throws Exception if the request fails
     */
    @Test
    void createSubTask_validSubTask_redirectToTask() throws Exception{

        mockMvc.perform(post("/projects/{projectId}/tasks/{taskId}", 1, 1)
                .sessionAttr("userId", 1)
                .param("title", "Stor opgave")
                .param("description", "Beskrivelsen")
                .param("done", "false"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/projects/1/tasks/1"));

        ArgumentCaptor<SubTask> captor = ArgumentCaptor.forClass(SubTask.class);
        verify(subTaskService).save(captor.capture());
        assertEquals("Stor opgave", captor.getValue().getTitle());
        assertEquals("Beskrivelsen", captor.getValue().getDescription());
        assertEquals(false, captor.getValue().getDone());
    }

    /**
     * Tests if an exception is thrown when creating a subtask with no title
     *
     * @throws Exception if the request fails
     */
    @Test
    void createSubTask_noTitle_exceptionThrownAndRedirected() throws Exception {
        doThrow(new IllegalArgumentException("Title has to be filled out. ")).when(subTaskService).save(any(SubTask.class));

        mockMvc.perform(post("/projects/{projectId}/tasks/{taskId}", 1, 1)
                .sessionAttr("userId", 1)
                .param("title", "")
                .param("description", "Beskrivelsen")
                .param("done", "false"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/projects/1/tasks/1"))
                .andExpect(flash().attribute("error", "Title has to be filled out. "));

        verify(subTaskService).save(any(SubTask.class));

    }












}
