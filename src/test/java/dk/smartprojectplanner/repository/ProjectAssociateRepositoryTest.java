package dk.smartprojectplanner.repository;

import dk.smartprojectplanner.model.Associate;
import dk.smartprojectplanner.model.Project;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.context.jdbc.Sql.ExecutionPhase.BEFORE_TEST_METHOD;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
@Sql(scripts = "classpath:h2init.sql", executionPhase = BEFORE_TEST_METHOD)
class ProjectAssociateRepositoryTest {

    @Autowired
    private ProjectAssociateRepository projectAssociateRepository;

    @Autowired
    private ProjectRepository projectRepository;

    @Autowired
    private AssociateRepository associateRepository;



    private Associate saveAssociate(String name, String email){
        Associate associate = new Associate();
        associate.setName(name);
        associate.setEmail(email);
        associate.setWorkingHoursPerDay(8.0);

        associateRepository.save(associate);

        Optional<Associate> found = associateRepository.findByEmail(email);

        if (found.isEmpty()) {
            throw new IllegalStateException("Associate with email " + email + " was not found");
        }

        return found.get();
    }

    private Project saveProject(String title){
        Project project = new Project();
        project.setProjectManagerId(1);
        project.setTitle(title);
        project.setStartDate(LocalDate.of(2026, 12, 1));
        project.setDeadline(LocalDate.of(2026, 12, 31));
        projectRepository.save(project);

        List<Project> projects = projectRepository.findByProjectManagerId(1);

        for (Project savedProject : projects) {
            if (savedProject.getTitle().equals(title)) {
                return savedProject;
            }
    }
        throw new IllegalArgumentException("The project " + title + " was not found.");
    }

    /**
     * Tests that assigned associate can be found again using the findAssociateByProjectId method
     */
    @Test
    void assignedAssociate_CanBeFoundAgain() {
        Associate associate = saveAssociate("Tester Torsten", "TT@spp.dk");
        Project project = saveProject("Test 1");

        projectAssociateRepository.assign(project.getId(), associate.getId());

        List<Associate> associates = projectAssociateRepository.findAssociatesByProjectId(project.getId());

        List<String> emails = new ArrayList<>();
        for (Associate foundAssociate : associates) {
            emails.add(foundAssociate.getEmail());
        }

        assertThat(emails).containsExactly("TT@spp.dk");
    }

    /**
     * Tests that unassign actually removes an associate from the project.
     */

    @Test
    void unassign_RemovesAssociateFromProject() {
        Associate associate = saveAssociate("Tester Torsten", "TT@spp.dk");
        Project project = saveProject("Test 1");
        projectAssociateRepository.assign(project.getId(), associate.getId());

        boolean removed = projectAssociateRepository.unassign(project.getId(), associate.getId());

        assertThat(removed).isTrue();
        assertThat(projectAssociateRepository.isAssigned(project.getId(), associate.getId())).isFalse();
    }

    /**
     * Tests that unassign returns false when an associate is not assigned to the project
     */
    @Test
    void unassign_AssociateNotOnProject_ReturnsFalse() {
        Associate associate = saveAssociate("Tester Torsten", "TT@spp.dk");
        Project project = saveProject("Test 1");

        assertThat(projectAssociateRepository.unassign(project.getId(), associate.getId())).isFalse();
    }

    /**
     * Tester at isAssigned returns false before we assign an associate
     * and true after associate is assigned
     */
    @Test
    void isAssigned_ReturnsFalseBeforeAssign_AndTrueAfterAssign() {
        Associate associate = saveAssociate("Tester Torsten", "TT@spp.dk");
        Project project = saveProject("Test 1");

        assertThat(projectAssociateRepository.isAssigned(project.getId(), associate.getId())).isFalse();

        projectAssociateRepository.assign(project.getId(), associate.getId());

        assertThat(projectAssociateRepository.isAssigned(project.getId(), associate.getId())).isTrue();
    }

    /**
     * Tests that isAssigned returns false when an associate
     * is on another project than the one we check
     */
    @Test
    void isAssigned_AssociateOnOtherProject_ReturnsFalse() {
        Associate associate = saveAssociate("Tester Torsten", "TT@spp.dk");
        Project project = saveProject("Test 1");
        Project otherProject = saveProject("Test 2");
        projectAssociateRepository.assign(project.getId(), associate.getId());

        assertThat(projectAssociateRepository.isAssigned(otherProject.getId(), associate.getId())).isFalse();
    }

    /**
     * Tests that the delete method in projectRepository
     * actually removes the connection in the join table
     * and that the associate still exists.
     */
    @Test
    void deleteProject_removesTheAssociateConnection_AndKeepsAssociate() {
        Associate associate = saveAssociate("Tester Torsten", "TT@spp.dk");
        Project project = saveProject("Test 1");
        projectAssociateRepository.assign(project.getId(), associate.getId());

        projectRepository.delete(project.getId(), 1);

        assertThat(projectAssociateRepository.isAssigned(project.getId(), associate.getId())).isFalse();
        assertThat(associateRepository.findById(associate.getId()).isPresent());
    }

    /**
     * Tests that the delete method in associateRepository
     * actually removes the connection in the Join table
     * and that the project still exists.
     */
    @Test
    void deleteAssociate_removesTheConnectionButKeepsTheProject() {
        Associate associate = saveAssociate("Tester Torsten", "TT@spp.dk");
        Project project = saveProject("Test 1");
        projectAssociateRepository.assign(project.getId(), associate.getId());

        associateRepository.delete(associate.getId());

        assertThat(projectAssociateRepository.findAssociatesByProjectId(project.getId())).isEmpty();
        assertThat(projectRepository.findByProjectManagerId(1)).hasSize(1);
    }
}