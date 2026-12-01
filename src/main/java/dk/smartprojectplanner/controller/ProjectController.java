package dk.smartprojectplanner.controller;

import dk.smartprojectplanner.model.Project;
import dk.smartprojectplanner.service.ProjectService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Handles the pages for creating a project
 */
@Controller
public class ProjectController {

    private final ProjectService projectService;

    /**
     * Creates the controller
     *
     * @param projectService the service used to create projects
     */
    public ProjectController(ProjectService projectService) {
        this.projectService = projectService;
    }

    /**
     * Shows the empty form for creating a project.
     *
     * @param model the model used by the page
     * @return the name of the create project page
     */
    @GetMapping("/projects/create")
    public String showCreateForm(Model model) {
        model.addAttribute("project", new Project());
        return "createproject";
    }

    /**
     * Creates a project from the form. If input is invalid, the user stays on
     * the form with an error message and keeps the values already typed.
     *
     * @param project the project filled in by the user
     * @param session the session holding the id of the logged in project manager
     * @param model   the model used by the page
     * @return the dashboard if the project was saved, otherwise the create project page
     */
    @PostMapping("/projects/create")
    public String createProject(@ModelAttribute Project project, HttpSession session, Model model) {
        project.setProjectManagerId((int) session.getAttribute("userId"));
        try {
            projectService.createProject(project);
        } catch (IllegalArgumentException e) {
            model.addAttribute("error", e.getMessage());
            return "createproject";
        }
        return "redirect:/dashboard";
    }

    /**
     * Shows the dashboard with the projects of the logged in project manager
     *
     * @param session the session holding the id of the logged in project manager
     * @param model   the model used by the page
     * @return the name of the dashboard view
     */
    @GetMapping("/dashboard")
    public String showDashboard(HttpSession session, Model model) {
        int projectManagerId = (int) session.getAttribute("userId");
        model.addAttribute("projects", projectService.getProjectsForManager(projectManagerId));
        return "dashboard";
    }

    @PostMapping("/projects/{projectId}/delete")
    public String deleteProject(
            @PathVariable int projectId,
            HttpSession session,
            RedirectAttributes redirectAttributes) {
        int projectManagerId = (int) session.getAttribute("userId");
        try {
            projectService.delete(projectId, projectManagerId);
            redirectAttributes.addFlashAttribute(
                    "successMessage", "Projektet er slettet."
            );
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/dashboard";
    }

    @GetMapping("/projects/{projectId}")
    public String showProject(
            @PathVariable int projectId,
            HttpSession session,
            Model model,
            RedirectAttributes redirectAttributes) {
        int projectManagerId = (int) session.getAttribute("userId");
        try {
            Project project = projectService.getProject(projectId, projectManagerId);

            model.addAttribute("project", project);
            return "project";
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "redirect:/dashboard";
        }
    }
}
