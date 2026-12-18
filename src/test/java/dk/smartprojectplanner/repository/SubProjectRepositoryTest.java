package dk.smartprojectplanner.repository;

import dk.smartprojectplanner.model.Project;
import dk.smartprojectplanner.model.SubProject;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.context.jdbc.Sql.ExecutionPhase.BEFORE_TEST_METHOD;

/**
 * Integration test for SubProjectRepository against an in-memory H2 database.
 * The schema and two project managers are created by h2init.sql before each test.
 * A subproject needs an existing project, so a helper creates one first.
 */
@SpringBootTest
@ActiveProfiles("test")
@Transactional
@Sql(scripts = "classpath:h2init.sql", executionPhase = BEFORE_TEST_METHOD)
public class SubProjectRepositoryTest {

    @Autowired
    private SubProjectRepository subProjectRepository;

    @Autowired
    private ProjectRepository projectRepository;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    //----testData----

    /**
     * Saves a project owned by project manager 1 and returns its id.
     * save() only returns the number of rows, so the id is read with MAX(id).
     *
     * @return the id of the project that was just saved
     */
    private int createProject() {
        Project project = new Project();
        project.setProjectManagerId(1);
        project.setTitle("My Project");
        project.setDescription("A Description");
        project.setStartDate(LocalDate.of(2026, 12, 1));
        project.setDeadline(LocalDate.of(2026, 12, 31));
        projectRepository.save(project);
        return jdbcTemplate.queryForObject("SELECT MAX(id) FROM project", Integer.class);
    }

    /**
     * Builds a subproject in the given project.
     *
     * @param projectId the id of an existing project
     * @param title     the title of the subproject
     * @param start     the start date of the subproject
     * @return          a subproject ready to be saved
     */
    private SubProject newSubProject(int projectId, String title, LocalDate start) {
        SubProject subProject = new SubProject();
        subProject.setProjectId(projectId);
        subProject.setTitle(title);
        subProject.setDescription("A Description");
        subProject.setStartDate(start);
        subProject.setEndDate(LocalDate.of(2026, 12, 31));
        return subProject;
    }

    //----save----

    /**
     * A saved subproject can be read back with the same values and a generated id.
     */
    @Test
    void save_validSubProject_canBeFoundAgain() {
        int projectId = createProject();

        int rows = subProjectRepository.save(newSubProject(projectId, "My Subproject", LocalDate.of(2026, 12, 5)));

        List<SubProject> found = subProjectRepository.findByProjectId(projectId);
        assertThat(rows).isEqualTo(1);
        assertThat(found).hasSize(1);
        assertThat(found.get(0).getId()).isPositive();
        assertThat(found.get(0).getProjectId()).isEqualTo(projectId);
        assertThat(found.get(0).getTitle()).isEqualTo("My Subproject");
        assertThat(found.get(0).getDescription()).isEqualTo("A Description");
        assertThat(found.get(0).getStartDate()).isEqualTo(LocalDate.of(2026, 12, 5));
        assertThat(found.get(0).getEndDate()).isEqualTo(LocalDate.of(2026, 12, 31));
    }

    //----findById----

    /**
     * findById returns the subproject when it exists.
     */
    @Test
    void findById_existingSubProject_returnsIt() {
        int projectId = createProject();
        subProjectRepository.save(newSubProject(projectId, "My Subproject", LocalDate.of(2026, 12, 5)));
        int id = jdbcTemplate.queryForObject("SELECT MAX(id) FROM subproject", Integer.class);

        Optional<SubProject> found = subProjectRepository.findById(id);

        assertThat(found).isPresent();
        assertThat(found.get().getTitle()).isEqualTo("My Subproject");
    }

    /**
     * findById returns an empty Optional when no subproject has that id.
     */
    @Test
    void findById_unknownId_returnsEmpty() {
        assertThat(subProjectRepository.findById(9999)).isEmpty();
    }

    //----findByProjectId----

