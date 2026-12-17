package dk.smartprojectplanner.controller;

import dk.smartprojectplanner.model.ProjectManager;
import dk.smartprojectplanner.service.ProjectManagerService;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.instanceOf;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Tests for ProjectManagerController.
 * The controller is loaded with WebMvcTest and ProjectManagerService is mocked,
 * so the tests only cover the behavior of the controller
 */
@WebMvcTest(ProjectManagerController.class)
    class ProjectManagerControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ProjectManagerService projectManagerService;

    //----LoginRedirects----

    /**
     * Verifies that a login with correct credentials redirects to the dashboard
     * and stores the id of the project manager in the session.
     *
     * @throws Exception if the request cannot be performed
     */
    @Test
        void loginRedirectsToDashboardAndStoresUserIdInSession() throws Exception{
            String email = "villa@denseje.dk";
            String password = "Test1234";

            ProjectManager projectManager = new ProjectManager(
                    1,
                    "Villa",
                    email,
                    "hashedPassword"
            );

            when(projectManagerService.login(email, password))
                    .thenReturn(projectManager);

            mockMvc.perform(post("/login")
                    .param("email", email)
                    .param("password", password))
                    .andExpect(status().is3xxRedirection())
                    .andExpect(redirectedUrl("/dashboard"))
                    .andExpect(request().sessionAttribute("userId", 1));
    }

    /**
     * Verifies that a login with incorrect credentials redirects back to the login page
     * with an error message.
     *
     * @throws Exception if the request cannot be performed
     */
    @Test
    void loginRedirectsToLoginPageWhenCredentialsAreIncorrect() throws Exception {
            String email = "villa@denseje.dk";
            String password = "noob1234";

            when(projectManagerService.login(email, password))
                    .thenThrow(
                            new IllegalArgumentException(
                                    "Invalid email or password"
                            )
                    );

            mockMvc.perform(post("/login")
                    .param("email", email)
                    .param("password", password))
                    .andExpect(status().is3xxRedirection())
                    .andExpect(redirectedUrl("/login"))
                    .andExpect(flash().attribute(
                            "errorMessage",
                            "Invalid email or password"
                    ));
    }

    //----showRegisterForm----

    /**
     * Verifies that the register form is shown with the "sign-up" view
     * and an empty ProjectManager in the model.
     *
     * @throws Exception if the request cannot be performed
     */
    @Test
    void showRegisterForm() throws Exception {

        mockMvc.perform(get("/registerForm"))
                .andExpect(status().isOk())
                .andExpect(view().name("sign-up"))
                .andExpect(model().attributeExists("projectManager"))
                .andExpect(model().attribute("projectManager", instanceOf(ProjectManager.class)));
    }

    //----register----

    /**
     * Verifies that registering with valid data redirects to the login page
     * and passes a project manager with the submitted name, email and password to the service.
     *
     * @throws Exception if the request cannot be performed
     */
    @Test
    void register_validAccount_redirectToLogin() throws Exception {

        mockMvc.perform(post("/register")
                        .param("name", "simon")
                        .param("email", "simon@gmail.com")
                        .param("password", "password"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));

        ArgumentCaptor<ProjectManager> captor = ArgumentCaptor.forClass(ProjectManager.class);
        verify(projectManagerService).register(captor.capture());

        ProjectManager saved = captor.getValue();
        assertEquals("simon", saved.getName());
        assertEquals("simon@gmail.com", saved.getEmail());
        assertEquals("password", saved.getPassword());
    }
}