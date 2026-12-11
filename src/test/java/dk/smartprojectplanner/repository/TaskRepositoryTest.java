package dk.smartprojectplanner.repository;


import dk.smartprojectplanner.model.Project;
import dk.smartprojectplanner.model.Task;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.jdbc.Sql;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.context.jdbc.Sql.ExecutionPhase.BEFORE_TEST_METHOD;


/**
 * Integration test for TaskRepository against an in-memory H2 database.
 * The schema and two project managers are created by h2init.sql before each test.
 * A task needs an existing project (and optionally a subproject),
 * so the helper methods create those first.
 */
@SpringBootTest
@ActiveProfiles("test")
@Sql(scripts = "classpath:h2init.sql", executionPhase = BEFORE_TEST_METHOD)
class TaskRepositoryTest {

    @Autowired
    private TaskRepository taskRepository;

    @Autowired
    private ProjectRepository projectRepository;

    @Autowired
    private JdbcTemplate jdbcTemplate;


    /**
     * Builds a task in the given project, with no subproject and not done.
     * subprojectId is left null on purpose - tests that need one set it themselves.
     *
     * @param projectId the id of an existing project
     * @return          a task ready to be saved
     */
    private Task newTask(int projectId) {
        Task task = new Task();
        task.setProjectId(projectId);
        task.setTitle("Min Opgave");
        task.setDescription("En Beskrivelse");
        task.setTimeEstimate(8);
        task.setStartDate(LocalDate.of(2026, 12, 10));
        return task;
    }

    /**
     * Saves a project owned by project manager 1 and returns its id.
     * A task needs an existing project (foreign key), so tests create one first.
     * save() only returns the number of rows, not the generated id, so the id is read
     * with MAX(id). The newest row has the highest auto-increment id, which stays correct
     * when a test creates more than one project. The test database is reset before each test.
     *
     * @return  the id of the project that was just saved
     */
    private int createProject() {
        Project project = new Project();
        project.setProjectManagerId(1);
        project.setTitle("Mit Projekt");
        project.setDescription("En Beskrivelse");
        project.setStartDate(LocalDate.of(2026, 12, 1));
        project.setDeadline(LocalDate.of(2026, 12, 31));
        projectRepository.save(project);
        return jdbcTemplate.queryForObject("SELECT MAX(id) FROM project", Integer.class);
    }


