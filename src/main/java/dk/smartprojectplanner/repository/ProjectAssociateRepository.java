package dk.smartprojectplanner.repository;

import dk.smartprojectplanner.model.Associate;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repository handling database access for the associates on projects.
 * Uses JdbcTemplate to run SQL against the database.
 */
@Repository
public class ProjectAssociateRepository {

    private final JdbcTemplate jdbcTemplate;

    /**
     * Creates the repository.
     *
     * @param jdbcTemplate used to run SQL against the database
     */
    public ProjectAssociateRepository(JdbcTemplate jdbcTemplate){
        this.jdbcTemplate = jdbcTemplate;
    }

    /**
     * Used to assign an associate to a project.
     *
     * @param projectId the project objects id
     * @param associateId the associate objects id
     */
    public void assign(int projectId, int associateId){
        String sql = "INSERT INTO project_associate (project_id, associate_id) VALUES (?,?)";
        jdbcTemplate.update(sql, projectId, associateId);

    }

    /**
     * Used to remove an associate from a project.
     *
     * @param projectId the project objects id
     * @param associateId the associate objects id
     * @return returns true if one or more rows are updated, else return false
     */
    public boolean unassign(int projectId, int associateId){
        String sql = "DELETE FROM project_associate WHERE project_id = ? AND associate_id = ?";
        return jdbcTemplate.update(sql, projectId, associateId) > 0;
    }

    /**
     * Checks if an associate is assigned to a project.
     *
     * @param projectId the project objects id
     * @param associateId the associate objects id
     * @return true if the count is not null and more than 0
     */
    public boolean isAssigned(int projectId, int associateId){

        String sql = "SELECT COUNT(*) FROM project_associate WHERE project_id = ? AND associate_id = ?";

        int count = jdbcTemplate.queryForObject(sql, int.class, projectId, associateId);

        return count > 0;
    }

    /**
     * Used to find associates assigned to a specific project.
     *
     * @param projectId the project objects id
     * @return returns a list of associates from a specific project
     */
    public List<Associate> findAssociatesByProjectId(int projectId) {

        String sql = """
                SELECT associate.*
                FROM associate
                INNER JOIN project_associate
                    ON project_associate.associate_id = associate.id
                WHERE project_associate.project_id = ?
                """;

        return jdbcTemplate.query(sql, new BeanPropertyRowMapper<>(Associate.class), projectId);
    }
}