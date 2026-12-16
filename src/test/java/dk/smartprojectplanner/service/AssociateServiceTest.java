package dk.smartprojectplanner.service;

import dk.smartprojectplanner.model.Associate;
import dk.smartprojectplanner.model.Project;
import dk.smartprojectplanner.repository.AssociateRepository;
import dk.smartprojectplanner.utility.AssociateValidator;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Unit tests for AssociateService.
 * The repository is mocked, while the validator is a spy, so the real validation rules
 * run in the tests.
 */
@ExtendWith(MockitoExtension.class)
class AssociateServiceTest {

    @Mock
    private AssociateRepository associateRepository;

    @Spy
    private AssociateValidator associateValidator;

    @InjectMocks
    private AssociateService associateService;

    //----testData----

    /**
     * Creates a valid associates to use a test data.
     *
     * @return  an associate with the name "Valid Valdemar", an email and 8 working hours per day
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
     * @return an associate with the name "Tester Torsten", an email and 8 working hours per day
     */
    private Associate validAssociate2() {
        Associate associate = new Associate();
        associate.setName("Tester Torsten");
        associate.setEmail("TT@spp.dk");
        associate.setWorkingHoursPerDay(8.0);
        return associate;
    }

    //----createAssociate----

    /**
     * Boundary Value testing for associates WorkingHoursPerDay field.
     * Under the lower Boundary (Not Allowed).
     */
    @Test
    void createAssociate_DoesNotSave_WhenWorkingHoursAre_below0HoursPerDay(){

        //Creates associate object and sets workingHoursPerDay = 0
        Associate associate = validAssociate();
        associate.setWorkingHoursPerDay(-0.1);

        //Asserts that an IllegalArgumentException is thrown
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> associateService.createAssociate(associate));

        //Asserts that the message is as expected
        assertEquals("Associates working hours per day must be greater than 0 and cannot exceed 8 hours per day.", e.getMessage());

