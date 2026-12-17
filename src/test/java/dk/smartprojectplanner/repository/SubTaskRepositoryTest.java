package dk.smartprojectplanner.repository;


import dk.smartprojectplanner.model.Project;
import dk.smartprojectplanner.model.SubTask;
import dk.smartprojectplanner.model.Task;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.context.jdbc.Sql.ExecutionPhase.BEFORE_TEST_METHOD;

/**
 * Integration tests for SubTaskRepository against H2 database
 */
@SpringBootTest
@ActiveProfiles("test")
@Transactional
@Sql(scripts = "classpath:h2init.sql", executionPhase = BEFORE_TEST_METHOD)
public class SubTaskRepositoryTest {

    @Autowired
    private SubTaskRepository subTaskRepository;

    @Autowired
    private TaskRepository taskRepository;

    @Autowired
    private ProjectRepository projectRepository;

    //----testData----

    /**
     * Creates a valid subtask to use as test data.
     *
     * @param taskId the id of the task the subtask belongs to
     * @return       a subtask with an id, a title and a description, marked as not done
     */
    public SubTask validSubTask(int taskId) {
        SubTask subTask = new SubTask();
        subTask.setId(1);
        subTask.setTaskId(taskId);
        subTask.setTitle("Small Subtask");
        subTask.setDescription("Little Description");
        subTask.setDone(false);
        return subTask;
    }

    /**
     * Creates a valid task to use as test data.
     *
     * @param projectId the id of the project the task belongs to
     * @return          a task with an id, a title, a description, a time estimate of 4 hours and a start date
     */
    private Task validTask(int projectId) {
        Task task = new Task();
        task.setId(1);
        task.setProjectId(projectId);
        task.setTitle("Big Task");
        task.setDescription("Big Description");
        task.setTimeEstimate(4);
        task.setStartDate(LocalDate.of(2030, 12, 30));
        return task;
    }

    /**
     * Creates a valid project to use as test data.
     *
     * @return a project with an id, a project manager id, a title, a description, a start date and a deadline
     */
    private Project validProject() {
        Project project = new Project();
        project.setId(1);
        project.setProjectManagerId(1);
        project.setTitle("A project");
        project.setDescription("A Description");
        project.setStartDate(LocalDate.of(2030, 6, 1));
        project.setDeadline(LocalDate.of(2030, 12, 1));
        return project;
    }

    //----savesSubTask----

    /**
     * Saves a valid task and retrieves it from the database.
     */
    @Test
    void saveSubTask_valid_subTaskCanBeFoundAgain() {

        Project project = validProject();
        projectRepository.save(project);

        Task task = validTask(project.getId());
        taskRepository.save(task);

        SubTask subTask = validSubTask(task.getId());

        int rows = subTaskRepository.save(subTask);

        List<SubTask> subTasks = subTaskRepository.findAllById(task.getId());

        assertThat(rows).isEqualTo(1);
        assertThat(subTasks).hasSize(1);
        SubTask saved = subTasks.get(0);
        assertThat(saved.getTitle()).isEqualTo("Small Subtask");
        assertThat(saved.getDescription()).isEqualTo("Little Description");
        assertThat(saved.getDone()).isEqualTo(false);
    }

    //----updateSubTask----

    /**
     * Saves a subtask to the database, changes values and updates it.
     */
    @Test
    void updateSubTask_valid_subTaskCanBeFoundAgain() {

        Project project = validProject();
        projectRepository.save(project);

        Task task = validTask(project.getId());
        taskRepository.save(task);

        SubTask subTask = validSubTask(task.getId());
        subTaskRepository.save(subTask);

        subTask.setTitle("New Title");
        subTask.setDescription("New Description");
        subTask.setDone(true);

        int rows = subTaskRepository.update(subTask, subTask.getId());

        SubTask found = subTaskRepository.findSubTaskById(subTask.getId()).orElseThrow();
        assertThat(rows).isEqualTo(1);
        assertThat(found.getTitle()).isEqualTo("New Title");
        assertThat(found.getDescription()).isEqualTo("New Description");
        assertThat(found.getDone()).isEqualTo(true);
        assertThat(found.getId()).isEqualTo(subTask.getId());
        assertThat(found.getTaskId()).isEqualTo(task.getId());
    }

    //----deleteSubTask----

    /**
     * Deletes subtask from database with its id.
     */
    @Test
    void deleteSubTask_valid_canNotBeFoundAgain() {

        Project project = validProject();
        projectRepository.save(project);

        Task task = validTask(project.getId());
        taskRepository.save(task);

        SubTask subTask = validSubTask(task.getId());
        subTaskRepository.save(subTask);

        int rows = subTaskRepository.delete(subTask.getId());

        assertThat(rows).isEqualTo(1);
        assertThat(subTaskRepository.findSubTaskById(subTask.getId())).isEmpty();
        assertThat(subTaskRepository.delete(subTask.getId())).isEqualTo(0);
    }
}