    /**
     * Inserts a subproject in the given project and returns its id.
     * There is no SubProjectRepository yet, so JdbcTemplate inserts the row directly.
     * The id is read with MAX(id) for the same reason as in createProject().
     *
     * @param projectId the id of an existing project
     * @return          the id of the subproject that was just inserted
     */
    private int createSubproject(int projectId) {
        jdbcTemplate.update(
                "INSERT INTO subproject (project_id, title, start_date, end_date) VALUES (?,?,?,?)",
                projectId, "Mit Delprojekt", LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 31));
        return jdbcTemplate.queryForObject("SELECT MAX(id) FROM subproject", Integer.class);
    }

    /**
     * A saved task in a subproject can be read back with the same values.
     * The database gives in an id, and done is false because it has not been finished.
     */
    @Test
    void save_taskWithSubproject_canBeFoundAgain() {
        int projectId = createProject();
        int subprojectId = createSubproject(projectId);
        Task task = newTask(projectId);
        task.setSubprojectId(subprojectId);

        int rows = taskRepository.save(task);

        List<Task> tasks = taskRepository.findByProjectId(projectId);
        assertThat(rows).isEqualTo(1);
        assertThat(tasks).hasSize(1);
        Task saved = tasks.get(0);
        assertThat(saved.getTitle()).isEqualTo("Min Opgave");
        assertThat(saved.getDescription()).isEqualTo("En Beskrivelse");
        assertThat(saved.getTimeEstimate()).isEqualTo(8);
        assertThat(saved.getStartDate()).isEqualTo(LocalDate.of(2026, 12, 10));
        assertThat(saved.getSubprojectId()).isEqualTo(subprojectId);
        assertThat(saved.getProjectId()).isEqualTo(projectId);
        assertThat(saved.getId()).isPositive();
        assertThat(saved.isDone()).isFalse();
    }

    /**
     * A saved task without a subproject is saved, and subprojectId is null when read back
     */
    @Test
    void save_taskWithoutSubproject_subprojectIdIsNull() {
        int projectId = createProject();
        Task task = newTask(projectId);

        int rows = taskRepository.save(task);

        List<Task> tasks = taskRepository.findByProjectId(projectId);
        assertThat(rows).isEqualTo(1);
        assertThat(tasks).hasSize(1);
        Task saved = tasks.get(0);
        assertThat(saved.getSubprojectId()).isNull();
        assertThat(saved.getProjectId()).isEqualTo(projectId);
    }

    /**
     * An id that does not exist returns empty instead of throwing
     */
    @Test
    void findById_unknownId_returnsEmpty() {
        assertThat(taskRepository.findById(9999)).isEmpty();
    }

    /**
     * A task that exists can be found by its id
     */
    @Test
    void findById_existingId_returnsTask() {
        int projectId = createProject();
        taskRepository.save(newTask(projectId));
        int taskId = taskRepository.findByProjectId(projectId).get(0).getId();

        Optional<Task> result = taskRepository.findById(taskId);

        assertThat(result).isPresent();
        Task found = result.get();
        assertThat(found.getId()).isEqualTo(taskId);
        assertThat(found.getTitle()).isEqualTo("Min Opgave");
    }

    /**
     * Tasks are only returned for the project they belong to.
     * Project 2's task must not show up when asking for project 1.
     */
    @Test
    void findByProjectId_returnsOnlyThatProjectsTasks() {
        int projectId1 = createProject();
        int projectId2 = createProject();

        Task task1 = newTask(projectId1);
        Task task2 = newTask(projectId2);
        task2.setTitle("En Anden Opgave");
        taskRepository.save(task1);
        taskRepository.save(task2);

        List<Task> tasks = taskRepository.findByProjectId(projectId1);

        assertThat(tasks).hasSize(1);
        assertThat(tasks.get(0).getTitle()).isEqualTo("Min Opgave");
        assertThat(tasks.get(0).getProjectId()).isEqualTo(projectId1);
    }

    /**
     * Tasks are returned ordered by start date, earliest first,
     * no matter in which order they were saved.
     */
    @Test
    void findByProjectId_orderedByStartDate() {
        int projectId = createProject();

        Task task1 = newTask(projectId);
        task1.setTitle("Senere Opgave");
        task1.setStartDate(LocalDate.of(2026, 12, 20));

        Task task2 = newTask(projectId);
        task2.setTitle("Tidligere Opgave");
        task2.setStartDate(LocalDate.of(2026, 12, 15));

        taskRepository.save(task1);
        taskRepository.save(task2);

        List<Task> tasks = taskRepository.findByProjectId(projectId);

        assertThat(tasks).hasSize(2);
        assertThat(tasks.get(0));
        assertThat(tasks.get(1));
    }

    /**
     * Tasks are only returned for the subproject they belong to.
     */
    @Test
    void findBySubprojectId_returnsOnlyThatSubprojectsTasks() {
        int projectId = createProject();
        int subprojectId1 = createSubproject(projectId);
        int subprojectId2 = createSubproject(projectId);

        Task task1 = newTask(projectId);
        task1.setSubprojectId(subprojectId1);

        Task task2 = newTask(projectId);
        task2.setTitle("En Anden Opgave");
        task2.setSubprojectId(subprojectId2);

        taskRepository.save(task1);
        taskRepository.save(task2);

        List<Task> tasks = taskRepository.findBySubprojectId(subprojectId1);

        assertThat(tasks).hasSize(1);
        assertThat(tasks.get(0).getTitle()).isEqualTo("Min Opgave");
        assertThat(tasks.get(0).getSubprojectId()).isEqualTo(subprojectId1);
    }

    /**
     * Tests the method for calculating the total time estimate for a project.
     * This includes tasks directly under the project and tasks under its subprojects
     */
    @Test
    void calculateTotalTimeEstimateByProjectId_includesAllProjectTasks(){
        int projectId = createProject();
        int subprojectId = createSubproject(projectId);

        Task directTask = newTask(projectId);
        directTask.setTimeEstimate(8);

        Task subprojectTask = newTask(projectId);
        subprojectTask.setSubprojectId(subprojectId);
        subprojectTask.setTimeEstimate(12.5);

        taskRepository.save(directTask);
        taskRepository.save(subprojectTask);

        double result = taskRepository.calculateTotalTimeEstimateByProjectId(projectId);

        assertThat(result).isEqualTo(20.5);
    }

    /**
     * Tests the method for calculating the total time estimate for a subproject
     * This includes only the tasks under the specific subproject
     */
    @Test
    void calculateTotalTimeEstimateBySubprojectId_includesOnlyItsTasks(){
        int projectId = createProject();
        int subprojectId1 = createSubproject(projectId);
        int subprojectId2 = createSubproject(projectId);

        Task task1 = newTask(projectId);
        task1.setSubprojectId(subprojectId1);
        task1.setTimeEstimate(8);

        Task task2 = newTask(projectId);
        task2.setSubprojectId(subprojectId2);
        task2.setTimeEstimate(5);

        Task directTask = newTask(projectId);
        directTask.setTimeEstimate(10);

        taskRepository.save(task1);
        taskRepository.save(task2);
        taskRepository.save(directTask);

        double result = taskRepository.calculateTotalTimeEstimateBySubprojectId(subprojectId1);

        assertThat(result).isEqualTo(8.0);
    }

    /**
     * Tests total time estimate calculation for a project without tasks
     */
    @Test
    void calculateTotalTimeEstimateByProjectId_noTasks_returnsZero(){
        int projectId = createProject();

        double result = taskRepository.calculateTotalTimeEstimateByProjectId(projectId);

        assertThat(result).isEqualTo(0.0);
    }

    /**
     * Tests total time estimate calculation for a subproject without tasks
     */
    @Test
    void calculateTotalTimeEstimateBySubprojectId_noTasks_returnsZero(){
        int projectId = createProject();
        int subprojectId = createSubproject(projectId);

        double result = taskRepository.calculateTotalTimeEstimateBySubprojectId(subprojectId);

        assertThat(result).isEqualTo(0.0);
    }

    /**
     * update() writes the new values of a task to the database, including done.
     * The task is read back afterwards to check that every changed field was saved,
     * and that project_id is left as it was.
     */
    @Test
    void update_changesValues() {
        int projectId = createProject();
        int subprojectId = createSubproject(projectId);
        taskRepository.save(newTask(projectId));

        Task task = taskRepository.findByProjectId(projectId).get(0);

        task.setTitle("Ny Titel");
        task.setDescription("Ny Beskrivelse");
        task.setTimeEstimate(4);
        task.setStartDate(LocalDate.of(2026, 12, 20));
        task.setSubprojectId(subprojectId);
        task.setDone(true);

        int rows = taskRepository.update(task);

        Task updated = taskRepository.findById(task.getId()).get();
        assertThat(rows).isEqualTo(1);
        assertThat(updated.getTitle()).isEqualTo("Ny Titel");
        assertThat(updated.getDescription()).isEqualTo("Ny Beskrivelse");
        assertThat(updated.getTimeEstimate()).isEqualTo(4);
        assertThat(updated.getStartDate()).isEqualTo(LocalDate.of(2026, 12, 20));
        assertThat(updated.getProjectId()).isEqualTo(projectId);
        assertThat(updated.getSubprojectId()).isEqualTo(subprojectId);
        assertThat(updated.isDone()).isTrue();
    }

    /**
     * A deleted task can no longer be found
     */
    @Test
    void delete_removesTask() {
        int projectId = createProject();
        taskRepository.save(newTask(projectId));
        int taskId = taskRepository.findByProjectId(projectId).get(0).getId();

        int rows = taskRepository.delete(taskId);

        assertThat(rows).isEqualTo(1);
        assertThat(taskRepository.findById(taskId)).isEmpty();
    }
}
