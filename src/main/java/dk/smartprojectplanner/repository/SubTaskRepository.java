package dk.smartprojectplanner.repository;

import dk.smartprojectplanner.model.SubTask;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

/**
 * This repository class handles communication to our database.
 */
@Repository
public class SubTaskRepository {

    /**
     * A variable of a spring boot class that can perform sql queries
     */
    private final JdbcTemplate jdbcTemplate;

    /**
     * Constructor initializes the jdbcTemplate dependency, object is created and managed by spring
     *
     * @param jdbcTemplate instance of jdbcTemplate
     */
    public SubTaskRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    /**
     * Receives subtask object when the service class calls this method and sends a sql query to our database
     * to insert a subtask
     *
     * @param subTask the argument of a subTask with filled out attributes
     * @return number of rows affected, 1 = successful insert or 0 = failed insert
     */
    public int save(SubTask subTask) {
        String sql = """
               INSERT INTO subtask(task_id, title, description, done)
               VALUES(?, ?, ?, ?, ?)
               """;
        return jdbcTemplate.update(sql, subTask.getTaskId(), subTask.getTitle(), subTask.getDescription(), subTask.getDone());
    }

}
