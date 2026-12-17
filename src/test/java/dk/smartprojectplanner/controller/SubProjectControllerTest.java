package dk.smartprojectplanner.controller;

import dk.smartprojectplanner.model.SubProject;
import dk.smartprojectplanner.model.Task;
import dk.smartprojectplanner.service.SubProjectService;
import dk.smartprojectplanner.service.TaskService;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Tests the endpoints of SubProjectController with MockMvc.
 * The service is mocked, so only the controller's own work is tested.
 */
@WebMvcTest(SubProjectController.class)
class SubProjectControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private SubProjectService subProjectService;

    @MockitoBean
    private TaskService taskService;


    //----createSubProject----

    /**
     * A valid form is sent to the service with the project id from the URL and the logged in
     * manager's id, and the user is redirected to the project page.
     *
     * @throws Exception if the request fails
     */
    @Test
    void createSubProject_validForm_redirectsToProject() throws Exception {
        mockMvc.perform(post("/projects/5/subprojects")
                        .sessionAttr("userId", 1)
                        .param("title", "My Subproject")
                        .param("startDate", "2026-12-05")
                        .param("endDate", "2026-12-20"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/projects/5"));

        ArgumentCaptor<SubProject> captor = ArgumentCaptor.forClass(SubProject.class);
        verify(subProjectService).createSubProject(captor.capture(), eq(1));
        assertEquals(5, captor.getValue().getProjectId());
        assertEquals("My Subproject", captor.getValue().getTitle());
        assertEquals(LocalDate.of(2026, 12, 5), captor.getValue().getStartDate());
        assertEquals(LocalDate.of(2026, 12, 20), captor.getValue().getEndDate());
    }

    /**
     * When the service rejects the subproject, the user is redirected back with the error message.
     *
     * @throws Exception if the request fails
     */
    @Test
    void createSubProject_serviceThrows_redirectedWithError() throws Exception {
        doThrow(new IllegalArgumentException("Title must be filled out."))
                .when(subProjectService).createSubProject(any(SubProject.class), eq(1));

        mockMvc.perform(post("/projects/5/subprojects")
                        .sessionAttr("userId", 1)
                        .param("title", "")
                        .param("startDate", "2026-12-05")
                        .param("endDate", "2026-12-20"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/projects/5"))
                .andExpect(flash().attribute("error", "Title must be filled out."));
    }

    /**
     * A date that cannot be converted is caught by BindingResult: the service is never called
     * and the user gets an error message.
     *
     * @throws Exception if the request fails
     */
    @Test
    void createSubProject_invalidDate_redirectedWithErrorAndServiceNotCalled() throws Exception {
        mockMvc.perform(post("/projects/5/subprojects")
                        .sessionAttr("userId", 1)
                        .param("title", "My Subproject")
                        .param("startDate", "not-a-date")
                        .param("endDate", "2026-12-20"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/projects/5"))
                .andExpect(flash().attributeExists("error"));

        verify(subProjectService, never()).createSubProject(any(), anyInt());
    }

    //----updateSubProject----

    /**
     * A valid edit form is sent to the service with the subproject id from the URL.
     *
     * @throws Exception if the request fails
     */
    @Test
    void updateSubProject_validForm_redirectsToProject() throws Exception {
        mockMvc.perform(post("/projects/5/subprojects/7/update")
                        .sessionAttr("userId", 1)
                        .param("title", "New name")
                        .param("startDate", "2026-12-05")
                        .param("endDate", "2026-12-20"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/projects/5"));

        ArgumentCaptor<SubProject> captor = ArgumentCaptor.forClass(SubProject.class);
        verify(subProjectService).updateSubProject(captor.capture(), eq(1));
        assertEquals(7, captor.getValue().getId());
        assertEquals("New name", captor.getValue().getTitle());
    }

    /**
     * When the service rejects the change, the user is redirected back with the error message.
     *
     * @throws Exception if the request fails
     */
    @Test
    void updateSubProject_serviceThrows_redirectedWithError() throws Exception {
        doThrow(new IllegalArgumentException("A task in the subproject would start outside the new dates."))
                .when(subProjectService).updateSubProject(any(SubProject.class), eq(1));

        mockMvc.perform(post("/projects/5/subprojects/7/update")
                        .sessionAttr("userId", 1)
                        .param("title", "New name")
                        .param("startDate", "2026-12-05")
                        .param("endDate", "2026-12-20"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/projects/5"))
                .andExpect(flash().attribute("error", "A task in the subproject would start outside the new dates."));
    }

    /**
     * When edit comes from the subproject page, the user is sent back to that page.
     *
     * @throws Exception    if the request fails
     */
    @Test
    void updateSubProject_fromSubProjectPage_redirectsToSubProjectPage() throws Exception {
        mockMvc.perform(post("/projects/5/subprojects/7/update")
                .sessionAttr("userId", 1)
                .param("returnTo", "subproject")
                .param("title", "New Name")
                .param("startDate", "2026-12-05")
                .param("endDate", "2026-12-20"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/projects/5/subprojects/7"));

        verify(subProjectService).updateSubProject(any(SubProject.class), eq(1));
    }

    /**
     * When the service rejects an edit made on the subproject page, the error is shown on that page.
     *
     * @throws Exception if the request fails
     */
    @Test
    void updateSubProject_fromSubProjectPageServiceThrows_redirectedWithError() throws Exception {
        doThrow(new IllegalArgumentException("A task in the subproject would start outside the new dates."))
                .when(subProjectService).updateSubProject(any(SubProject.class), eq(1));

        mockMvc.perform(post("/projects/5/subprojects/7/update")
                        .sessionAttr("userId", 1)
                        .param("returnTo", "subproject")
                        .param("title", "New name")
                        .param("startDate", "2026-12-05")
                        .param("endDate", "2026-12-20"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/projects/5/subprojects/7"))
                .andExpect(flash().attribute("error", "A task in the subproject would start outside the new dates."));
    }

    //----deleteSubProject----

    /**
     * Deleting calls the service and sends a success message to the project page.
     *
     * @throws Exception if the request fails
     */
    @Test
    void deleteSubProject_valid_redirectsWithSuccessMessage() throws Exception {
        mockMvc.perform(post("/projects/5/subprojects/7/delete")
                        .sessionAttr("userId", 1))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/projects/5"))
                .andExpect(flash().attribute("successMessage", "The subproject is deleted."));

        verify(subProjectService).deleteSubProject(7, 1);
    }

    /**
     * When the service rejects the delete, the user gets the error message and no success message.
     *
     * @throws Exception if the request fails
     */
    @Test
    void deleteSubProject_serviceThrows_redirectedWithError() throws Exception {
        doThrow(new IllegalArgumentException("The subproject does not exist."))
                .when(subProjectService).deleteSubProject(7, 1);

        mockMvc.perform(post("/projects/5/subprojects/7/delete")
                        .sessionAttr("userId", 1))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/projects/5"))
                .andExpect(flash().attribute("error", "The subproject does not exist."))
                .andExpect(flash().attributeCount(1));
    }

    //----showSubProject----

    /**
     * An existing subproject and its tasks are added to the model and shown on the subproject page.
     *
     * @throws Exception if the request cannot be performed
     */
    @Test
    void showSubproject_existingSubproject_returnsSubprojectView() throws Exception{

        SubProject subProject = new SubProject();
        subProject.setId(7);
        subProject.setProjectId(10);

        Task task = new Task();
        task.setId(5);
        task.setProjectId(10);
        task.setSubprojectId(7);

        List<Task> tasks = List.of(task);

        when(subProjectService.getSubprojectById(7, 1))
                .thenReturn(subProject);
        when(taskService.getTasksForSubproject(7, 1))
                .thenReturn(tasks);
        when(taskService.calculateRequiredDailyHoursForTask(task, 1))
                .thenReturn(3.0);
        when(subProjectService.getTotalTimeEstimate(7, 1))
                .thenReturn(12.0);

        mockMvc.perform(get("/projects/10/subprojects/7")
                        .sessionAttr("userId", 1))
                .andExpect(status().isOk())
                .andExpect(view().name("subproject"))
                .andExpect(model().attribute("subproject", subProject))
                .andExpect(model().attribute("tasks", tasks))
                .andExpect(model().attribute("subProjectTotalTimeEstimate", 12.0)
                );
    }
}