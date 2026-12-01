package dk.smartprojectplanner.controller;

import dk.smartprojectplanner.model.Project;
import dk.smartprojectplanner.service.ProjectService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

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
     * @return      the name of the create project page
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
     * @param project   the project filled in by the user
     * @param session   the session holding the id of the logged in project manager
     * @param model     the model used by the page
     * @return          the dashboard if the project was saved, otherwise the create project page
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
     * @param session   the session holding the id of the logged in project manager
     * @param model     the model used by the page
     * @return          the name of the dashboard view
     */
    @GetMapping("/dashboard")
    public String showDashboard(HttpSession session, Model model) {
        int projectManagerId = (int) session.getAttribute("userId");
        model.addAttribute("projects", projectService.getProjectsForManager(projectManagerId));
        return "dashboard";
    }


    /**
     * Shows list of projects in the projects side. This method does the same as showDashboard but returns another html
     *
     * @param session the session of the logged in user
     * @param model object acts like container that sends data from controller to html page
     * @return the projects html side
     */
    @GetMapping("/projects")
    public String showProjects(HttpSession session, Model model) {
        int projectManagerId = (int) session.getAttribute("userId");
        model.addAttribute("projects", projectService.getProjectsForManager(projectManagerId));
        return "projects";
    }

}
