package dk.smartprojectplanner.controller;

import dk.smartprojectplanner.exceptions.NoAssociatesOnProjectException;
import dk.smartprojectplanner.model.Associate;
import dk.smartprojectplanner.model.Project;
import dk.smartprojectplanner.model.TaskAssignment;
import dk.smartprojectplanner.service.AssociateService;
import dk.smartprojectplanner.model.Task;
import dk.smartprojectplanner.service.ProjectService;
import dk.smartprojectplanner.service.SubProjectService;
import dk.smartprojectplanner.service.TaskService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Handles the pages and actions related to projects.
 */
@Controller
public class ProjectController {

    private final ProjectService projectService;
    private final TaskService taskService;
    private final SubProjectService subProjectService;
    private final AssociateService associateService;

    /**
     * Creates the controller.
     *
     * @param projectService    the service used to create projects
     * @param taskService       the service used to find the tasks of a project
     * @param subProjectService the
     */
    public ProjectController(ProjectService projectService, TaskService taskService, SubProjectService subProjectService, AssociateService associateService) {
        this.projectService = projectService;
        this.taskService = taskService;
        this.subProjectService = subProjectService;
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
     * Shows the dashboard with the projects of the logged in project manager.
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
     * Shows list of projects in the projects side. This method does the same as showDashboard but returns another HTML.
     *
     * @param session the session of the logged-in user
     * @param model   object acts like container that sends data from controller to HTML page
     * @return the projects HTML page
     */
    @GetMapping("/projects")
    public String showProjects(HttpSession session, Model model) {
        int projectManagerId = (int) session.getAttribute("userId");
        model.addAttribute("projects", projectService.getProjectsForManager(projectManagerId));
        return "projects";
    }

    /**
     * Deletes a project belonging to the logged in project manager.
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
                    "successMessage", "The project is deleted."
            );
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/dashboard";
    }

    /**
     * Shows a project belonging to the logged in project manager.
     * The tasks of the project are added to the model.
     * The subprojects of the project are added to the model.
     * Each task is given its calculated required daily hours, expected end date
     * and planning status before being sent to the project page.
     * The projects total time estimate is calculated and added to the model.
     * The associates assigned to each task (with planned hours per day) are added to the model.
     * The total planned hours per day of each associate on the project is added to the model.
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
            project.setStatus(projectService.calculateStatus(projectId, projectManagerId));

            List<Task> tasks = taskService.getTasksForProject(projectId, projectManagerId);
//Calculate the required daily hours for each task before sending them to the view
            for(Task task : tasks){
                double requiredDailyHours = taskService.calculateRequiredDailyHoursForTask(task, projectManagerId);

                task.setRequiredDailyHours(requiredDailyHours);

                taskService.calculateTaskPlanningStatus(task, projectManagerId);
            }

            model.addAttribute("project", project);
            model.addAttribute("tasks", tasks);
            model.addAttribute("subprojects", subProjectService.getSubProjectsForProject(projectId, projectManagerId));
            model.addAttribute("projectTotalTimeEstimate", projectService.getTotalTimeEstimate(projectId, projectManagerId));
            List<Associate> projectAssociates;

            try {
                projectAssociates = projectService.getAssociates(projectId, projectManagerId
                );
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

            List<Integer> assignedIds = new ArrayList<>();
            //The total planned hours per day for each associate, with the associate id as key
            Map<Integer, Double> plannedHours = new HashMap<>();
            for (Associate projectAssociate : projectAssociates) {
                assignedIds.add(projectAssociate.getId());
                plannedHours.put(projectAssociate.getId(),
                        taskService.getTotalPlannedHoursPerDay(projectAssociate.getId()));
            }

            model.addAttribute("assignedIds", assignedIds);
            model.addAttribute("plannedHours", plannedHours);

            //Finds the associates and planned hours for each task, with the task id as key
            Map<Integer, List<TaskAssignment>> taskAssignments = new HashMap<>();
            //The ids of the associates on each task, used to grey out the associates already on a task
            Map<Integer, List<Integer>> taskAssignedIds = new HashMap<>();

            for (Task task : tasks) {
                List<TaskAssignment> assignments = taskService.getAssignmentsForTask(task.getId(), projectManagerId);
                List<Integer> associateIds = new ArrayList<>();

                for (TaskAssignment assignment : assignments) {
                    associateIds.add(assignment.getAssociate().getId());
                }
                taskAssignments.put(task.getId(), assignments);
                taskAssignedIds.put(task.getId(), associateIds);
            }
            model.addAttribute("taskAssignments", taskAssignments);
            model.addAttribute("taskAssignedIds", taskAssignedIds);

            return "project";
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "redirect:/dashboard";
        }
    }

    /**
     * Takes user to a edit form where they can fill out updated info about project.
     *
     * @param id the id of the project to be updated
     * @param model The container that carries information about project from java controller to the thymeleaf html
     * @param redirectAttribute used when redirecting to pass data from one controller request to another controller request
     * @param session stores info about a user across multiple HTTP requests
     * @return if successful returns editProjectForm page, if failed redirects user to projects HTML page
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
     * Executes POST mapping requests when user submits edit form and sends it to the service class.
     *
     * @param project The object of newly edited project
     * @param session saves users info across multiple HTTP requests
     * @param model the container that carries information about project from java controller to the thymeleaf HTML
     * @param redirectAttributes used when redirecting to pass flash attribute containing success message
     *                          from this request to projects/ + project.getId() controller request
     * @return redirects user back to their specific project page
     */
    @PostMapping("/editedProject")
    public String updateProject( @ModelAttribute Project project, HttpSession session, Model model, RedirectAttributes redirectAttributes) {
        int projectManagerId = (int) session.getAttribute("userId");
        try{
            projectService.updateProject(project, projectManagerId);
            redirectAttributes.addFlashAttribute("successMessage", "Project is now updated");
            return "redirect:/projects/" + project.getId();
        } catch(IllegalArgumentException e) {
            model.addAttribute("error", e.getMessage());
            model.addAttribute("editProject", project);
            return "editProjectForm";
        }
    }

    /**
     * Adds an associate to a project on behalf of the logged-in project manager.
     * If the service rejects the request, the error message is passed on to the view.
     *
     * @param projectId             the id of the project the associate is added to
     * @param associateId           the id of the associate to add
     * @param session               the session holding the id of the logged-in project manager
     * @param redirectAttributes    used to pass a success or error message to the redirect target
     * @return                      a redirect to the project page
     */
    @PostMapping("/projects/{projectId}/associates")
    public String addAssociate(@PathVariable int projectId,
                               @RequestParam int associateId,
                               HttpSession session,
                               RedirectAttributes redirectAttributes) {
        int projectManagerId = (int) session.getAttribute("userId");
        try {
            projectService.addAssociate(projectId, associateId, projectManagerId);
            redirectAttributes.addFlashAttribute("successMessage", "Associate was added to the project.");
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/projects/" + projectId;
    }

    /**
     * Removes an associate from a project on behalf of the logged-in project manager.
     * If the service rejects the request, the error message is passed on to the view.
     *
     * @param projectId             the if of the project the associate is removed from
     * @param associateId           the id of the associate to remove
     * @param session               the session holding the id of the logged-in project manager
     * @param redirectAttributes    used to pass a success or error message to the redirect target
     * @return                      a redirect to the project page
     */
    @PostMapping("/projects/{projectId}/associates/{associateId}/remove")
    public String removeAssociate(@PathVariable int projectId,
                                  @PathVariable int associateId,
                                  HttpSession session,
                                  RedirectAttributes redirectAttributes) {
        int projectManagerId = (int) session.getAttribute("userId");
        try {
            projectService.removeAssociate(projectId, associateId, projectManagerId);
            redirectAttributes.addFlashAttribute("successMessage", "Associate was removed from the project.");
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/projects/" + projectId;
    }

}