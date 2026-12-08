package dk.smartprojectplanner.controller;

import dk.smartprojectplanner.service.SubTaskService;
import org.springframework.stereotype.Controller;

/**
 * Handles incoming HTTP requests and returns a response. Maps requests to different endpoints
 */
@Controller
public class SubTaskController {

    private SubTaskService subTaskService;

    public SubTaskController(SubTaskService subTaskService) {
        this.subTaskService = subTaskService;
    }


}
