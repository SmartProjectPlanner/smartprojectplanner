package dk.smartprojectplanner.controller;

import dk.smartprojectplanner.model.Project;
import dk.smartprojectplanner.service.ProjectService;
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
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Web layer tests for ProjectController. The service is mocked.
 */
@WebMvcTest(ProjectController.class)
class ProjectControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ProjectService projectService;

    /**
     * GET /projects/create shows the create project form with an empty project in the model.
     *
     * @throws Exception if the request fails
     */
    @Test
    void showCreateForm_returnsCreateProjectViewWithEmptyProject() throws Exception {
        mockMvc.perform(get("/projects/create")
                .sessionAttr("userId",1))
                .andExpect(status().isOk())
                .andExpect(view().name("createproject"))
                .andExpect(model().attributeExists("project"));
    }

    /**
     * POST with valid input saves the project and redirects to the dashboard.
     *
     * @throws Exception if the request fails
     */
    @Test
    void createProject_validInput_savesAndRedirectsToDashboard() throws Exception {
        mockMvc.perform(post("/projects/create")
                .sessionAttr("userId",1)
                .param("title", "Mit projekt")
                .param("description", "En Beskrivelse")
                .param("startDate", "2026-12-05")
                .param("deadline", "2026-12-31"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/dashboard"));
    }

    /**
     * POST with invalid input keeps the user on the form and shows the error message.
     *
     * @throws Exception if the request fails
     */
    @Test
    void createProject_invalidInput_staysOnPageWithErrorMessage() throws Exception {
        doThrow(new IllegalArgumentException("Titel skal være udfyldt."))
                .when(projectService).createProject(any(Project.class));

        mockMvc.perform(post("/projects/create")
                .sessionAttr("userId",1)
                .param("title", "")
                .param("startDate", "2026-12-05")
                .param("deadline", "2026-12-31"))
                .andExpect(status().isOk())
                .andExpect(view().name("createproject"))
                .andExpect(model().attribute("error", "Titel skal være udfyldt."));
    }

    /**
     * POST stores the project with the id of the logged in project manager from the session.
     *
     * @throws Exception if the request fails
     */
    @Test
    void createProject_usesProjetManagerIdFromSession() throws Exception {
        mockMvc.perform(post("/projects/create")
                .sessionAttr("userId", 5)
                .param("title", "Mit Projekt")
                .param("startDate", "2026-12-05")
                .param("deadline", "2026-12-31"))
                .andExpect(redirectedUrl("/dashboard"));

        ArgumentCaptor<Project> captor = ArgumentCaptor.forClass(Project.class);
        verify(projectService).createProject(captor.capture());
        assertEquals(5, captor.getValue().getProjectManagerId());
    }

    /**
     * GET /dashboard shows the dashboard with the projects of the logged in project manager.
     *
     * @throws Exception
     */
    @Test
    void showDashboard_returnsDashboardViewWithProjects() throws Exception {
        when(projectService.getProjectsForManager(1)).thenReturn(List.of(new Project()));

        mockMvc.perform(get("/dashboard").sessionAttr("userId", 1))
                .andExpect(status().isOk())
                .andExpect(view().name("dashboard"))
                .andExpect(model().attributeExists("projects"));
    }

    @Test
    void showProjects_returnsProjectsViewWithProjects() throws Exception {
        when(projectService.getProjectsForManager(1)).thenReturn(List.of(new Project()));

        mockMvc.perform(get("/projects").sessionAttr("userId", 1))
                .andExpect(status().isOk())
                .andExpect(view().name("projects"))
                .andExpect(model().attributeExists("projects"));

        // getProjectsForManager() takes a integer so that is what to be captured
        ArgumentCaptor<Integer> captor = ArgumentCaptor.forClass(Integer.class);
        verify(projectService).getProjectsForManager(captor.capture());
    }

    @Test
    void showEditForm() throws Exception{
        when(projectService.getProjectById(2, 2)).thenReturn(new Project());

        mockMvc.perform(get("/editForm/{id}", 2).sessionAttr("userId", 2))
                .andExpect(status().isOk())
                .andExpect(view().name("editProjectForm"))
                .andExpect(model().attributeExists("editProject"));

         verify(projectService).getProjectById(2,2);
    }

    @Test
    void updateproject() throws Exception {
        mockMvc.perform(post("/editedProject")
                .sessionAttr("userId", 3)
                        .param("id", "1")
                .param("title", "Hello")
                .param("startDate", "2028-12-03")
                .param("deadline", "2029-05-11"))
                .andExpect(redirectedUrl("/projects/1"));

        ArgumentCaptor<Project> captor = ArgumentCaptor.forClass(Project.class);
        ArgumentCaptor<Integer> projectManagerId = ArgumentCaptor.forClass(Integer.class);
        verify(projectService).updateProject(captor.capture(), projectManagerId.capture());

        Project saved = captor.getValue();
        assertEquals(3, projectManagerId.getValue());
        assertEquals(1, saved.getId());
        assertEquals("Hello", saved.getTitle());
        assertEquals(LocalDate.parse("2028-12-03"), saved.getStartDate());
        assertEquals(LocalDate.parse("2029-05-11"), saved.getDeadline());
    }



}
