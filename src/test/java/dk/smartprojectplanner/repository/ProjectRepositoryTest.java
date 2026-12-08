package dk.smartprojectplanner.repository;



import dk.smartprojectplanner.model.Project;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.jdbc.Sql;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.context.jdbc.Sql.ExecutionPhase.BEFORE_TEST_METHOD;

/**
 * Integration tests for ProjectRepository against an in-memory H2 database.
 * The schema and two project managers are created by h2init.sql before each test.
 */
@SpringBootTest
@ActiveProfiles("test")
@Sql(scripts = "classpath:h2init.sql", executionPhase = BEFORE_TEST_METHOD)
class ProjectRepositoryTest {

    @Autowired
    private ProjectRepository projectRepository;


    /**
     * Builds a project owned by the given project manager.
     *
     * @param projectManagerId the id of the owning project manager
     * @return                  a project ready to be saved
     */
    private Project newProject(int projectManagerId) {
        Project project = new Project();
        project.setProjectManagerId(projectManagerId);
        project.setTitle("Mit Projekt");
        project.setDescription("En Beskrivelse");
        project.setStartDate(LocalDate.of(2026, 12, 1));
        project.setDeadline(LocalDate.of(2026, 12, 23));
        return project;
    }

    /**
     * A saved project can be read back with the same values, and end date and share token are null.
     */
    @Test
    void save_validProject_canBeFoundAgain() {
        int rows = projectRepository.save(newProject(1));

        List<Project> projects = projectRepository.findByProjectManagerId(1);

        assertThat(rows).isEqualTo(1);
        assertThat(projects).hasSize(1);
        Project saved = projects.get(0);
        assertThat(saved.getTitle()).isEqualTo("Mit Projekt");
        assertThat(saved.getDescription()).isEqualTo("En Beskrivelse");
        assertThat(saved.getStartDate()).isEqualTo(LocalDate.of(2026, 12, 1));
        assertThat(saved.getDeadline()).isEqualTo(LocalDate.of(2026, 12, 23));
        assertThat(saved.getProjectManagerId()).isEqualTo(1);
        assertThat(saved.getEndDate()).isNull();
        assertThat(saved.getShareToken()).isNull();
    }

    /**
     * Projects are only returned to the project manager who owns them. Manager 2
     * gets an empty list when only manager 1 has saved a project.
     */
    @Test
    void findByProjectManagerId_otherManager_returnsOnlyOwnProjects() {
        projectRepository.save(newProject(1));

        assertThat(projectRepository.findByProjectManagerId(2)).isEmpty();
    }

    /**
     * A saved project can be found by its id, with all values mapped correctly.
     */
    @Test
    void findById_existingProject_returnsProject() {
        projectRepository.save(newProject(1));
        int id = projectRepository.findByProjectManagerId(1).get(0).getId();

        Project found = projectRepository.findById(id).orElseThrow();

        assertThat(found.getTitle()).isEqualTo("Mit Projekt");
        assertThat(found.getStartDate()).isEqualTo(LocalDate.of(2026, 12, 1));
        assertThat(found.getProjectManagerId()).isEqualTo(1);
        assertThat(found.getEndDate()).isNull();
    }

    /**
     * An id that does not exist returns an empty Optional.
     */
    @Test
    void findById_unknownId_returnsEmpty() {
        assertThat(projectRepository.findById(9999)).isEmpty();
    }

    /**
     * A project can be deleted by the project manager who owns it
     */
    @Test void delete_projectOwnedByManager_deletesProject(){
        projectRepository.save(newProject(1));
        int projectId = projectRepository.findByProjectManagerId(1).getFirst().getId();

        int deletedRows = projectRepository.delete(projectId, 1);

        assertThat(deletedRows).isEqualTo(1);
        assertThat(projectRepository.findById(projectId)).isEmpty();
    }

    /**
     * A project manager cannot delete a project owned by another project manager
     */
    @Test
    void delete_projectOwnedByOtherManager_doesNotDeleteProject(){
        projectRepository.save(newProject(1));
        int projectId = projectRepository.findByProjectManagerId(1).get(0).getId();

        int deletedRows = projectRepository.delete(projectId, 2);

        assertThat(deletedRows).isZero();
        assertThat(projectRepository.findById(projectId)).isPresent();
    }

    /**
     * Project is created and saved then updated and checks if changes have been saved by finding the project from the database
     */
    @Test
    void updateProject_existingProject_savedToDatabase() {
        Project project = new Project(1,33,"Skolavning", "Rigtig seje sko", LocalDate.of(2026,12,29), LocalDate.of(2026, 12, 1),
                LocalDate.of(2027, 01, 01), "sharetoken");
        projectRepository.save(project);

        project.setTitle("Lagkagen");
        project.setDescription("Smager meget sødt");
        project.setDeadline(LocalDate.of(2027, 06, 11));
        project.setStartDate(LocalDate.of(2027, 12, 11));


        int rows = projectRepository.update(project, 33);
        Project updated = projectRepository.findById(1).orElseThrow();
        assertThat(rows).isEqualTo(1);
        assertThat(updated.getProjectManagerId()).isEqualTo(33);
        assertThat(updated.getId()).isEqualTo(1);
        assertThat(updated.getTitle()).isEqualTo("Lagkagen");
        assertThat(updated.getDescription()).isEqualTo("Smager meget sødt");
        assertThat(updated.getStartDate()).isEqualTo(LocalDate.of(2027, 12, 11));
        assertThat(updated.getDeadline()).isEqualTo(LocalDate.of(2027, 06, 11));

    }
}
