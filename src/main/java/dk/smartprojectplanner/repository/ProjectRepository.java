package dk.smartprojectplanner.repository;

import dk.smartprojectplanner.model.Associate;
import dk.smartprojectplanner.model.Project;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

/**
 * Data access for the project table, using JdbcTemplate.
 */
@Repository
public class ProjectRepository {

    private final JdbcTemplate jdbcTemplate;

    /**
     * Creates the repository.
     *
     * @param jdbcTemplate the JdbcTemplate used to run SQL against the database
     */
    public ProjectRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    /**
     * Inserts a new project into the project table. The variable id is generated
     * by the database and the other two variables end date and share token are left null
     *
     * @param project the project to save, with project manager id, title, description,
     *                deadline and start date
     * @return the number of rows inserted, 1 on success
     */
    public int save(Project project) {
        String sql = "INSERT INTO project (project_manager_id, title, description, deadline, start_date) " +
                "VALUES (?,?,?,?,?)";
        return jdbcTemplate.update(sql, project.getProjectManagerId(), project.getTitle(),
                project.getDescription(), project.getDeadline(), project.getStartDate());
    }

    /**
     * Finds all projects owned by the given project manager.
     *
     * @param projectManagerId the id of the project manager
     * @return the projects of that manager, or an empty list if there are none
     */
    public List<Project> findByProjectManagerId(int projectManagerId) {
        String sql = "SELECT * FROM project WHERE project_manager_id = ?";
        return jdbcTemplate.query(sql, new BeanPropertyRowMapper<>(Project.class), projectManagerId);
    }

    /**
     * Finds a project in the database by id.
     *
     * @param   id the id of the project
     * @return  the project with that id, or an empty Optional if no project belongs to that id
     */
    public Optional<Project> findById(int id) {
        String sql = "SELECT * FROM project WHERE id = ?";

        List<Project> projects = jdbcTemplate.query(
                sql,
                new BeanPropertyRowMapper<>(Project.class),
                id
        );

        return projects.stream().findFirst();
    }

    /**
     * Deletes a project if it belongs to the project manager
     *
     * @param projectId the id of the project to delete
     * @param projectManagerId the id of the project manager who owns the project
     * @return the number of deleted rows. 1 if deleted and 0 if no matching project was found
     */
    public int delete(int projectId, int projectManagerId) {
        String sql = """
                DELETE FROM project
                WHERE id = ? AND project_manager_id = ?
                """;
        return jdbcTemplate.update(sql, projectId, projectManagerId);
    }

    /**
     * Sends SQL query to database to update tables rows of edited project
     *
     * @param project the object that contains attributes of the newly edited project
     * @param projectManagerId the id of the project manager who owns the project
     * @return the number of updated rows. 1 if updated and 0 if no row was updated
     */

    public int update(Project project, int projectManagerId) {

        String sql = """
                UPDATE project
                SET title = ?, description = ?, start_date = ?, deadline = ?
                WHERE id = ? AND project_manager_id = ?
                """;

        return jdbcTemplate.update(sql, project.getTitle(), project.getDescription(), project.getStartDate(), project.getDeadline(), project.getId(), projectManagerId);
    }


}