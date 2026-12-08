package dk.smartprojectplanner.controller;

import dk.smartprojectplanner.model.SubProject;
import dk.smartprojectplanner.service.SubProjectService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Handles the endpoints for subprojects.
 * All endpoints redirect back to the page of the project the subprojects belongs to.
 */
@Controller
public class SubProjectController {

    private final SubProjectService subProjectService;


    /**
     * Creates the controller
     *
     * @param subProjectService the service used to create subprojects
     */
    public SubProjectController(SubProjectService subProjectService) {
        this.subProjectService = subProjectService;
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
     * @param session               the session holding the id of the logged in project manager
     * @param redirectAttributes    used to send an error message to the project page
     * @return                      a redirect to the project page
     */
    @PostMapping("/projects/{projectId}/subprojects/{subProjectId}/update")
    public String updateSubProject(@PathVariable int projectId,
                                   @PathVariable int subProjectId,
                                   @ModelAttribute SubProject subProject,
                                   BindingResult bindingResult,
                                   HttpSession session,
                                   RedirectAttributes redirectAttributes) {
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
        return "redirect:/projects/" + projectId;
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
}
