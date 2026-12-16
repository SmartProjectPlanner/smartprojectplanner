package dk.smartprojectplanner.repository;

import dk.smartprojectplanner.model.Associate;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.context.jdbc.Sql.ExecutionPhase.BEFORE_TEST_METHOD;

/**
 * Integration tests for AssociateRepository.
 * The tests run against the test database, which is reset by h2init.sql before each test.
 * Each test is rolled back afterwards because of Transactional.
 */
@SpringBootTest
@ActiveProfiles("test")
@Transactional
@Sql(scripts = "classpath:h2init.sql", executionPhase = BEFORE_TEST_METHOD)
class AssociateRepositoryTest {

    @Autowired
    private AssociateRepository associateRepository;

    //----testData----
    /**
     * Creates a new associate to use as test data.
     *
     * @return  an associate with the name "Tester Hans" and 7.5 working hours per day
     */
    private Associate newAssociate(){
        Associate associate = new Associate();
        associate.setName("Tester Hans");
        associate.setEmail("Testerhans@spp.dk");
        associate.setWorkingHoursPerDay(7.5);
        return associate;
    }

    /**
     * Creates a second new associate to use as test data.
     *
     * @return  an associate with the name "Hansi Testmann" and 5.0 working hours per day
     */
    private Associate newAssociate2(){
        Associate associate = new Associate();
        associate.setName("Hansi Testmann");
        associate.setEmail("Hansitestmann@spp.com");
        associate.setWorkingHoursPerDay(5.0);
        return associate;
    }

    //----savedAssociate----

    /**
     * Verifies that two saved associates can be found again by id,
     * with all fields saved correctly.
     */
    @Test
    void savedAssociateOneAndTwoCanBeFoundAgainById() {
        associateRepository.save(newAssociate());
        associateRepository.save(newAssociate2());

        Optional<Associate> found = associateRepository.findById(1);
        Optional<Associate> found2 = associateRepository.findById(2);

        assertThat(found).isNotEmpty();
        assertThat(found.get().getId()).isEqualTo(1);
        assertThat(found.get().getName()).isEqualTo("Tester Hans");
        assertThat(found.get().getEmail()).isEqualTo("Testerhans@spp.dk");
        assertThat(found.get().getWorkingHoursPerDay()).isEqualTo(7.5);

        assertThat(found2).isNotEmpty();
        assertThat(found2.get().getId()).isEqualTo(2);
        assertThat(found2.get().getName()).isEqualTo("Hansi Testmann");
        assertThat(found2.get().getEmail()).isEqualTo("Hansitestmann@spp.com");
        assertThat(found2.get().getWorkingHoursPerDay()).isEqualTo(5.0);
    }

    /**
     * Verifies that two saved associates can be found again by email,
     * with all fields saved correctly.
     */
    @Test
    void savedAssociateOneAndTwoCanBeFoundAgainByEmail() {
        associateRepository.save(newAssociate());
        associateRepository.save(newAssociate2());


        Optional<Associate> found = associateRepository.findByEmail("Testerhans@spp.dk");
        Optional<Associate> found2 = associateRepository.findByEmail("Hansitestmann@spp.com");

        assertThat(found).isNotEmpty();
        assertThat(found.get().getId()).isEqualTo(1);
        assertThat(found.get().getName()).isEqualTo("Tester Hans");
        assertThat(found.get().getEmail()).isEqualTo("Testerhans@spp.dk");
        assertThat(found.get().getWorkingHoursPerDay()).isEqualTo(7.5);

        assertThat(found2).isNotEmpty();
        assertThat(found2.get().getId()).isEqualTo(2);
        assertThat(found2.get().getName()).isEqualTo("Hansi Testmann");
        assertThat(found2.get().getEmail()).isEqualTo("Hansitestmann@spp.com");
        assertThat(found2.get().getWorkingHoursPerDay()).isEqualTo(5.0);
    }

    /**
     * Verifies that all saved associates are returned when finding all associates.
     */
    @Test
    void savedAssociatesCanAllBeFoundInAList() {
        associateRepository.save(newAssociate());
        associateRepository.save(newAssociate2());

        List<Associate> associates = associateRepository.findAll();

        assertThat(associates).hasSize(2);
        assertThat(associates).extracting(Associate::getEmail).containsExactlyInAnyOrder(
                newAssociate().getEmail(),
                newAssociate2().getEmail()
        );
    }

    //----updateAssociate----

    /**
     * Verifies that updating an associate changes the name, email and working hours
     * when the associate is looked up again.
     */
    @Test
    void updateAssociateIsActuallyUpdatedWhenLookedUpAgain() {
        associateRepository.save(newAssociate());

        Associate saved = associateRepository.findByEmail("Testerhans@spp.dk").get();

        saved.setName("New Hans");
        saved.setEmail("Nyhans@spp.dk");
        saved.setWorkingHoursPerDay(6.0);

        associateRepository.update(saved);

        Optional<Associate> found = associateRepository.findById(saved.getId());

        assertThat(found).isNotEmpty();
        assertThat(found.get().getName()).isEqualTo("New Hans");
        assertThat(found.get().getEmail()).isEqualTo("Nyhans@spp.dk");
        assertThat(found.get().getWorkingHoursPerDay()).isEqualTo(6.0);
    }

    //----deleteAssociate----

    /**
     * Verifies that deleting an associate removes only that associate
     * and leaves the other associate in the database.
     */
    @Test
    void deleteAssociateActuallyDeletesTheCorrectAssociate() {
        associateRepository.save(newAssociate());
        associateRepository.save(newAssociate2());

        List<Associate> addedAssociates = associateRepository.findAll();

        assertThat(addedAssociates).hasSize(2);
        assertThat(addedAssociates).extracting(Associate::getEmail).containsExactlyInAnyOrder(
                newAssociate().getEmail(),
                newAssociate2().getEmail()
        );

        associateRepository.delete(2);

        List<Associate> deletedAssociates = associateRepository.findAll();

        assertThat(deletedAssociates).hasSize(1);
        assertThat(deletedAssociates).extracting(Associate::getEmail).containsExactlyInAnyOrder(
                newAssociate().getEmail()
        );
    }
}