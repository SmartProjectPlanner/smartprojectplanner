package dk.smartprojectplanner.controller;

import dk.smartprojectplanner.model.SubTask;
import dk.smartprojectplanner.service.SubTaskService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Handles incoming HTTP requests and returns a response. Maps requests to different endpoints
 */
@Controller
public class SubTaskController {

    /**
     *
     * The object spring creates and manages. Injects when needed
     */
    private final SubTaskService subTaskService;

    /**
     * Constructor for initializing the objects start values
     *
     * @param subTaskService the object spring injects
     */
    public SubTaskController(SubTaskService subTaskService) {
        this.subTaskService = subTaskService;
    }

    /**
     * Puts the submitted forms fields into a subtask object and calls the service class. if exception is caught an error message will be shown
     *
     * @param projectId id of the project, used to redirect to specific project
     * @param taskId id of the task, used to redirect to specific task
     * @param subTask used for putting submitted fields into to save a subtask
     * @param redirectAttributes used to display success message across multiple http request
     * @param session thh session of the logged ind project manager
     * @return redirects to the specific task
     */
    @PostMapping("/projects/{projectId}/tasks/{taskId}")
    public String createSubTask(@PathVariable int projectId,
                                @PathVariable int taskId,
                                @ModelAttribute SubTask subTask,
                                RedirectAttributes redirectAttributes,
                                HttpSession session) {

        int projectManagerId = (int) session.getAttribute("userId");

        try{
            subTaskService.save(subTask, projectId, projectManagerId);
            redirectAttributes.addFlashAttribute("successMessage", "Subtask has been created. ");
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/projects/" + projectId + "/tasks/" + taskId ;

    }

    /**
     * puts submitted forms fields into a subtask object and call the service class. If exception is caught and error message will be shown
     *
     * @param projectId id of the project, used to redirect to specific project
     * @param taskId id of the task, used to redirect to specific task, and in service method to check if task id matches task id of the old subtask
     * @param subtaskId id of the subtask, used in service method to get old subtask
     * @param subTask object which contains newly submitted fields
     * @param redirectAttributes used to show message across multiple http requests
     * @param session thh session of the logged ind project manager
     * @return redirects to specific task
     */
    @PostMapping("/projects/{projectId}/tasks/{taskId}/subtask/{subtaskId}/update")
    public String editSubTask(@PathVariable int projectId,
                              @PathVariable int taskId,
                              @PathVariable int subtaskId,
                              @ModelAttribute SubTask subTask,
                              RedirectAttributes redirectAttributes,
                              HttpSession session) {

        int projectManagerId = (int) session.getAttribute("userId");

        try{
            subTaskService.editSubTask(subTask, projectId, taskId, subtaskId, projectManagerId);
            redirectAttributes.addFlashAttribute("successMessage", "Subtask has been updated. ");
        } catch(IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }

        return "redirect:/projects/" + projectId + "/tasks/" + taskId;
    }

    /**
     * receives request if user wants to delete subtask. If exception is caught and error message will be shown
     *
     * @param projectId id of the project, used to redirect to specific project
     * @param taskId id of the task, used to redirect to specific task, and in service method to check if task id matches task id of the old subtask
     * @param subtaskId id of the subtask, used in service method to get old subtask
     * @param redirectAttributes used to show message across multiple http requests
     * @param session thh session of the logged ind project manager
     * @return redirects to specific task
     */
    @PostMapping("/projects/{projectId}/tasks/{taskId}/subtask/{subtaskId}/delete")
    public String deleteSubTask(@PathVariable int projectId,
                                @PathVariable int taskId,
                                @PathVariable int subtaskId,
                                RedirectAttributes redirectAttributes,
                                HttpSession session
                                ) {

        int projectManagerId = (int) session.getAttribute("userId");

        try{
            subTaskService.deleteSubTask(projectId, taskId, subtaskId, projectManagerId);
            redirectAttributes.addFlashAttribute("successMessage", "Subtask has been deleted. ");
        } catch(IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }

        return "redirect:/projects/" + projectId + "/tasks/" + taskId;
    }

}
