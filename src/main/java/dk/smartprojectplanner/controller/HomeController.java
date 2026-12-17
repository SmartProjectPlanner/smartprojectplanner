package dk.smartprojectplanner.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * Controller handling requests to the root of the application.
 */
@Controller
public class HomeController {

    /**
     * Shows the home page.
     *
     * @return returns HTML ("index")
     */
    @GetMapping("/")
    public String showHomePage(){
        return"index";
    }
}
