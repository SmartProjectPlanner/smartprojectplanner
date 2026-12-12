package dk.smartprojectplanner.repository;

import dk.smartprojectplanner.model.Associate;
import dk.smartprojectplanner.model.Task;
import dk.smartprojectplanner.model.TaskAssignment;
import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Handles database operations for the connection between tasks and associates, for the joined table task_associates.
 */
@Repository
public class TaskAssignmentRepository {

    private final JdbcTemplate jdbcTemplate;

    /**
     * Creates the repository with access to the database through JdbcTemplate
     * @param jdbcTemplate handles SQL-queries
     */
    public TaskAssignmentRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    /**
     * Assigns an associate to a task with a number of planned hours per day.
     * @param taskId id of the task
     * @param associateId id of the associate
     * @param plannedHoursPerDay hours per day the associate is planned to work on the task
     */
    public void assign(int taskId, int associateId, double plannedHoursPerDay) {
        String sql = """
                INSERT INTO task_assignment (task_id, associate_id, planned_hours_per_day)
                VALUES (?, ?, ?)
                """;
        jdbcTemplate.update(sql, taskId, associateId, plannedHoursPerDay);
    }

    /**
     * Removes an associate from a task.
     * @param taskId id of the task
     * @param associateId id of the associate
     * @return true if an assignment was removed, false if the associate was not assigned to the task
     */
    public boolean unassign(int taskId, int associateId) {
        String sql = "DELETE FROM task_assignment WHERE task_id = ? AND associate_id = ?";
        return jdbcTemplate.update(sql, taskId, associateId) > 0;
    }

    /**
     * Checks if an associate is assigned to a task.
     * @param taskId id of the task
     * @param associateId id of the associate
     * @return true if the associate is assigned to the task
     */
    public boolean isAssigned(int taskId, int associateId) {
        String sql = "SELECT COUNT(*) FROM task_assignment WHERE task_id = ? AND associate_id = ?";

        // COUNT(*) always returns exactly one row with a number, so the result can not be null
        int count = jdbcTemplate.queryForObject(sql, int.class, taskId, associateId);

        return count > 0;
    }

    /**
     * Finds the associates assigned to a task.
     * @param taskId id of the task
     * @return a list of the associates, empty if no one is assigned
     */
    public List<Associate> findAssociatesByTaskId(int taskId) {
        String sql = """
                SELECT associate.*
                FROM associate
                INNER JOIN task_assignment
                    ON task_assignment.associate_id = associate.id
                WHERE task_assignment.task_id = ?
                """;

        return jdbcTemplate.query(sql, new BeanPropertyRowMapper<>(Associate.class), taskId);
    }

    /**
     * Finds the assignments of a task, each with the associate and the planned hours per day.
     * The rows are mapped by hand, because TaskAssignment contains an Associate object.
     * @param taskId id of the task
     * @return a list of assignments, empty if no one is assigned
     */
    public List<TaskAssignment> findAssignmentsByTaskId(int taskId) {
        String sql = """
                SELECT associate.id, associate.name, associate.email, associate.working_hours_per_day,
                       task_assignment.planned_hours_per_day
                FROM task_assignment
                INNER JOIN associate
                    ON task_assignment.associate_id = associate.id
                WHERE task_assignment.task_id = ?
                """;

        return jdbcTemplate.query(sql, (rs, rowNum) -> {
            Associate associate = new Associate(
                    rs.getInt("id"),
                    rs.getString("name"),
                    rs.getString("email"),
                    rs.getDouble("working_hours_per_day"));

            return new TaskAssignment(associate, rs.getDouble("planned_hours_per_day"));
        }, taskId);
    }

    /**
     * Changes the planned hours per day for an associate on a task.
     * @param taskId id of the task
     * @param associateId id of the associate
     * @param plannedHoursPerDay the new number of planned hours per day
     * @return true if an assignment was updated, false if the associate is not assigned to the task
     */
    public boolean updatePlannedHours(int taskId, int associateId, double plannedHoursPerDay) {
        String sql = """
                UPDATE task_assignment
                SET planned_hours_per_day = ?
                WHERE task_id = ? AND associate_id = ?
                """;

        return jdbcTemplate.update(sql, plannedHoursPerDay, taskId, associateId) > 0;
    }

    /**
     * Finds the tasks an associate is assigned to that are not done yet.
     * @param associateId id of the associate
     * @return a list of tasks, empty if the associate has no unfinished tasks
     */
    public List<Task> findUnfinishedTasksByAssociateId(int associateId) {
        String sql = """
                SELECT task.*
                FROM task
                INNER JOIN task_assignment
                    ON task.id = task_assignment.task_id
                WHERE task_assignment.associate_id = ?
                  AND task.done = FALSE
                """;

        return jdbcTemplate.query(sql, new BeanPropertyRowMapper<>(Task.class), associateId);
    }

    /**
     * Finds the planned hours per day for an associate on a task.
     * @param taskId id of the task
     * @param associateId id of the associate
     * @return the planned hours per day, or 0 if the associate is not assigned to the task
     */
    public double findPlannedHoursPerDay(int taskId, int associateId) {
        String sql = """
                SELECT planned_hours_per_day
                FROM task_assignment
                WHERE task_id = ? AND associate_id = ?
                """;

        List<Double> hours = jdbcTemplate.queryForList(sql, Double.class, taskId, associateId);
        if (hours.isEmpty()) {
            return 0;
        }
        return hours.get(0);
    }

    /**
     * Adds up the planned hours per day of an associate on all tasks that are not done.
     *
     * @param associateId id of the associate
     * @return the total planned hours per day, 0 if the associate has no unfinished tasks
     */
    public double findTotalPlannedHoursPerDay(int associateId) {
        String sql = """
            SELECT COALESCE(SUM(task_assignment.planned_hours_per_day), 0)
            FROM task_assignment
            INNER JOIN task ON task_assignment.task_id = task.id
            WHERE task_assignment.associate_id = ?
              AND task.done = FALSE
            """;

        return jdbcTemplate.queryForObject(sql, Double.class, associateId);
    }
}