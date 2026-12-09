package dk.smartprojectplanner.controller;

import dk.smartprojectplanner.model.SubTask;
import dk.smartprojectplanner.service.SubTaskService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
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
    private SubTaskService subTaskService;

    /**
     * Constructor for initializing the objects start values
     *
     * @param subTaskService the object spring injects
     */
    public SubTaskController(SubTaskService subTaskService) {
        this.subTaskService = subTaskService;
    }

    @PostMapping("/projects/{projectId}/tasks/{taskId}")
    public String createSubTask(@ModelAttribute SubTask subTask, Model model) {
        try{
            subTaskService.save(subTask);
            return "task";
        } catch (IllegalArgumentException e) {
            model.addAttribute("error", e.getMessage());
            return "task" ;
        }
    }

}