        //Verify's that repository's method save() is never called
        verify(associateRepository, never()).save(any(Associate.class));
    }

    /**
     * Boundary Value testing for associates WorkingHoursPerDay field.
     * Lower Boundary (Not Allowed).
     */
    @Test
    void createAssociate_DoesNotSave_WhenWorkingHoursAre_0HoursPerDay(){

        //Creates associate object and sets workingHoursPerDay = 0
        Associate associate = validAssociate();
        associate.setWorkingHoursPerDay(0.0);

        //Asserts that an IllegalArgumentException is thrown
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> associateService.createAssociate(associate));

        //Asserts that the message is as expected
        assertEquals("Associates working hours per day must be greater than 0 and cannot exceed 8 hours per day.", e.getMessage());

        //Verify's that repository's method save() is never called
        verify(associateRepository, never()).save(any(Associate.class));
    }

    /**
     * Boundary Value testing for associates WorkingHoursPerDay field.
     * Just above the lower boundary.
     */
    @Test
    void createAssociate_Saves_WhenWorkingHoursAreRightAbove_0HoursPerDay(){

        //Creates associate object and sets workingHoursPerDay = 0.1
        Associate associate = validAssociate();
        associate.setWorkingHoursPerDay(0.1);

        //Calls service method createAssociate to our associate object
        associateService.createAssociate(associate);

        //Verify's that repository's method save(associate) is called correctly
        verify(associateRepository).save(associate);
    }

    /**
     * Boundary Value testing for associates WorkingHoursPerDay field.
     * Typical valid value (Allowed).
     */
   @Test
    void createAssociate_Saves_WhenWorkingHoursAreRightAbove_0HoursPerDay(){

        //Creates associate object and sets workingHoursPerDay = 0.5
        Associate associate = validAssociate();
        associate.setWorkingHoursPerDay(5);

        //Calls service method createAssociate to our associate object
        associateService.createAssociate(associate);

        //Verify's that repository's method save(associate) is called correctly
        verify(associateRepository).save(associate);
    }

    /**
     * Boundary Value testing for associates WorkingHoursPerDay field.
     * Upper Boundary (Allowed).
     */
    @Test
    void createAssociateSaves_WithUpperBoundary_WorkingHoursPerDay() {

        //Creates associate object (workingHoursPerDay = 8)
        Associate associate = validAssociate();

        //Calls service method createAssociate to our associate object
        associateService.createAssociate(associate);

        //Verify's that repository's method save(associate) is called correctly
        verify(associateRepository).save(associate);
    }

    /**
     * Boundary Value testing for associates WorkingHoursPerDay field.
     * Just above upper Boundary.
     */
    @Test
    void createAssociate_DoesNotSave_WhenWorkingHoursExceed_UpperBoundary(){

        //Creates associate object and sets workingHoursPerDay = 8.1
        Associate associate = validAssociate();
        associate.setWorkingHoursPerDay(8.1);

        //Asserts that an IllegalArgumentException is thrown
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> associateService.createAssociate(associate));

        //Asserts that the message is as expected
        assertEquals("Associates working hours per day must be greater than 0 and cannot exceed 8 hours per day.", e.getMessage());

        //Verify's that repository's method save() is never called
        verify(associateRepository, never()).save(any(Associate.class));
    }

    /**
     * Testing when name is empty an exception is thrown and that custom errormessage is sent.
     */
    @Test
    void createAssociate_DoesNotSave_WithNoName(){

        //Creates associate object and sets name to be empty
        Associate associate = validAssociate();
        associate.setName("");

        //Asserts that an IllegalArgumentException is thrown
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> associateService.createAssociate(associate));

        //Asserts that the message is as expected
        assertEquals("Associates name cannot be empty.", e.getMessage());

        //Verify's that repository's method save() is never called
        verify(associateRepository, never()).save(any(Associate.class));
    }

    /**
     * Testing when name is blank an exception is thrown and that custom errormessage is sent.
     */
    @Test
    void createAssociate_DoesNotSave_WithBlankName(){

        //Creates associate object and sets name to be blank
        Associate associate = validAssociate();
        associate.setName(" ");

        //Asserts that an IllegalArgumentException is thrown
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> associateService.createAssociate(associate));

        //Asserts that the message is as expected
        assertEquals("Associates name cannot be empty.", e.getMessage());

        //Verify's that repository's method save() is never called
        verify(associateRepository, never()).save(any(Associate.class));
    }

    /**
     * Testing when name is null an exception is thrown and that custom errormessage is sent.
     */
    @Test
    void createAssociate_DoesNotSave_WhenNameIsNull(){

        //Creates associate object and sets name = null
        Associate associate = validAssociate();
        associate.setName(null);

        //Asserts that an IllegalArgumentException is thrown
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> associateService.createAssociate(associate));

        //Asserts that the message is as expected
        assertEquals("Associates name cannot be empty.", e.getMessage());

        //Verify's that repository's method save() is never called
        verify(associateRepository, never()).save(any(Associate.class));
    }

    /**
     * Testing when email is not following our regex validation an exception is thrown and that custom errormessage is sent.
     */
    @Test
    void createAssociate_DoesNotSave_WithWrongEmailType(){

        //Creates associate object and sets email to be VV@@spp.dk (Does not pass regex validation)
        Associate associate = validAssociate();
        associate.setEmail("VV@@spp.dk");

        //Asserts that an IllegalArgumentException is thrown
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> associateService.createAssociate(associate));

        //Asserts that the message is as expected
        assertEquals("Invalid email format. Please enter a valid email address.(Cannot contain æ ø å) \n Example: villa@giganoob.com", e.getMessage());

        //Verify's that repository's method save() is never called
        verify(associateRepository, never()).save(any(Associate.class));
    }

    /**
     * Testing when email is empty an exception is thrown and that custom errormessage is sent.
     */
    @Test
    void createAssociate_DoesNotSave_WithNoEmail(){

        //Creates associate object and sets email to be empty
        Associate associate = validAssociate();
        associate.setEmail("");

        //Asserts that an IllegalArgumentException is thrown
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> associateService.createAssociate(associate));

        //Asserts that the message is as expected
        assertEquals("Email cannot be empty. Please enter an email.", e.getMessage());

        //Verify's that repository's method save() is never called
        verify(associateRepository, never()).save(any(Associate.class));
    }

    /**
     * Testing when email is blank an exception is thrown and that custom errormessage is sent.
     */
    @Test
    void createAssociate_DoesNotSave_WithBlankEmail(){

        //Creates associate object and sets email to be blank
        Associate associate = validAssociate();
        associate.setEmail(" ");

        //Asserts that an IllegalArgumentException is thrown
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> associateService.createAssociate(associate));

        //Asserts that the message is as expected
        assertEquals("Email cannot be empty. Please enter an email.", e.getMessage());

        //Verify's that repository's method save() is never called
        verify(associateRepository, never()).save(any(Associate.class));
    }

    /**
     * Testing that when email is null an exception is thrown and that custom errormessage is sent.
     */
    @Test
    void createAssociate_DoesNotSave_WhenEmailIsNull(){

        //Creates associate object, sets email = null
        Associate associate = validAssociate();
        associate.setEmail(null);

        //Asserts that an IllegalArgumentException is thrown
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> associateService.createAssociate(associate));

        //Asserts that the message is as expected
        assertEquals("Email cannot be null.", e.getMessage());

        //Verify's that repository's method save() is never called
        verify(associateRepository, never()).save(any(Associate.class));
    }

    //----getAllAssociates----

    /**
     * Tests that the list has a size of 2 (two associates just created) & that the list has the correct associates in it.
     * Tests if getAllAssociates() returns the same as findAll() from Repository.
     */
    @Test
    void getAllAssociates_ReturnsAllAssociatesSaved() {

        //Creates two associate objects
        Associate associate = validAssociate();
        Associate associate2 = validAssociate2();

        //Creates a list and puts the two associate object in to it
        List<Associate> expectedAssociates = List.of(associate, associate2);

        //When repository's method findAll() is called, then return our list
        when(associateRepository.findAll()).thenReturn(expectedAssociates);

        //Creates a list and set that equal to service's method getAllAssociates()
        List<Associate> associates = associateService.getAllAssociates();

        //Assert associate list size value
        assertEquals(2, associates.size());

        //Assert that both lists are the same
        assertEquals(expectedAssociates, associates);

        //Verify's that repository's method findAll() is called correctly
        verify(associateRepository).findAll();
    }

    /**
     * Tests if the list is empty that an exception is thrown and an errormessage is shown.
     * Tests that repository's findAll() is called.
     */
    @Test
    void getAllAssociates_ThrowsException_WhenListIsEmpty() {

        //Creates an empty list
        List<Associate> associates = List.of();

        //When repository's method findAll() is called, then return the empty list
        when(associateRepository.findAll()).thenReturn(associates);

        //Asserts that an IllegalArgumentException is thrown
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> associateService.getAllAssociates());

        //Asserts that the message is as expected
        assertEquals("The list is empty.", e.getMessage());

        //Verify's that repository's method findAll() is called correctly
        verify(associateRepository).findAll();
    }

    //----getAssociateById----

    /**
     * Tests if the getAssociateById() returns the correct associate and that findById() in AssociateRepository is called.
     */
    @Test
    void getAssociateById_ReturnsCorrectAssociate() {

        //Creates associate object and sets id = 1
        Associate associate = validAssociate();
        associate.setId(1);

        //When repository's method findById(1) is called then return an Optional with the associate object
        when(associateRepository.findById(1)).thenReturn(Optional.of(associate));

        //Creates associate object found that calls service getAssociateById(1) method
        Associate found = associateService.getAssociateById(1);

        //Asserts expected values
        assertThat(found).isNotNull();
        assertThat(found.getId()).isEqualTo(1);
        assertThat(found.getName()).isEqualTo("Valid Valdemar");
        assertThat(found.getEmail()).isEqualTo("VV@spp.dk");
        assertThat(found.getWorkingHoursPerDay()).isEqualTo(8.0);

        //Verify's that repository's method findById(1) is called correctly
        verify(associateRepository).findById(1);

    }

    /**
     * Tests if the getAssociateById() throws exception with expected errormessage and that findById() in AssociateRepository is called.
     */
    @Test
    void getAssociateById_ThrowsException_WhenIdDoesNotExist() {

        //Creates associate object and sets id = 1
        Associate associate = validAssociate();
        associate.setId(1);

        //When repository's method findById(1) is called then return an empty Optional
        // (mocks that the database does not contain the java object)
        when(associateRepository.findById(1)).thenReturn(Optional.empty());

        //Asserts that an IllegalArgumentException is thrown
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> associateService.getAssociateById(1)
        );

        //Asserts that the message is as expected
        assertThat(exception.getMessage()).isEqualTo("Associate with id: " + 1 + " does not exist.");

        //Verify's that repository's method findById(1) is called correctly
        verify(associateRepository).findById(1);

    }

    //----updateAssociate----

    /**
     * Tests that updates to an associate is correctly updated.
     */
    @Test
    void updateAssociate_ActuallyUpdatesAttributesCorrectly() {

        //Creates associate object and sets id = 1
        Associate associate = validAssociate();
        associate.setId(1);

        //Sets new values in a new object
        Associate updated = validAssociate();
        updated.setId(1);
        updated.setName("Ny Valdemar");
        updated.setEmail("Nyvaldemar@spp.dk");
        updated.setWorkingHoursPerDay(6.0);

        //Checks if associate with id 1 exists
        when(associateRepository.findById(1)).thenReturn(Optional.of(associate));

        //Checks that the email does not belong to someone else
        when(associateRepository.findByEmail("Nyvaldemar@spp.dk")).thenReturn(Optional.empty());

        //Calls updateAssociate from AssociateService with the new values
        associateService.updateAssociate(updated);

        //Capture the object repository receives
        ArgumentCaptor<Associate> captor = ArgumentCaptor.forClass(Associate.class);
        //Verifies that repository's update method is called
        verify(associateRepository).update(captor.capture());
        Associate saved = captor.getValue(); // Note fra Simon til Oliver, saved bliver ikke brugt her?????????????

        //Asserts that the object saved in the repository has the new values
        assertThat(saved.getName()).isEqualTo("Ny Valdemar");
        assertThat(saved.getEmail()).isEqualTo("Nyvaldemar@spp.dk");
        assertThat(saved.getWorkingHoursPerDay()).isEqualTo(6.0);
    }

    /**
     * Tests that we throw an exception with an errormessage when we want to update an associate that doesn't exist.
     */
    @Test
    void updateAssociate_ThrowsException_WhenAssociateDoesNotExist() {

        //Creates associate object and sets id to 1
        Associate associate = validAssociate();
        associate.setId(1);

        //When repository's method findById is called to id 1, return an empty Optional (mocks that the database does not contain the java object)
        when(associateRepository.findById(1)).thenReturn(Optional.empty());

        //Assert that IllegalArgumentException is thrown when updateAssociate(associate) is called
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> associateService.updateAssociate(associate)
        );

        //Asserts that the message is as expected
        assertThat(exception.getMessage())
                .isEqualTo("Associate does not exist.");

        //Verify's that the repository findById(1) is called correctly
        verify(associateRepository).findById(1);

        //Verify's that repository's update method is not called.
        verify(associateRepository, never()).update(any(Associate.class));
    }

    /**
     * Tests that we throw an exception with an errormessage when email already exists.
     */
    @Test
    void updateAssociate_ThrowsException_WhenEmailAlreadyExists() {

        //Creates our first associate object
        Associate associate = validAssociate();
        associate.setId(1);

        //Creates a second associate object
        Associate existingAssociate = validAssociate2();
        existingAssociate.setId(2);

        //When repository's method findById(1) is called then return an Optional of associate (The first associate object)
        when(associateRepository.findById(1))
                .thenReturn(Optional.of(associate));

        //When repository's method findByEmail is called then return an Optional of existingAssociate (The second associate object)
        when(associateRepository.findByEmail("VV@spp.dk"))
                .thenReturn(Optional.of(existingAssociate));

        //Assert that IllegalArgumentException is thrown when updateAssociate(associate) is called
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> associateService.updateAssociate(associate)
        );

        //Asserts that the message is as expected
        assertThat(exception.getMessage())
                .isEqualTo("Email already exists. Please use a different email.");

        //Verify's that repositorys findById(1) & findByEmail("VV@spp.dk") is called correctly
        verify(associateRepository).findById(1);
        verify(associateRepository).findByEmail("VV@spp.dk");

        //Verify's that repositorys update is never called.
        verify(associateRepository, never()).update(any(Associate.class));
    }

    /**
     * Tests that we throw an exception with an errormessage when trying to update workingHoursPerDay to 9 (exceeds the limit of 8).
     */
    @Test
    void updateAssociate_ThrowsException_WhenWorkingHoursExceed8Hours() {

        //Creates associate oject and sets id = 1 and workingHoursPerDay = 9
        Associate associate = validAssociate();
        associate.setId(1);
        associate.setWorkingHoursPerDay(9.0);

        //When repository's findById method is called return an Optional of our associate object
        when(associateRepository.findById(1))
                .thenReturn(Optional.of(associate));

        //When repository's findByEmail() method is called return an empty Optional
        when(associateRepository.findByEmail(associate.getEmail()))
                .thenReturn(Optional.empty());

        //Assert that we throw an IllegalArgumentException when updateAssociate(associate) is called
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> associateService.updateAssociate(associate)
        );

        //Asserts that the message is as expected
        assertThat(exception.getMessage())
                .isEqualTo("Associates working hours per day must be greater than 0 and cannot exceed 8 hours per day.");

        //Verify's that repository's findById(1) & findByEmail(assocaite.getEmail()) is called correctly
        verify(associateRepository).findById(1);
        verify(associateRepository).findByEmail(associate.getEmail());

        //Verify's that repository's method update is never called
        verify(associateRepository, never()).update(any(Associate.class));
    }

    //----deleteAssociate----

    /**
     * Tests that we can correctly delete an associate if they exist.
     */
    @Test
    void deleteAssociate_DeletesAssociate_WhenAssociateExists() {

        //When repository's delete(1) is called then return true
        when(associateRepository.delete(1)).thenReturn(true);

        //Calls service method deleteAssociate(1)
        associateService.deleteAssociate(1);

        //Verify that repository's method delete(1) is called
        verify(associateRepository).delete(1);
    }

    /**
     * Tests that exception is thrown with expected errormessage when trying to delete an associate that does not exist.
     */
    @Test
    void deleteAssociate_ThrowsException_WhenAssociateDoesNotExist() {

        //When repository's method delete(1) is called then return false
        when(associateRepository.delete(1)).thenReturn(false);

        //Assert that we throw an IllegalArgumentException when deleteAssociate(1) is called
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> associateService.deleteAssociate(1)
        );

        //Asserts that the message is as expected
        assertThat(exception.getMessage())
                .isEqualTo("Associate with id: 1 does not exist.");

        //Verify that repository's method delete(1) is called
        verify(associateRepository).delete(1);
    }
}
