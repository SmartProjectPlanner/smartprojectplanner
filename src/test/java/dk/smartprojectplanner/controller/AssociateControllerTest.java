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

/**
 * Tests for AssociateController.
 * The controller is loaded with WebMvcTest and AssociateService is mocked,
 * so the tests only cover the behavior of the controller.
 */
@WebMvcTest(AssociateController.class)
class AssociateControllerTest {

    @MockitoBean
    private AssociateService associateService;

    @Autowired
    private AssociateController associateController;

    private MockHttpSession session;
    private ExtendedModelMap model;
    private RedirectAttributes redirectAttributes;

    /**
     * Creates a fresh session, model and mocked redirect attributes before each test.
     * The session starts with a logged-in user with id 1.
     */
    @BeforeEach
    void setUp() {
        session = new MockHttpSession();
        model = new ExtendedModelMap();
        redirectAttributes = mock(RedirectAttributes.class);

        // Simulates a logged-in user
        session.setAttribute("userId", 1);
    }

    //----testData----

    /**
     * Creates a valid associate to use as test data.
     *
     * @return  an associate with a name, an email and 8 working hours per day
     */
    private Associate validAssociate() {
        Associate associate = new Associate();
        associate.setName("Valid Valdemar");
        associate.setEmail("VV@spp.dk");
        associate.setWorkingHoursPerDay(8.0);
        return associate;
    }

    /**
     * Creates a second valid associate, for tests that need two different associates.
     *
     * @return  an associate with a name, an email and 8 working hours per day
     */
    private Associate validAssociate2() {
        Associate associate = new Associate();
        associate.setName("Tester Torsten");
        associate.setEmail("TT@spp.dk");
        associate.setWorkingHoursPerDay(8.0);
        return associate;
    }

    //----showAssociates----

    /**
     * Tests that showAssociates() returns associates page when user is logged in.
     */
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

    /**
     * Tests that showAssociates() returns login page when user is not logged in.
     */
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

    /**
     * Tests that when showAssociates() returns empty list that exception is thrown with expected errorMessage.
     */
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

    //----showAssociate----

    /**
     * Tests that showAssociate() returns associate-details page when associate exists.
     */
    @Test
    void showAssociate_ReturnsAssociateDetails_WhenAssociateExists() {

        //Creates Associate object with our private helping method and sets id = 1
        Associate associate = validAssociate();
        associate.setId(1);

        //Mocks service method getAssociateById(1) to return our created Associate object
        when(associateService.getAssociateById(1)).thenReturn(associate);

        //Calls controller method
        String view = associateController.showAssociate(1, session, model, redirectAttributes);

        //Assert that the view is correct
        assertThat(view).isEqualTo("associate-details");

        //Verify's the associate attribute in model
        assertThat(model.getAttribute("associate")).isEqualTo(associate);

        //Verify's that the service method getAssociate() is called
        verify(associateService).getAssociateById(1);
    }

    /**
     * Tests that showAssociate() returns associates page when associate does not exist.
     */
    @Test
    void showAssociate_RedirectsToAssociates_WhenAssociateDoesNotExist() {

        //Mocks service method call getAssociateById(1) throws IllegalArgumentException with expected errormessage
        when(associateService.getAssociateById(1)).thenThrow(new IllegalArgumentException("Associate with id: 1 does not exist."));

        //Calls controller method showAssociate
        String view = associateController.showAssociate(1, session, model, redirectAttributes);

        //Assert that we are redirected correctly
        assertThat(view).isEqualTo("redirect:/associates");

        //Verify's that we get a flashAttribute errormessage with expected message
        verify(redirectAttributes).addFlashAttribute("errorMessage", "Associate with id: 1 does not exist.");

        //Verify's that service method getAssociateById is called
        verify(associateService).getAssociateById(1);
    }

    //---showCreateForm----

    /**
     * Tests that showCreateForm() returns create-associate page when user is logged in.
     */
    @Test
    void showCreateForm_ReturnsCreateForm_WhenProjectManager_IsLoggedIn() {

        //Calls controller method showCreateForm()
        String view = associateController.showCreateForm(session, model);

        //Asserts that we get the correct view
        assertThat(view).isEqualTo("create-associate");

        //Asserts that the controller has put an empty Associate object into the model so it can be used to bind the fields to it.
        assertThat(model.getAttribute("associate")).isInstanceOf(Associate.class);

        //Verify's that there is no interactions with the service layer
        verifyNoInteractions(associateService);
    }

    /**
     * Tests that showCreateForm() returns login page when user is not logged in.
     */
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

    //----createAssociate----

    /**
     * Tests that createAssociate() returns associates page on successful create.
     */
    @Test
    void createAssociate_RedirectsToAssociates_WhenCreationIsSuccessful() {

        //Creates associate object with our private helping method
        Associate associate = validAssociate();

        //Calls controller method createAssociate()
        String view = associateController.createAssociate(associate, session, redirectAttributes, model);

        //Assert that we get redirected correctly
        assertThat(view).isEqualTo("redirect:/associates");

        //Verify's that service method createAssociate() is called
        verify(associateService).createAssociate(associate);

        //Verify's that the success message is returned with the correct message
        verify(redirectAttributes).addFlashAttribute("successMessage", "Associate is now created!");
    }

