package dk.smartprojectplanner.controller;

import dk.smartprojectplanner.model.SubProject;
import dk.smartprojectplanner.model.Task;
import dk.smartprojectplanner.service.SubProjectService;
import dk.smartprojectplanner.service.TaskService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

/**
 * Handles the endpoints for subprojects.
 * All endpoints redirect back to the page of the project the subprojects belongs to.
 */
@Controller
public class SubProjectController {

    private final SubProjectService subProjectService;

    private final TaskService taskService;


    /**
     * Creates the controller.
     *
     * @param subProjectService the service used to create subprojects
     * @param taskService the service to retrieve and calculate task information
     */
    public SubProjectController(SubProjectService subProjectService, TaskService taskService) {
        this.subProjectService = subProjectService;
        this.taskService = taskService;
    }

    /**
     * Creates a subproject in the project from the pop-up form.
     * The project id comes from the URL and never the form.
     *
     * @param projectId             the id of the project the subproject is added to
     * @param subProject            the subproject filled in by the user
     * @param bindingResult         holds errors if a field could not be converted, fx an invalid date
     * @param session               the session holding the id of the logged in project manager
     * @param redirectAttributes    used to send an error message to the project page
     * @return                      a redirect to the project page
     */
    @PostMapping("/projects/{projectId}/subprojects")
    public String createSubProject(@PathVariable int projectId,
                                   @ModelAttribute SubProject subProject,
                                   BindingResult bindingResult,
                                   HttpSession session,
                                   RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            redirectAttributes.addFlashAttribute("error", "Check, that all fields are filled out correctly.");
            return "redirect:/projects/" + projectId;
        }
        subProject.setProjectId(projectId);
        try {
            subProjectService.createSubProject(subProject, (int) session.getAttribute("userId"));
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/projects/" + projectId;
    }

    /**
     * Updates a subproject from the edit form. The subproject id comes from the URL.
     * The service keeps the project of the stored subProject, so the project can't be changed.
     *
     * @param projectId             the id of the project, used for the redirect
     * @param subProjectId          the id of the subproject to update
     * @param subProject            the subproject with the new values
     * @param bindingResult         holds errors if a field could not be converted
     * @param returnTo              "subproject" if the user edited from the subproject page,
     *                              otherwise the project page is shown
     * @param session               the session holding the id of the logged in project manager
     * @param redirectAttributes    used to send an error message to the project page
     * @return                      a redirect to the project page
     */
    @PostMapping("/projects/{projectId}/subprojects/{subProjectId}/update")
    public String updateSubProject(@PathVariable int projectId,
                                   @PathVariable int subProjectId,
                                   @ModelAttribute SubProject subProject,
                                   BindingResult bindingResult,
                                   @RequestParam(required = false) String returnTo,
                                   HttpSession session,
                                   RedirectAttributes redirectAttributes) {
        // Hvis edit er lavet på subproject pagen, skal den gå tilbage til den side.
        // Ellers blive projects siden
        String redirect;
        if ("subproject".equals(returnTo)) {
            redirect = "redirect:/projects/" + projectId + "/subprojects/" + subProjectId;
        } else {
            redirect = "redirect:/projects/" + projectId;
        }

        if (bindingResult.hasErrors()) {
            redirectAttributes.addFlashAttribute("error", "Check, that all fields are filled out correctly.");
            return "redirect:/projects/" + projectId;
        }
        subProject.setId(subProjectId);
        try {
            subProjectService.updateSubProject(subProject, (int) session.getAttribute("userId"));
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return redirect;
    }


    /**
     * Deletes a subproject and the tasks in it.
     *
     * @param projectId             the id of the project, used for the redirect
     * @param subProjectId          the id of the subproject to delete
     * @param session               the session holding the id of the logged in project manager
     * @param redirectAttributes    used to send a message to the project page
     * @return                      a redirect to the project page
     */
    @PostMapping("/projects/{projectId}/subprojects/{subProjectId}/delete")
    public String deleteSubProject(@PathVariable int projectId,
                                   @PathVariable int subProjectId,
                                   HttpSession session,
                                   RedirectAttributes redirectAttributes) {
        try {
            subProjectService.deleteSubProject(subProjectId, (int) session.getAttribute("userId"));
            redirectAttributes.addFlashAttribute("successMessage", "The subproject is deleted.");
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/projects/" + projectId;
    }

    /**
     * Shows a subproject and the tasks belonging to it.
     *
     * @param projectId the id of the project containing the subproject
     * @param subProjectId the id of the subproject to show
     * @param session the session for the logged in project managers id
     * @param model the model used to send data to the page
     * @param redirectAttributes to send an error message after redirecting
     * @return the subproject page, or the project page if the request is invalid
     */
    @GetMapping("/projects/{projectId}/subprojects/{subProjectId}")
    public String showSubproject(
            @PathVariable int projectId,
            @PathVariable int subProjectId,
            HttpSession session,
            Model model,
            RedirectAttributes redirectAttributes){
        int projectManagerId = (int) session.getAttribute("userId");
        try{
            SubProject subproject = subProjectService.getSubprojectById(subProjectId, projectManagerId);

            if(subproject.getProjectId() != projectId){
                throw new IllegalArgumentException("The subproject does not belong to the project.");
            }

            List<Task> tasks = taskService.getTasksForSubproject(subProjectId, projectManagerId);

            for(Task task: tasks){
                double requiredDailyHours = taskService.calculateRequiredDailyHoursForTask(task, projectManagerId);

                task.setRequiredDailyHours(requiredDailyHours);
            }

            model.addAttribute("subproject", subproject);
            model.addAttribute("tasks", tasks);
            model.addAttribute("subProjectTotalTimeEstimate", subProjectService.getTotalTimeEstimate(subProjectId, projectManagerId));

            return "subproject";
        } catch(IllegalArgumentException e){
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "redirect:/projects/" + projectId;
        }
    }
}