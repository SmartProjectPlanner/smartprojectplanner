package dk.smartprojectplanner.repository;

import dk.smartprojectplanner.model.ProjectManager;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;

import java.util.Optional;

/**
 * Handles databaseoperations for project managers.
 */
@Repository
public class ProjectManagerRepository {

    private final JdbcTemplate jdbcTemplate;

    /**
     * Creates the repository with access to the database through JdbcTemplate.
     *
     * @param jdbcTemplate handles SQL-queries
     */
    public ProjectManagerRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    /**
     * Selects all emails from database.
     *
     * @return list of emails
     */
    public List<String> emailExists() {
        String sql = """
                SELECT email
                FROM project_manager
                """;

        return jdbcTemplate.query(sql, (rs, rowNum) -> rs.getString("email"));
    }

    /**
     * Saves a project manager in the database.
     *
     * @param projectManager object variable from service class
     * @param hashedPassword hashed password from service class
     * @return number of rows affected, a 1 if inserted successfully, 0 if it was unsuccessful
     */
    public int save(ProjectManager projectManager, String hashedPassword) {
        String sql = """
               INSERT INTO project_manager (name, email, password)
               VALUES(?,?,?)
               """;

        return jdbcTemplate.update(sql, projectManager.getName(), projectManager.getEmail(), hashedPassword);
    }

    /**
     * Finds a project manager in database with id.
     *
     * @param id project manager id from service class
     * @return project manager object with selected id or if exception happen return null
     */
    public Optional<ProjectManager> findById(int id) {
        String sql = """
                SELECT *
                FROM project_manager
                WHERE id = ?;
                """;

        List<ProjectManager> projectManager =  jdbcTemplate.query(sql, new BeanPropertyRowMapper<>(ProjectManager.class), id);

        return projectManager.stream().findFirst();
    }

    /**
     * Finds a project manager by their e-mail.
     *
     * @param email the e-mail address that's being searched for
     * @return an Optional with the ProjectManager, if the e-mail doesn't exist then return an empty Optional
     */
    public Optional<ProjectManager> findByEmail(String email) {
        List<ProjectManager> projectManagers = jdbcTemplate.query(
            """
            SELECT id, name, email, password
            FROM project_manager
            WHERE email = ?
            """,
                new BeanPropertyRowMapper<>(ProjectManager.class),
                email
        );
        return projectManagers.stream().findFirst();
    }
}