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
     * @param session               the session holding the id of the logged in project manager
     * @param redirectAttributes    used to send an error message to the project page
     * @return                      a redirect to the project page
     */
    @PostMapping("/projects/{projectId}/tasks")
    public String createTask(@PathVariable int projectId,
                             @ModelAttribute Task task,
                             BindingResult bindingResult,
                             HttpSession session,
                             RedirectAttributes redirectAttributes) {
        // BindingResult bruges hvis et felt ikke kan omsættes til sin type
        // (fx tomt tidsestimat eller ugyldig dato), så Spring lægger fejlen her
        // i stedet for at vise en 400-side, så vi kan sende brugeren tilbage med en besked
        if (bindingResult.hasErrors()) {
            redirectAttributes.addFlashAttribute("error", "Tjek, at alle felter er udfyldt rigtigt.");
            return "redirect:/projects/" + projectId;
        }
        task.setProjectId(projectId);
        try {
            taskService.createTask(task, (int) session.getAttribute("userId"));
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/projects/" + projectId;
    }


    /**
     * Updates a task from the edit form. The task id comes from the URL.
     * The service keeps the project of the stored task, so the project can't be changed.
     *
     * @param projectId             the id of the project, used for the redirect
     * @param taskId                the id of the task to update
     * @param task                  the task with the new values
     * @param bindingResult         holds errors if a field could not be converted
     * @param session               the session holding the id of the logged in project manager
     * @param redirectAttributes    used to send an error message to the project page
     * @return                      a redirect to the project page
     */
    @PostMapping("/projects/{projectId}/tasks/{taskId}/update")
    public String updateTask(@PathVariable int projectId,
                             @PathVariable int taskId,
                             @ModelAttribute Task task,
                             BindingResult bindingResult,
                             HttpSession session,
                             RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            redirectAttributes.addFlashAttribute("error", "Tjek, at alle felter er udfyldt rigtigt.");
            return "redirect:/projects/" + projectId;
        }
        task.setId(taskId);
        try {
            taskService.updateTask(task, (int) session.getAttribute("userId"));
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/projects/" + projectId;
    }

    /**
     * Deletes a task.
     *
     * @param projectId             the id of the project, used for the redirect
     * @param taskId                the id of the task to delete
     * @param session               the session holding the id of the logged in project manager
     * @param redirectAttributes    used to send an error message to the project page
     * @return                      a redirect to the project page
     */
    @PostMapping("/projects/{projectId}/tasks/{taskId}/delete")
    public String deleteTask(@PathVariable int projectId,
                             @PathVariable int taskId,
                             HttpSession session,
                             RedirectAttributes redirectAttributes) {
        try {
            taskService.deleteTask(taskId, (int) session.getAttribute("userId"));
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/projects/" + projectId;
    }
    /**
     * Assigns an associate to a task with planned hours per day.
     * If the service rejects the plan, for example because of the associate's capacity,
     * the error message is shown on the project page.
     *
     * @param projectId id of the project, used to redirect back to its page
     * @param taskId id of the task
     * @param associateId id of the associate chosen in the form
     * @param plannedHoursPerDay planned hours per day entered in the form
     * @param session the session with the logged in project manager
     * @param redirectAttributes carries the success or error message to the next page
     * @return redirect to the project page
     */
    @PostMapping("/projects/{projectId}/tasks/{taskId}/associates")
    public String assignAssociate(@PathVariable int projectId,
                                  @PathVariable int taskId,
                                  @RequestParam int associateId,
                                  @RequestParam double plannedHoursPerDay,
                                  HttpSession session,
                                  RedirectAttributes redirectAttributes) {
        try {
            taskService.assignAssociate(taskId, associateId, plannedHoursPerDay, (int) session.getAttribute("userId"));
            redirectAttributes.addFlashAttribute("successMessage", "Associate was assigned to the task.");
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/projects/" + projectId;
    }

    /**
     * Changes the planned hours per day for an associate on a task.
     *
     * @param projectId id of the project, used to redirect back to its page
     * @param taskId id of the task
     * @param associateId id of the associate
     * @param plannedHoursPerDay the new planned hours per day
     * @param session the session with the logged in project manager
     * @param redirectAttributes carries the success or error message to the next page
     * @return redirect to the project page
     */
    @PostMapping("/projects/{projectId}/tasks/{taskId}/associates/{associateId}/update")
    public String updatePlannedHours(@PathVariable int projectId,
                                     @PathVariable int taskId,
                                     @PathVariable int associateId,
                                     @RequestParam double plannedHoursPerDay,
                                     HttpSession session,
                                     RedirectAttributes redirectAttributes) {
        try {
            taskService.updatePlannedHours(taskId, associateId, plannedHoursPerDay, (int) session.getAttribute("userId"));
            redirectAttributes.addFlashAttribute("successMessage", "Planned hours were updated.");
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/projects/" + projectId;
    }

    /**
     * Removes an associate from a task.
     *
     * @param projectId          id of the project, used to redirect back to its page
     * @param taskId             id of the task
     * @param associateId        id of the associate
     * @param session            the session with the logged in project manager
     * @param redirectAttributes carries the success or error message to the next page
     * @return redirect to the project page
     */
    @PostMapping("/projects/{projectId}/tasks/{taskId}/associates/{associateId}/remove")
    public String unassignAssociate(@PathVariable int projectId,
                                    @PathVariable int taskId,
                                    @PathVariable int associateId,
                                    HttpSession session,
                                    RedirectAttributes redirectAttributes) {
        try {
            taskService.unassignAssociate(taskId, associateId, (int) session.getAttribute("userId"));
            redirectAttributes.addFlashAttribute("successMessage", "Associate was removed from the task.");
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/projects/" + projectId;
    }
}
