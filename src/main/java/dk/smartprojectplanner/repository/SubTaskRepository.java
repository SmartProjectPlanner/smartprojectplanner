package dk.smartprojectplanner.repository;

import dk.smartprojectplanner.model.SubTask;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.scheduling.config.Task;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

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
               VALUES(?, ?, ?, ?)
               """;
        return jdbcTemplate.update(sql, subTask.getTaskId(), subTask.getTitle(), subTask.getDescription(), subTask.getDone());
    }

    /**
     * Receives taskId when the service class calls this methods and sends a sql query to our database
     * to select all subtasks belonging to that id
     *
     * @param taskId the argument of the taskId, used for the WHERE clause
     * @return list of subtasks
     */
    public List<SubTask> findAllById(int taskId) {
        String sql = """
                SELECT * 
                FROM subtask
                WHERE task_id = ?;
                """;

        return jdbcTemplate.query(sql, new BeanPropertyRowMapper<>(SubTask.class), taskId);
    }

    /**
     * Receives subtask object when service calls this method and sends a sql query to our database
     * to update the subtask table where the row matches the id
     *
     * @param subTask the object of a subtask
     * @return number of rows affected
     */
    public int update(SubTask subTask, int subTaskId) {
        String sql = """
                UPDATE subtask
                SET title = ?, description = ?, done = ?
                WHERE id = ? 
                """;

        return jdbcTemplate.update(sql, subTask.getTitle(), subTask.getDescription(), subTask.getDone(), subTaskId);
    }

    /**
     * Receives subtask by its id when service calls this method and send a sql query to our database to read the subtask row with
     * that subtask id
     *
     * @param subTaskId id of the subtask, originally came from controller endpoint URL
     * @return optional that either has a subtask or nothing
     */
    public Optional<SubTask> findSubTaskById(int subTaskId) {
        String sql = """
                SELECT *
                FROM subtask
                WHERE id = ?
                """;
        List<SubTask> subtasks = jdbcTemplate.query(sql, new BeanPropertyRowMapper<>(SubTask.class), subTaskId);

        return subtasks.stream().findFirst();
    }

    /**
     *  Receives subtask object when service calls this method and send a sql query to our database to delete the subtask row with
     *  that subtask id
     *
     * @param subTaskId id of the subtask
     * @return number of rows affected
     */
    public int delete(int subTaskId) {
        String sql = """
                DELETE FROM subtask
                WHERE id = ? 
                """;
        return jdbcTemplate.update(sql, subTaskId);

    }

}
