package dk.smartprojectplanner.repository;

import dk.smartprojectplanner.model.ProjectManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.context.jdbc.Sql.ExecutionPhase.BEFORE_TEST_METHOD;

/**
 * Integration tests for ProjectManagerRepository.
 * The tests run against the test database, which is reset by h2init.sql before each test.
 */
@SpringBootTest
@ActiveProfiles("test")
@Transactional
@Sql(scripts = "classpath:h2init.sql", executionPhase = BEFORE_TEST_METHOD)
public class ProjectManagerRepositoryTest {

    @Autowired
    private ProjectManagerRepository projectManagerRepository;

    /**
     * Verifies that a saved project manager can be found again by id,
     * with the name and email saved correctly.
     */
    @Test
    void saveRegisteredProjectManagerAndFindById() {
        ProjectManager newProjectManager = new ProjectManager(34,"Test Manager", "sdsdds@test.dk", "test123");

        projectManagerRepository.save(newProjectManager, "hashedPassword");

        Optional<ProjectManager> found = projectManagerRepository.findById(34);

        assertThat(found).isPresent();
        assertThat(found.get().getName()).isEqualTo("Test Manager");
        assertThat(found.get().getEmail()).isEqualTo("sdsdds@test.dk");
    }

    /**
     * Verifies that a project manager can be found by email using the findByEmail method.
     */
    @Test
    void projectManager_isFound_ByFindByEmail() {
        ProjectManager manager = new ProjectManager(1, "Test Manager", "test@test.dk", "test123");

        Optional<ProjectManager> found = projectManagerRepository.findByEmail(manager.getEmail());

        assertThat(found).isPresent();

        ProjectManager foundManager = found.get();

        assertThat(foundManager.getEmail()).isEqualTo("test@test.dk");
    }
}