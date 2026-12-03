package dk.smartprojectplanner.repository;

import dk.smartprojectplanner.model.Associate;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.context.jdbc.Sql.ExecutionPhase.BEFORE_TEST_METHOD;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
@Sql(scripts = "classpath:h2init.sql", executionPhase = BEFORE_TEST_METHOD)
class AssociateRepositoryTest {

    @Autowired
    private AssociateRepository associateRepository;

    private Associate newAssociate(){
        Associate associate = new Associate();
        associate.setName("Tester Hans");
        associate.setEmail("Testerhans@spp.dk");
        associate.setWorkingHoursPerDay(7.5);
        return associate;
    }
    private Associate newAssociate2(){
        Associate associate = new Associate();
        associate.setName("Hansi Testmann");
        associate.setEmail("Hansitestmann@spp.com");
        associate.setWorkingHoursPerDay(5);
        return associate;
    }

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
        assertThat(found2.get().getWorkingHoursPerDay()).isEqualTo(5);
    }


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
        assertThat(found2.get().getWorkingHoursPerDay()).isEqualTo(5);
    }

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


    @Test
    void updateAssociateIsActuallyUpdatedWhenLookedUpAgain() {
        associateRepository.save(newAssociate());

        Associate saved = associateRepository.findByEmail("Testerhans@spp.dk").get();

        saved.setName("Ny Hans");
        saved.setEmail("Nyhans@spp.dk");
        saved.setWorkingHoursPerDay(6);

        associateRepository.update(saved);

        Optional<Associate> found = associateRepository.findById(saved.getId());

        assertThat(found).isNotEmpty();
        assertThat(found.get().getName()).isEqualTo("Ny Hans");
        assertThat(found.get().getEmail()).isEqualTo("Nyhans@spp.dk");
        assertThat(found.get().getWorkingHoursPerDay()).isEqualTo(6);
    }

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