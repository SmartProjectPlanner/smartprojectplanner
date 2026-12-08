package dk.smartprojectplanner.repository;

import dk.smartprojectplanner.model.ProjectManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.jdbc.Sql;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.context.jdbc.Sql.ExecutionPhase.BEFORE_TEST_METHOD;

@SpringBootTest
@ActiveProfiles("test")
@Sql(scripts = "classpath:h2init.sql", executionPhase = BEFORE_TEST_METHOD)
public class ProjectManagerRepositoryTest {

    @Autowired
    private ProjectManagerRepository projectManagerRepository;

    //Tests save method and tests findById method
    // Have to create 2 users or more
    @Test
    void saveRegisteredProjectManagerAndFindById() {
        ProjectManager newProjectManager = new ProjectManager(34,"Test Manager", "sdsdds@test.dk", "test123");

        projectManagerRepository.save(newProjectManager, "hashedPassword");

        Optional<ProjectManager> found = projectManagerRepository.findById(34);

        assertThat(found).isPresent();
        assertThat(found.get().getName()).isEqualTo("Test Manager");
        assertThat(found.get().getEmail()).isEqualTo("sdsdds@test.dk");

    }

    @Test
    void projectManagerEmailAlreadyExists() {
        ProjectManager existingProjectManager = new ProjectManager(1,"Daniel", "daniel@gmail.com", "1234");
        ProjectManager newProjectManager = new ProjectManager(2,"Simon", "daniel@gmail.com", "2345");

        projectManagerRepository.save(existingProjectManager, "hashedPassword");

        assertThatThrownBy(() -> projectManagerRepository.emailExists(newProjectManager))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Email already exists");
    }


    /**
     * finds projectManager by using findByEmail method
     *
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
