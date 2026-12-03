package dk.smartprojectplanner.controller;

import dk.smartprojectplanner.model.Associate;
import dk.smartprojectplanner.service.AssociateService;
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

@Controller
public class AssociateController {

    private final AssociateService associateService;

    /**
     * Creates the controller
     * @param associateService the service used to CRUD associates
     */
    public AssociateController(AssociateService associateService) {
        this.associateService = associateService;
    }

    /**
     * Private helping method to check if the user is logged in by looking for the userId attribute in the session
     * @param session the session holding the id of the logged in project manager
     * @return true if a user is logged in, false otherwise.
     */
    private boolean isLoggedIn(HttpSession session) {
        return session.getAttribute("userId") != null;
    }

    @GetMapping("/associates")
    public String showAssociates(HttpSession session, Model model) {
        if (!isLoggedIn(session)) {
            return "redirect:/login";

        }

        List<Associate> associates;
        try {
            associates = associateService.getAllAssociates();
        } catch (IllegalArgumentException exception) {
            associates = new ArrayList<>();
            model.addAttribute("errorMessage", exception.getMessage());
        }

        model.addAttribute("associates", associates);
        return "associates";
    }

    @GetMapping("/associates/create")
    public String showCreateForm(HttpSession session, Model model) {
        if (!isLoggedIn(session)) {
            return "redirect:/login";
        }

        model.addAttribute("associate", new Associate());
        return "create-associate";

    }

    @PostMapping("/associates/create")
    public String createAssociate(@ModelAttribute Associate associate, HttpSession session, RedirectAttributes redirectAttributes, Model model) {
        if (!isLoggedIn(session)) {
            return "redirect:/login";
        }

        try {
            associateService.createAssociate(associate);
            redirectAttributes.addFlashAttribute("successMessage", "Associate is now created!");
            return "redirect:/associates";
        } catch (IllegalArgumentException exception) {
            model.addAttribute("errorMessage", exception.getMessage());
            return "create-associate";
        }
    }

    @GetMapping("/associates/{id}")
    public String showAssociate(@PathVariable int id, HttpSession session, Model model, RedirectAttributes redirectAttributes) {
        if (!isLoggedIn(session)) {
            return "redirect:/login";
        }

        try {
            model.addAttribute("associate", associateService.getAssociateById(id));
            return "associate-details";
        } catch (IllegalArgumentException exception) {
            redirectAttributes.addFlashAttribute("errorMessage", exception.getMessage());
            return "redirect:/associates";
        }
    }

    @GetMapping("/associates/{id}/edit")
    public String showEditForm(@PathVariable int id, HttpSession session, Model model, RedirectAttributes redirectAttributes) {
        if (!isLoggedIn(session)) {
            return "redirect:/login";
        }

        try {
            model.addAttribute("associate", associateService.getAssociateById(id));
            return "edit-associate";
        }catch (IllegalArgumentException exception) {
            redirectAttributes.addFlashAttribute("errorMessage", exception.getMessage());
            return "redirect:/associates";
        }
    }

    @PostMapping("/associates/{id}/edit")
    public String updateAssociate(@PathVariable int id, @ModelAttribute Associate associate, HttpSession session, Model model, RedirectAttributes redirectAttributes) {
        if (!isLoggedIn(session)) {
            return "redirect:/login";
        }

        try {
            associate.setId(id);
            associateService.updateAssociate(associate);
            redirectAttributes.addFlashAttribute("successMessage", "Associate is now updated!");
            return "redirect:/associates";

        } catch (IllegalArgumentException exception) {
            model.addAttribute("errorMessage", exception.getMessage());
            return "edit-associate";
        }
    }

        @PostMapping("/associates/{id}/delete")
        public String deleteAssociate(@PathVariable int id, HttpSession session, RedirectAttributes redirectAttributes) {
            if (!isLoggedIn(session)) {
                return "redirect:/login";
            }

            try {
                associateService.deleteAssociate(id);
                redirectAttributes.addFlashAttribute("successMessage", "Associate is now deleted!");
            } catch (IllegalArgumentException exception) {
                redirectAttributes.addFlashAttribute("errorMessage", exception.getMessage());
            }
            return "redirect:/associates";
        }
    }
