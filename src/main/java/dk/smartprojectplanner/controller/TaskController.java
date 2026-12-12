package dk.smartprojectplanner.controller;

import dk.smartprojectplanner.model.Task;
import dk.smartprojectplanner.service.TaskService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Handles the endpoints for creating, updating and deleting tasks.
 * All endpoints redirect back to the page of the project the task belongs to.
 */
@Controller
public class TaskController {

    private final TaskService taskService;


    /**
     * Creates the controller
     *
     * @param taskService   the service used to create, update and delete tasks
     */
    public TaskController(TaskService taskService) {
        this.taskService = taskService;
    }

    /**
     * Creates a task in the project from the pop-up form.
     * The project id comes from the URL and never the form.
     *
     * @param projectId             the id of the project the task is added to
     * @param task                  the task filled in by the user
     * @param bindingResult         holds errors if a field could not be converted, fx a text in the time estimate
     * @param returnTo              "subproject" if the user edited from the subproject page,
     *                              otherwise the project page is shown
     * @param session               the session holding the id of the logged in project manager
     * @param redirectAttributes    used to send an error message to the project page
     * @return                      a redirect to the project page
     */
    @PostMapping("/projects/{projectId}/tasks")
    public String createTask(@PathVariable int projectId,
                             @ModelAttribute Task task,
                             BindingResult bindingResult,
                             @RequestParam(required = false) String returnTo,
                             HttpSession session,
                             RedirectAttributes redirectAttributes) {
        // BindingResult bruges hvis et felt ikke kan omsættes til sin type
        // (fx tomt tidsestimat eller ugyldig dato), så Spring lægger fejlen her
        // i stedet for at vise en 400-side, så vi kan sende brugeren tilbage med en besked
        if (bindingResult.hasErrors()) {
            redirectAttributes.addFlashAttribute("error", "Check, that all fields are filled out correctly.");
            return redirectAfterChange(projectId, returnTo, task.getSubprojectId());
        }
        task.setProjectId(projectId);
        try {
            taskService.createTask(task, (int) session.getAttribute("userId"));
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return redirectAfterChange(projectId, returnTo, task.getSubprojectId());
    }


    /**
     * Updates a task from the edit form. The task id comes from the URL.
     * The service keeps the project of the stored task, so the project can't be changed.
     *
     * @param projectId             the id of the project, used for the redirect
     * @param taskId                the id of the task to update
     * @param task                  the task with the new values
     * @param bindingResult         holds errors if a field could not be converted
     * @param returnTo              "subproject" if the user edited from the subproject page,
     *                              otherwise the project page is shown
     * @param session               the session holding the id of the logged in project manager
     * @param redirectAttributes    used to send an error message to the project page
     * @return                      a redirect to the project page
     */
    @PostMapping("/projects/{projectId}/tasks/{taskId}/update")
    public String updateTask(@PathVariable int projectId,
                             @PathVariable int taskId,
                             @ModelAttribute Task task,
                             BindingResult bindingResult,
                             @RequestParam(required = false) String returnTo,
                             HttpSession session,
                             RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            redirectAttributes.addFlashAttribute("error", "Check, that all fields are filled out correctly.");
            return redirectAfterChange(projectId, returnTo, task.getSubprojectId());
        }
        task.setId(taskId);
        try {
            taskService.updateTask(task, (int) session.getAttribute("userId"));
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return redirectAfterChange(projectId, returnTo, task.getSubprojectId());
    }

    /**
     * Deletes a task.
     *
     * @param projectId             the id of the project, used for the redirect
     * @param taskId                the id of the task to delete
     * @param session               the session holding the id of the logged in project manager
     * @param returnTo              "subproject" if the user edited from the subproject page,
     *                              otherwise the project page is shown
     * @param redirectAttributes    used to send an error message to the project page
     * @return                      a redirect to the project page
     */
    @PostMapping("/projects/{projectId}/tasks/{taskId}/delete")
    public String deleteTask(@PathVariable int projectId,
                             @PathVariable int taskId,
                             @RequestParam(required = false) String returnTo,
                             @RequestParam(required = false) Integer subprojectId,
                             HttpSession session,
                             RedirectAttributes redirectAttributes) {
        try {
            taskService.deleteTask(taskId, (int) session.getAttribute("userId"));
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return redirectAfterChange(projectId, returnTo, subprojectId);
    }

    /**
     * Decides where the user is sent after a task is changed.
     * If the change was made on the subproject page, the user goes back to that page.
     * Otherwise the user goes to the project page.
     *
     * @param projectId     the if of the project
     * @param returnTo      "subproject" if the change was made on the subproject page, otherwise null
     * @param subprojectId  the if of the subproject page to return to. May be null.
     * @return              a redirect to the subproject page or the project page
     */
    private String redirectAfterChange(int projectId, String returnTo, Integer subprojectId) {
        if ("subproject".equals(returnTo) && subprojectId != null) {
            return "redirect:/projects/" + projectId + "/subprojects/" + subprojectId;
        } else {
            return "redirect:/projects/" + projectId;
        }
    }
}
