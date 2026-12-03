package dk.smartprojectplanner.controller;

import dk.smartprojectplanner.model.Associate;
import dk.smartprojectplanner.service.AssociateService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.ui.ExtendedModelMap;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@WebMvcTest(AssociateController.class)
class AssociateControllerTest {

    @MockitoBean
    private AssociateService associateService;

    @Autowired
    private AssociateController associateController;

    private MockHttpSession session;

    private ExtendedModelMap model;

    private RedirectAttributes redirectAttributes;


    @BeforeEach
    void setUp() {
        session = new MockHttpSession();
        model = new ExtendedModelMap();
        redirectAttributes = mock(RedirectAttributes.class);

        // Simulates a logged-in user
        session.setAttribute("userId", 1);
    }

    //Creates private helping method to create a valid associate
    private Associate validAssociate() {
        Associate associate = new Associate();
        associate.setName("Valid Valdemar");
        associate.setEmail("VV@spp.dk");
        associate.setWorkingHoursPerDay(8);
        return associate;
    }

    //Creates private helping method to create a valid associate
    private Associate validAssociate2() {
        Associate associate = new Associate();
        associate.setName("Tester Torsten");
        associate.setEmail("TT@spp.dk");
        associate.setWorkingHoursPerDay(8);
        return associate;
    }

    @Test
    void showAssociates_ReturnsAssociates_WhenProjectManager_IsLoggedIn() {

        //Creates a list of associates from private helping methods
        List<Associate> associates = List.of(validAssociate(), validAssociate2());

        //When service method getAllAssociates() is called, then return our created list
        when(associateService.getAllAssociates()).thenReturn(associates);

        //Calls controllers method showAssociates()
        String view = associateController.showAssociates(session, model);

        //Assert that the correct view is returned and that the model has our associate list
        assertThat(view).isEqualTo("associates");
        assertThat(model.getAttribute("associates")).isEqualTo(associates);

        //Verify's that service method getAllAssociates is called
        verify(associateService).getAllAssociates();
    }

    @Test
    void showAssociates_RedirectsToLogin_WhenProjectManager_IsNotLoggedIn() {

        //Mocks that the user is not logged in
        session.removeAttribute("userId");

        //Calls controllers method showAssociates()
        String view = associateController.showAssociates(session, model);

        //Assert that the correct view is returned
        assertThat(view).isEqualTo("redirect:/login");

        //Verify's that we do not call the service layer
        verifyNoInteractions(associateService);
    }

    @Test
    void showAssociates_ReturnsEmptyList_WhenServiceThrowsException() {

        //When service method getAllAssociates() is called, throw exception with errormessage
        when(associateService.getAllAssociates())
                .thenThrow(new IllegalArgumentException("The list is empty."));

        //Calls controller method showAssociates()
        String view = associateController.showAssociates(session, model);

        //Assert that the correct view is returned
        assertThat(view).isEqualTo("associates");

        //Assert that the value from associates is equal to an empty ArrayList
        assertThat(model.getAttribute("associates")).isEqualTo(new ArrayList<>());

        //Assert that the errormessage is as expected
        assertThat(model.getAttribute("errorMessage")).isEqualTo("The list is empty.");

        //Verify's that service method getAllAssociates() is called
        verify(associateService).getAllAssociates();
    }

    @Test
    void showCreateForm_ReturnsCreateForm_WhenUserIsLoggedIn() {

        //Calls controller method showCreateForm()
        String view = associateController.showCreateForm(session, model);

        //Asserts that we get the correct view
        assertThat(view).isEqualTo("create-associate");

        //Asserts that the controller has put an empty Associate object into the model so it can be used to bind the fields to it.
        assertThat(model.getAttribute("associate")).isInstanceOf(Associate.class);

        //Verify's that there is no interactions with the service layer
        verifyNoInteractions(associateService);
    }

    @Test
    void showCreateForm_RedirectsToLogin_WhenProjectManager_IsNotLoggedIn() {

        //Mocks that the user is logged out
        session.removeAttribute("userId");

        //Calls controller method showCreateForm()
        String view = associateController.showCreateForm(session, model);

        //Asserts that what we get redirected correctly
        assertThat(view).isEqualTo("redirect:/login");

        //Verify's that there is no interaction with the service layer
        verifyNoInteractions(associateService);
    }



    @Test
    void createAssociate_RedirectsToAssociates_WhenCreationIsSuccessful() {
        Associate associate = validAssociate();

        String view = associateController.createAssociate(
                associate, session, redirectAttributes, model
        );

        assertThat(view).isEqualTo("redirect:/associates");

        verify(associateService).createAssociate(associate);
        verify(redirectAttributes).addFlashAttribute(
                "successMessage", "Associate is now created!"
        );
    }

    @Test
    void showAssociate() {
    }

    @Test
    void showEditForm() {
    }

    @Test
    void updateAssociate() {
    }

    @Test
    void deleteAssociate() {
    }
}