package dk.smartprojectplanner.controller;

import dk.smartprojectplanner.exceptions.NoAssociatesOnProjectException;
import dk.smartprojectplanner.model.Associate;
import dk.smartprojectplanner.model.Project;
import dk.smartprojectplanner.model.Task;
import dk.smartprojectplanner.model.TaskAssignment;
import dk.smartprojectplanner.service.AssociateService;
import dk.smartprojectplanner.service.ProjectService;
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
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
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

    @MockitoBean
    private TaskService taskService;

    @MockitoBean
    private SubProjectService subProjectService;

    @MockitoBean
    private AssociateService associateService;

    //----testData---

    /**
     * Builds an associate with the given id.
     */
    private Associate associate(int id) {
        Associate associate = new Associate();
        associate.setId(id);
        associate.setName("Tester " + id);
        associate.setEmail("t" + id + "@spp.dk");
        associate.setWorkingHoursPerDay(8.0);
        return associate;
    }

    //----showCreateForm----

    /**
     * GET /projects/create shows the create project form with an empty project in the model.
     *
     * @throws Exception if the request fails
     */
    @Test
    void showCreateForm_returnsCreateProjectViewWithEmptyProject() throws Exception {
        mockMvc.perform(get("/projects/create")
                        .sessionAttr("userId", 1))
                .andExpect(status().isOk())
                .andExpect(view().name("createproject"))
                .andExpect(model().attributeExists("project"));
    }

    //----createProject----

    /**
     * POST with valid input saves the project and redirects to the dashboard.
     *
     * @throws Exception if the request fails
     */
    @Test
    void createProject_validInput_savesAndRedirectsToDashboard() throws Exception {
        mockMvc.perform(post("/projects/create")
                        .sessionAttr("userId", 1)
                        .param("title", "My Project")
                        .param("description", "A Description")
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
        doThrow(new IllegalArgumentException("Title must be filled out."))
                .when(projectService).createProject(any(Project.class));

        mockMvc.perform(post("/projects/create")
                        .sessionAttr("userId", 1)
                        .param("title", "")
                        .param("startDate", "2026-12-05")
                        .param("deadline", "2026-12-31"))
                .andExpect(status().isOk())
                .andExpect(view().name("createproject"))
                .andExpect(model().attribute("error", "Title must be filled out."));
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
                        .param("title", "My Project")
                        .param("startDate", "2026-12-05")
                        .param("deadline", "2026-12-31"))
                .andExpect(redirectedUrl("/dashboard"));

        ArgumentCaptor<Project> captor = ArgumentCaptor.forClass(Project.class);
        verify(projectService).createProject(captor.capture());
        assertEquals(5, captor.getValue().getProjectManagerId());
    }

    //----showDashboard----

    /**
     * GET /dashboard shows the dashboard with the projects of the logged in project manager.
     *
     * @throws Exception if the request fails
     */
    @Test
    void showDashboard_returnsDashboardViewWithProjects() throws Exception {
        when(projectService.getProjectsForManager(1)).thenReturn(List.of(new Project()));

        mockMvc.perform(get("/dashboard").sessionAttr("userId", 1))
                .andExpect(status().isOk())
                .andExpect(view().name("dashboard"))
                .andExpect(model().attributeExists("projects"));
    }

    //----showProjects----

    /**
     * Tests that the project list view is displayed with projects
     * belonging to the logged in project manager,
     *
     * @throws Exception if the request fails
     */
    @Test
    void showProjects_existingProjects_returnsProjectsViewWithProjects() throws Exception {
        when(projectService.getProjectsForManager(1)).thenReturn(List.of(new Project()));

        mockMvc.perform(get("/projects").sessionAttr("userId", 1))
                .andExpect(status().isOk())
                .andExpect(view().name("projects"))
                .andExpect(model().attributeExists("projects"));

        // getProjectsForManager() takes a integer so that is what to be captured
        ArgumentCaptor<Integer> captor = ArgumentCaptor.forClass(Integer.class);
        verify(projectService).getProjectsForManager(captor.capture());
    }

    //----showProject----

    /**
     * Tests that an existing project is displayed with the correct project model attribute.
     *
     * @throws Exception if the request fails
     */
    @Test
    void showProject_existingProject_returnsProjectView() throws Exception {
        Project project = new Project();

        Task task = new Task();
        task.setId(5);

        List<Task> tasks = List.of(task);

        when(projectService.getProjectById(10, 1)).thenReturn(project);

        when(taskService.getTasksForProject(10, 1)).thenReturn(tasks);

        when(taskService.calculateRequiredDailyHoursForTask(task, 1)).thenReturn(6.0);

        when(subProjectService.getSubProjectsForProject(10, 1)).thenReturn(List.of());

        when(projectService.getTotalTimeEstimate(10, 1)).thenReturn(20.5);

        mockMvc.perform(get("/projects/10")
                        .sessionAttr("userId", 1))
                .andExpect(status().isOk())
                .andExpect(view().name("project"))
                .andExpect(model().attribute("project", project))
                .andExpect(model().attribute("tasks", tasks))
                .andExpect(model().attribute("subprojects", List.of()))
                .andExpect(model().attribute("projectTotalTimeEstimate", 20.5));

        assertThat(task.getRequiredDailyHours()).isEqualTo(6.0);

        verify(projectService).getProjectById(10, 1);
        verify(taskService).getTasksForProject(10, 1);
        verify(taskService).calculateRequiredDailyHoursForTask(task, 1);
        verify(projectService).getTotalTimeEstimate(10, 1);
    }

    /**
     * Tets that requesting an unknown project redirects to the dashboard with an error message.
     *
     * @throws Exception if the request fails
     */
    @Test
    void showProject_unkownProject_redirectsWithErrorMessage() throws Exception {
        when(projectService.getProjectById(10, 1))
                .thenThrow(new IllegalArgumentException(
                        "The project was not found."
                ));

        mockMvc.perform(get("/projects/10")
                        .sessionAttr("userId", 1))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/dashboard"))
                .andExpect(flash().attribute("error", "The project was not found."));

        verify(projectService).getProjectById(10, 1);
    }

    /**
     * GET /projects/{projectId} shows the project page with the project and its tasks.
     *
     * @throws Exception if the request fails
     */
    @Test
    void showProject_ownProject_returnsProjectViewWithProjectAndTask() throws Exception {
        when(projectService.getProjectById(5, 1)).thenReturn(new Project());
        when(taskService.getTasksForProject(5, 1)).thenReturn(List.of(new Task()));

        mockMvc.perform(get("/projects/5").sessionAttr("userId", 1))
                .andExpect(status().isOk())
                .andExpect(view().name("project"))
                .andExpect(model().attributeExists("project"))
                .andExpect(model().attributeExists("tasks"));
    }

    /**
     * GET /projects/{projectId} puts the project's associates, all associates and the ids
     * of the already assigned associates in the model.
     *
     * @throws Exception if the request fails
     */
    @Test
    void showProject_ownProject_addsAssociateListsToModel() throws Exception {
        Associate assigned = associate(3);
        Associate notAssigned = associate(4);

        when(projectService.getProjectById(5, 1)).thenReturn(new Project());
        when(projectService.getAssociates(5, 1)).thenReturn(List.of(assigned));
        when(associateService.getAllAssociates()).thenReturn(List.of(assigned, notAssigned));

        mockMvc.perform(get("/projects/5").sessionAttr("userId", 1))
                .andExpect(status().isOk())
                .andExpect(view().name("project"))
                .andExpect(model().attribute("projectAssociates", List.of(assigned)))
                .andExpect(model().attribute("allAssociates", List.of(assigned, notAssigned)))
                .andExpect(model().attribute("assignedIds", List.of(3)));
    }

    /**
     * A project without associates still shows the project page, with empty lists.
     *
     * @throws Exception if the request fails
     */
    @Test
    void showProject_noAssociatesOnProject_stillShowsProjectWithEmptyLists() throws Exception {
        when(projectService.getProjectById(5, 1)).thenReturn(new Project());
        when(projectService.getAssociates(5, 1))
                .thenThrow(new NoAssociatesOnProjectException("There are not yet any associates assigned to this project."));

        mockMvc.perform(get("/projects/5").sessionAttr("userId", 1))
                .andExpect(status().isOk())
                .andExpect(view().name("project"))
                .andExpect(model().attribute("projectAssociates", List.of()))
                .andExpect(model().attribute("assignedIds", List.of()));
    }

    /**
     * If no associates exist at all, the project page still opens with an empty dropdown list.
     *
     * @throws Exception if the request fails
     */
    @Test
    void showProject_noAssociatesExist_stillShowsProjectWithEmptyAllAssociates() throws Exception {
        when(projectService.getProjectById(5, 1)).thenReturn(new Project());
        when(associateService.getAllAssociates())
                .thenThrow(new IllegalArgumentException("The list is empty."));

        mockMvc.perform(get("/projects/5").sessionAttr("userId", 1))
                .andExpect(status().isOk())
                .andExpect(view().name("project"))
                .andExpect(model().attribute("allAssociates", List.of()));
    }

    /**
     * GET /projects/{projectId} puts the assignments of each task, and the ids of the assigned associates,
     * in the model, so the page can show them and gray out associates already on a task.
     *
     * @throws Exception if the request fails
     */
    @Test
    void showProject_addsTaskAssignmentsAndAssignedIdsToModel() throws Exception {
        Task task = new Task();
        task.setId(20);
        Associate associate = new Associate(5, "Tester Torsten", "TT@spp.dk", 8.0);
        TaskAssignment assignment = new TaskAssignment(associate, 4.0);

        when(projectService.getProjectById(5, 1)).thenReturn(new Project());
        when(taskService.getTasksForProject(5, 1)).thenReturn(List.of(task));
        when(taskService.getAssignmentsForTask(20, 1)).thenReturn(List.of(assignment));

        mockMvc.perform(get("/projects/5").sessionAttr("userId", 1))
                .andExpect(status().isOk())
                .andExpect(view().name("project"))
                .andExpect(model().attribute("taskAssignments", Map.of(20, List.of(assignment))))
                .andExpect(model().attribute("taskAssignedIds", Map.of(20, List.of(5))));
    }

    /**
     * A task without assignments gets empty lists, so the page still opens.
     *
     * @throws Exception if the request fails
     */
    @Test
    void showProject_taskWithoutAssignments_addsEmptyLists() throws Exception {
        Task task = new Task();
        task.setId(20);

        when(projectService.getProjectById(5, 1)).thenReturn(new Project());
        when(taskService.getTasksForProject(5, 1)).thenReturn(List.of(task));
        when(taskService.getAssignmentsForTask(20, 1)).thenReturn(List.of());

        mockMvc.perform(get("/projects/5").sessionAttr("userId", 1))
                .andExpect(status().isOk())
                .andExpect(model().attribute("taskAssignments", Map.of(20, List.of())))
                .andExpect(model().attribute("taskAssignedIds", Map.of(20, List.of())));
    }

    /**
     * Each task gets its own assignments in the maps, with the task id as key.
     *
     * @throws Exception if the request fails
     */
    @Test
    void showProject_twoTasks_eachTaskGetsItsOwnAssignments() throws Exception {
        Task first = new Task();
        first.setId(20);
        Task second = new Task();
        second.setId(21);
        TaskAssignment firstAssignment = new TaskAssignment(new Associate(5, "Tester Torsten", "TT@spp.dk", 8.0), 4.0);
        TaskAssignment secondAssignment = new TaskAssignment(new Associate(6, "Tester Trine", "TTrine@spp.dk", 8.0), 2.0);

        when(projectService.getProjectById(5, 1)).thenReturn(new Project());
        when(taskService.getTasksForProject(5, 1)).thenReturn(List.of(first, second));
        when(taskService.getAssignmentsForTask(20, 1)).thenReturn(List.of(firstAssignment));
        when(taskService.getAssignmentsForTask(21, 1)).thenReturn(List.of(secondAssignment));

        mockMvc.perform(get("/projects/5").sessionAttr("userId", 1))
                .andExpect(status().isOk())
                .andExpect(model().attribute("taskAssignments",
                        Map.of(20, List.of(firstAssignment), 21, List.of(secondAssignment))))
                .andExpect(model().attribute("taskAssignedIds", Map.of(20, List.of(5), 21, List.of(6))));
    }

    /**
     * If the assignments of a task cannot be read, the user is sent to the dashboard with an error message.
     *
     * @throws Exception if the request fails
     */
    @Test
    void showProject_assignmentsThrowException_redirectsToDashboardWithError() throws Exception {
        Task task = new Task();
        task.setId(20);

        when(projectService.getProjectById(5, 1)).thenReturn(new Project());
        when(taskService.getTasksForProject(5, 1)).thenReturn(List.of(task));
        when(taskService.getAssignmentsForTask(20, 1))
                .thenThrow(new IllegalArgumentException("The task does not exist."));

        mockMvc.perform(get("/projects/5").sessionAttr("userId", 1))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/dashboard"))
                .andExpect(flash().attribute("error", "The task does not exist."));
    }

    //----showEditForm----

    /**
     * Shows edit form for an existing project.
     *
     * @throws Exception if the project does not exist
     */
    @Test
    void showEditForm_existingProject_returnExistingProject() throws Exception {
        when(projectService.getProjectById(2, 2)).thenReturn(new Project());

        mockMvc.perform(get("/editForm/{id}", 2).sessionAttr("userId", 2))
                .andExpect(status().isOk())
                .andExpect(view().name("editProjectForm"))
                .andExpect(model().attributeExists("editProject"));

        verify(projectService).getProjectById(2, 2);
    }

    /**
     * Shows edit form for an existing project but redirects to projects because it does not exist.
     *
     * @throws Exception if the project does not exist
     */
    @Test
    void showEditForm_existingProject_redirectWithErrorMessage() throws Exception {

        when(projectService.getProjectById(2, 2)).thenThrow(new IllegalArgumentException("The project does not exist."));

        mockMvc.perform(get("/editForm/{id}", 2).sessionAttr("userId", 2))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/projects"))
                .andExpect(flash().attribute("error", "The project does not exist."));

        verify(projectService).getProjectById(2, 2);

    }

    //----updateProject----

    /**
     * Updates existing project and redirects to the same projects page.
     *
     * @throws Exception if input is wrong when updating project
     */
    @Test
    void updateProject_existingProject_redirectsToTheProject() throws Exception {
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

    //----deleteProject----

    /**
     * Tests that deleting an existing project redirects to the dashboard with a success message.
     *
     * @throws Exception if the request fails
     */
    @Test
    void deleteProject_existingProject_redirectsWithSuccessMessage()
            throws Exception {

        mockMvc.perform(post("/projects/10/delete")
                        .sessionAttr("userId", 1))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/dashboard"))
                .andExpect(flash().attribute("successMessage", "The project is deleted."));

        verify(projectService).delete(10, 1);
    }

    /**
     * Tests that deleting an unknown project redirects to the dashboard with an error message.
     *
     * @throws Exception if the request fails
     */
    @Test
    void deleteProject_unknownProject_redirectsWithErrorMessage()
            throws Exception {

        doThrow(new IllegalArgumentException("The project was not found."))
                .when(projectService).delete(10, 1);

        mockMvc.perform(post("/projects/10/delete")
                        .sessionAttr("userId", 1))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/dashboard"))
                .andExpect(flash().attribute("error", "The project was not found."));

        verify(projectService).delete(10, 1);
    }

    //----addAssociate----

    /**
     * POST /projects/{projectId}/associates assigns the associate and redirects with a success message.
     *
     * @throws Exception if the request fails
     */
    @Test
    void addAssociate_validInput_redirectsWithSuccessMessage() throws Exception {
        mockMvc.perform(post("/projects/5/associates")
                        .sessionAttr("userId", 1)
                        .param("associateId", "3"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/projects/5"))
                .andExpect(flash().attribute("successMessage", "Associate was added to the project."));

        verify(projectService).addAssociate(5, 3, 1);
    }

    /**
     * If the service rejects the request, the controller redirects with the error message.
     *
     * @throws Exception if the request fails
     */
    @Test
    void addAssociate_serviceThrows_redirectsWithErrorMessage() throws Exception {
        doThrow(new IllegalArgumentException("This associate is already assigned to this project"))
                .when(projectService).addAssociate(5, 3, 1);

        mockMvc.perform(post("/projects/5/associates")
                        .sessionAttr("userId", 1)
                        .param("associateId", "3"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/projects/5"))
                .andExpect(flash().attribute("error", "This associate is already assigned to this project"));
    }

    /**
     * A request without associateId is rejected and the service is never called.
     *
     * @throws Exception if the request fails
     */
    @Test
    void addAssociate_missingAssociateId_returnsBadRequest() throws Exception {
        mockMvc.perform(post("/projects/5/associates")
                        .sessionAttr("userId", 1))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(projectService);
    }

    //----removeAssociate----

    /**
     * POST /projects/{projectId}/associates/{associateId}/remove removes the associate and redirects.
     *
     * @throws Exception if the request fails
     */
    @Test
    void removeAssociate_validInput_redirectsWithSuccessMessage() throws Exception {
        mockMvc.perform(post("/projects/5/associates/3/remove")
                        .sessionAttr("userId", 1))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/projects/5"))
                .andExpect(flash().attribute("successMessage", "Associate was removed from the project."));

        verify(projectService).removeAssociate(5, 3, 1);
    }

    /**
     * If the service rejects the request, the controller redirects with the error message.
     *
     * @throws Exception if the request fails
     */
    @Test
    void removeAssociate_serviceThrows_redirectsWithErrorMessage() throws Exception {
        doThrow(new IllegalArgumentException("The associate is not assigned to this project"))
                .when(projectService).removeAssociate(5, 3, 1);

        mockMvc.perform(post("/projects/5/associates/3/remove")
                        .sessionAttr("userId", 1))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/projects/5"))
                .andExpect(flash().attribute("error", "The associate is not assigned to this project"));
    }
}