    /**
     * Tests that createAssociate() returns create-associate page when email already exists.
     */
    @Test
    void createAssociate_ReturnsCreateForm_WhenEmailAlreadyExists() {

        //Creates associate object with our private helping method
        Associate associate = validAssociate();

        //Throws new IllegalArgumentException with asserted errormessage when service method createAssociate is called with our created Associate object
        doThrow(new IllegalArgumentException("Email already exists."))
                .when(associateService).createAssociate(associate);

        //Calls controller method
        String view = associateController.createAssociate(associate, session, redirectAttributes, model);

        //Asserts that what we get the correct view
        assertThat(view).isEqualTo("create-associate");

        //Asserts that the errormessage is equal to the expected value
        assertThat(model.getAttribute("errorMessage")).isEqualTo("Email already exists.");

        //Verify's that the service method createAssociate() is called to our Associate object
        verify(associateService).createAssociate(associate);
    }

    //----showEditForm----

    /**
     * Tests that showEditForm() returns edit-associate page when associate exists.
     */
    @Test
    void showEditForm_ReturnsEditForm_WhenAssociateExists() {

        //Creates Associate object with our private helping method and sets id = 1
        Associate associate = validAssociate();
        associate.setId(1);

        //Mocks service method getAssociateById(1) to return our created Associate object
        when(associateService.getAssociateById(1)).thenReturn(associate);

        //Calls controller method showEditForm
        String view = associateController.showEditForm(1, session, model, redirectAttributes);

        //Assert that we get the correct view
        assertThat(view).isEqualTo("edit-associate");

        //Asserts that the controller has put an empty Associate object into the model so it can be used to bind the fields to it.
        assertThat(model.getAttribute("associate")).isEqualTo(associate);

        //Verify's that service method getAssociateById is called
        verify(associateService).getAssociateById(1);
    }

    //----updateAssociate----

    /**
     * Tests that updateAssociate() returns associates page and gives success message when update is successful.
     */
    @Test
    void updateAssociate_RedirectsToAssociates_WhenUpdateIsSuccessful() {

        //Creates Associate object with our private helping method
        Associate associate = validAssociate();

        //Calls controller method updateAssociate
        String view = associateController.updateAssociate(1, associate, session, model, redirectAttributes);

        //Assert that we get the correct view and is redirected to associates page
        assertThat(view).isEqualTo("redirect:/associates");

        //Assert that the Associate object's id = 1
        assertThat(associate.getId()).isEqualTo(1);

        //Verify's that service method updateAssociate is called
        verify(associateService).updateAssociate(associate);

        //Verify's that we get a successmessage with the expected value
        verify(redirectAttributes).addFlashAttribute("successMessage", "Associate is now updated!");
    }

    /**
     * Tests that updateAssociate() returns edit-associate page and gives errorMessage when update fails.
     */
    @Test
    void updateAssociate_ReturnsEditForm_WhenUpdateFails() {

        //Creates a new Associate object with our private helping method
        Associate associate = validAssociate();

        //Mocks service method associateService and throws IllegalArgumentException with the inserted value
        doThrow(new IllegalArgumentException("Associate does not exist.")).when(associateService).updateAssociate(associate);

        //Calls controller method
        String view = associateController.updateAssociate(1, associate, session, model, redirectAttributes);

        //Assert that we get the correct view
        assertThat(view).isEqualTo("edit-associate");

        //Assert that Associate object has id = 1
        assertThat(associate.getId()).isEqualTo(1);

        //Assert that we get an errormessage with the expected value
        assertThat(model.getAttribute("errorMessage")).isEqualTo("Associate does not exist.");

        //Verify's that the service method updateAssociate is called
        verify(associateService).updateAssociate(associate);
    }

    //----deleteAssociate----

    /**
     * Tests that deleteAssociate() returns associates page and gives successMessage when delete is successful.
     */
    @Test
    void deleteAssociate_RedirectsToAssociates_AndGivesSuccessMessage_WhenDeletionIsSuccessful() {

        //Calls controllers method deleteAssociate
        String view = associateController.deleteAssociate(1, session, redirectAttributes);

        //Assert that we get the correct view (redirected to associates page)
        assertThat(view).isEqualTo("redirect:/associates");

        //Verify's that service method deleteAssociate is called
        verify(associateService).deleteAssociate(1);

        //Verify's that we get a successMessage with the expected value
        verify(redirectAttributes).addFlashAttribute("successMessage", "Associate is now deleted!");
    }

    /**
     * Tests that deleteAssociate() returns associates page and gives errorMessage when delete is not successful.
     */
    @Test
    void deleteAssociate_AddsErrorMessage_WhenAssociateDoesNotExist() {

        //Mocks service method delteAssociate(1) call and throws IllegalArgumentException with inserted value (Mocks a fail)
        doThrow(new IllegalArgumentException("Associate with id: 1 does not exist.")).when(associateService).deleteAssociate(1);

        //Calls controller method deleteAssociate
        String view = associateController.deleteAssociate(1, session, redirectAttributes);

        //Assert that we get the correct view (redirected to associates page)
        assertThat(view).isEqualTo("redirect:/associates");

        //Verify's that we get an errorMessage with the correct value
        verify(redirectAttributes).addFlashAttribute("errorMessage", "Associate with id: 1 does not exist.");

        //Verify's that the service method deleteAssociate is called
        verify(associateService).deleteAssociate(1);
    }
}