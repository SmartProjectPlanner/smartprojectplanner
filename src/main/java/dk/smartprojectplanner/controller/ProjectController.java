package dk.smartprojectplanner.controller;

import dk.smartprojectplanner.exceptions.NoAssociatesOnProjectException;
import dk.smartprojectplanner.model.Associate;
import dk.smartprojectplanner.model.Project;
import dk.smartprojectplanner.service.AssociateService;
import dk.smartprojectplanner.service.ProjectService;
import dk.smartprojectplanner.service.TaskService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.ArrayList;
import java.util.List;

/**
 * Handles the pages and actions related to projects
 */
@Controller
public class ProjectController {

    private final ProjectService projectService;
    private final TaskService taskService;
    private final AssociateService associateService;

    /**
     * Creates the controller
     *
     * @param projectService    the service used to create projects
     * @param taskService       the service used to find the tasks of a project
     * @param associateService  the service used to find and assign the associates to a project
     */
    public ProjectController(ProjectService projectService, TaskService taskService, AssociateService associateService) {
        this.projectService = projectService;
        this.taskService = taskService;
        this.associateService = associateService;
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


    /**
     * Shows list of projects in the projects side. This method does the same as showDashboard but returns another html
     *
     * @param session the session of the logged in user
     * @param model   object acts like container that sends data from controller to html page
     * @return the projects html side
     */
    @GetMapping("/projects")
    public String showProjects(HttpSession session, Model model) {
        int projectManagerId = (int) session.getAttribute("userId");
        model.addAttribute("projects", projectService.getProjectsForManager(projectManagerId));
        return "projects";
    }

    /**
     * Deletes a project belonging to the logged in project manager
     *
     * @param projectId the id of the project to delete
     * @param session the session holding the logged in project managers id
     * @param redirectAttributes attributes for messages after redirecting
     * @return redirect to the dashboard
     */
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

    /**
     * Shows a project belonging to the logged in project manager.
     * The tasks of the project are added to the model.
     *
     * @param projectId the id of the project to show
     * @param session the session holding the logged in project managers id
     * @param model the model used by the page
     * @param redirectAttributes attributes used for messages after redirecting
     * @return the project page for the requested project
     * or a redirect to the dashboard if the project does not exist
     */
    @GetMapping("/projects/{projectId}")
    public String showProject(
            @PathVariable int projectId,
            HttpSession session,
            Model model,
            RedirectAttributes redirectAttributes) {
        int projectManagerId = (int) session.getAttribute("userId");
        try {
            Project project = projectService.getProjectById(projectId, projectManagerId);

            model.addAttribute("project", project);
            model.addAttribute("tasks", taskService.getTasksForProject(projectId, projectManagerId));

            List<Associate> projectAssociates;
            try {
                projectAssociates = projectService.getAssociates(projectId, projectManagerId);
            } catch (NoAssociatesOnProjectException e) {
                projectAssociates = new ArrayList<>();
            }
            model.addAttribute("projectAssociates", projectAssociates);

            List<Associate> allAssociates;
            try {
                allAssociates = associateService.getAllAssociates();
            } catch (IllegalArgumentException e) {
                allAssociates = new ArrayList<>();
            }
            model.addAttribute("allAssociates", allAssociates);

            return "project";
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "redirect:/dashboard";
        }
    }

    /**
     * Takes user to a edit form where they can fill out updated info about project
     *
     * @param id the id of the project to be updated
     * @param model The container that carries information about project from java controller to the thymeleaf html
     * @param redirectAttribute used when redirecting to pass data from one controller request to another controller request
     * @param session stores info about a user across multiple HTTP requests
     * @return if successful returns editProjectForm page, if failed redirects user to projects html page
     */
    @GetMapping("/editForm/{id}")
    public String showEditForm(@PathVariable int id, Model model, RedirectAttributes redirectAttribute, HttpSession session) {
        int projectManagerId = (int) session.getAttribute("userId");
        try {
            Project project = projectService.getProjectById(id, projectManagerId);
            model.addAttribute("editProject", project);
            return "editProjectForm";
        } catch(IllegalArgumentException e) {
            redirectAttribute.addFlashAttribute("error", e.getMessage());
            return "redirect:/projects";
        }

    }

    /**
     * Executes postmapping requests when user submits edit form and sends it to the service class
     *
     * @param project The object of newly edited project
     * @param session saves users info across multiple HTTP requests
     * @return redirects user back to their specific project page
     */
    @PostMapping("/editedProject")
    public String updateProject( @ModelAttribute Project project, HttpSession session, Model model) {
        int projectManagerId = (int) session.getAttribute("userId");
        try{
            projectService.updateProject(project, projectManagerId);
        } catch(IllegalArgumentException e) {
            model.addAttribute("error", e.getMessage());
            model.addAttribute("editProject", project);
            return "editProjectForm";
        }
        return "redirect:/projects/" + project.getId();
    }


}