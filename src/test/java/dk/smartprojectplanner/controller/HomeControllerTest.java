package dk.smartprojectplanner.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

/**
 * Tests for HomeController.
 */
@WebMvcTest(HomeController.class)
class HomeControllerTest {

    //MockMvc laver "falske" HTTP-requests til controlleren sådan at vi kan køre tests uden at serveren skal startes op.
    @Autowired
    private MockMvc mockMvc;

    /**
     * Verifies that a GET request to "/" returns HTTP status 200 (OK)
     * and shows the "index" view.
     *
     * @throws Exception    if the request cannot be performed
     */
    @Test
    void showHomePage() throws Exception {
        mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(view().name("index"));
    }
}