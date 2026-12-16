package dk.smartprojectplanner.controller;

import dk.smartprojectplanner.model.ProjectManager;
import dk.smartprojectplanner.service.ProjectManagerService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 *  Handles incoming HTTP requests from client and sends back HTTP response.
 */
@Controller
public class ProjectManagerController {

    private final ProjectManagerService projectManagerService;

    /**
     * Creates the controller.
     *
     * @param projectManagerService the service used to handle project manager logic
     */
    public ProjectManagerController(ProjectManagerService projectManagerService) {
        this.projectManagerService = projectManagerService;
    }

    /**
     * Shows the register form.
     *
     * @param model the model used to pass an empty ProjectManager to the form
     * @return      the name of the sign-up template ("sign-up")
     */
    @GetMapping("/registerForm")
    public String showRegisterForm(Model model) {
        model.addAttribute("projectManager", new ProjectManager());
        return "sign-up";
    }

    /**
     * Receives http request from HTML form and sends the info the user filled out to the service class.
     *
     * @param projectManager stores the info from HTML form in a java object
     * @param redirectAttributes used to show success message across multiple HTTP requests
     * @param model used as a container that sends error data from controller to HTML page
     * @return redirects user to login HTML page, so the user accidentally does not fill out the same info
     * in the form twice
     */
    @PostMapping("/register")
    public String register(@ModelAttribute ProjectManager projectManager,
                           RedirectAttributes redirectAttributes,
                           Model model) {
        try {
            projectManagerService.register(projectManager);
            redirectAttributes.addFlashAttribute("successMessage", "Your account is now created.");
            return "redirect:/login";
        } catch(IllegalArgumentException e) {
            model.addAttribute("error", e.getMessage());
            return "sign-up";
        }
    }

    /**
     * Shows the login form.
     *
     * @return the name of the login view
     */
    @GetMapping("/login")
    public String showLoginForm(){
        return "login";
    }

    /**
     *Authenticates a project manager and stores their ID in the session.
     *
     * @param email the email submitted through the login form
     * @param password the password submitted through the login form
     * @param session the session used to keep the project manager logged in
     * @param redirectAttributes the attributes available after a redirect
     * @return a redirect to the dashboard on success or login page on failure
     */
    @PostMapping("/login")
    public String login(
            @RequestParam String email,
            @RequestParam String password,
            HttpSession session,
            RedirectAttributes redirectAttributes) {
        try {
            ProjectManager projectManager =
                    projectManagerService.login(email, password);

            session.setAttribute("userId", projectManager.getId());

            return "redirect:/dashboard";
        } catch (IllegalArgumentException exception) {
            redirectAttributes.addFlashAttribute(
                    "errorMessage", exception.getMessage()
            );
            return "redirect:/login";
        }
    }

    /**
     * Logs out the project manager and ends the current session.
     *
     * @param session the current user's session
     * @param redirectAttributes attributes available after the redirect
     * @return a redirect to the login page
     */
    @PostMapping("/logout")
    public String logout(
            HttpSession session,
            RedirectAttributes redirectAttributes) {
        session.invalidate();

        redirectAttributes.addFlashAttribute(
                "successMessage", "You have been logged out"
        );
        return "redirect:/login";
    }
}