    /**
     * findByProjectId returns the subprojects ordered by start date, and only the ones in that project.
     */
    @Test
    void findByProjectId_returnsOrderedByStartDateAndOnlyFromThatProject() {
        int projectId = createProject();
        int otherProjectId = createProject();
        subProjectRepository.save(newSubProject(projectId, "Later", LocalDate.of(2026, 12, 20)));
        subProjectRepository.save(newSubProject(projectId, "Earlier", LocalDate.of(2026, 12, 2)));
        subProjectRepository.save(newSubProject(otherProjectId, "Second Project", LocalDate.of(2026, 12, 3)));

        List<SubProject> found = subProjectRepository.findByProjectId(projectId);

        assertThat(found).extracting(SubProject::getTitle).containsExactly("Earlier", "Later");
    }

    /**
     * A project without subprojects gives an empty list, not null.
     */
    @Test
    void findByProjectId_noSubProjects_returnsEmptyList() {
        int projectId = createProject();

        assertThat(subProjectRepository.findByProjectId(projectId)).isEmpty();
    }

    //----update----

    /**
     * update changes title, description and dates, but not the project.
     */
    @Test
    void update_existingSubProject_changesValues() {
        int projectId = createProject();
        subProjectRepository.save(newSubProject(projectId, "Old", LocalDate.of(2026, 12, 5)));
        int id = jdbcTemplate.queryForObject("SELECT MAX(id) FROM subproject", Integer.class);
        SubProject changed = newSubProject(projectId, "New", LocalDate.of(2026, 12, 8));
        changed.setId(id);
        changed.setDescription("New Description");
        changed.setEndDate(LocalDate.of(2026, 12, 25));

        int rows = subProjectRepository.update(changed);

        SubProject found = subProjectRepository.findById(id).orElseThrow();
        assertThat(rows).isEqualTo(1);
        assertThat(found.getTitle()).isEqualTo("New");
        assertThat(found.getDescription()).isEqualTo("New Description");
        assertThat(found.getStartDate()).isEqualTo(LocalDate.of(2026, 12, 8));
        assertThat(found.getEndDate()).isEqualTo(LocalDate.of(2026, 12, 25));
        assertThat(found.getProjectId()).isEqualTo(projectId);
    }

    //----delete----

    /**
     * delete removes the subproject, and gives 0 rows for an id that does not exist.
     */
    @Test
    void delete_existingSubProject_removesIt() {
        int projectId = createProject();
        subProjectRepository.save(newSubProject(projectId, "My Subproject", LocalDate.of(2026, 12, 5)));
        int id = jdbcTemplate.queryForObject("SELECT MAX(id) FROM subproject", Integer.class);

        int rows = subProjectRepository.delete(id);

        assertThat(rows).isEqualTo(1);
        assertThat(subProjectRepository.findById(id)).isEmpty();
        assertThat(subProjectRepository.delete(id)).isEqualTo(0);
    }

    /**
     * Deleting a subproject also deletes its tasks (ON DELETE CASCADE), but not the project.
     */
    @Test
    void delete_subProjectWithTasks_deletesTheTasksToo() {
        int projectId = createProject();
        subProjectRepository.save(newSubProject(projectId, "My Subproject", LocalDate.of(2026, 12, 5)));
        int id = jdbcTemplate.queryForObject("SELECT MAX(id) FROM subproject", Integer.class);
        jdbcTemplate.update(
                "INSERT INTO task (project_id, subproject_id, title, time_estimate, start_date) VALUES (?,?,?,?,?)",
                projectId, id, "Task", 8, LocalDate.of(2026, 12, 10));

        subProjectRepository.delete(id);

        Integer tasks = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM task WHERE subproject_id = ?", Integer.class, id);
        Integer projects = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM project WHERE id = ?", Integer.class, projectId);
        assertThat(tasks).isEqualTo(0);
        assertThat(projects).isEqualTo(1);
    }
}