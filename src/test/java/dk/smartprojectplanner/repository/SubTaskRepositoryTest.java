package dk.smartprojectplanner.repository;


import dk.smartprojectplanner.model.Project;
import dk.smartprojectplanner.model.SubTask;
import dk.smartprojectplanner.model.Task;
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
 * Integration tests for SubTaskRepository against H2 database
 */
@SpringBootTest
@ActiveProfiles("test")
@Sql(scripts = "classpath:h2init.sql", executionPhase = BEFORE_TEST_METHOD)
public class SubTaskRepositoryTest {

    @Autowired
    private SubTaskRepository subTaskRepository;

    @Autowired
    private TaskRepository taskRepository;

    @Autowired
    private ProjectRepository projectRepository;

    public SubTask validSubTask(int taskId) {
        SubTask subTask = new SubTask();
        subTask.setId(1);
        subTask.setTaskId(taskId);
        subTask.setTitle("lille delopgave");
        subTask.setDescription("lille beskrivelsen");
        subTask.setDone(false);
        return subTask;
    }

    private Task validTask(int projectId) {
        Task task = new Task();
        task.setId(1);
        task.setProjectId(projectId);
        task.setTitle("Stor Opgave");
        task.setDescription("Stor Beskrivelse");
        task.setTimeEstimate(4);
        task.setStartDate(LocalDate.of(2030, 12, 30));
        return task;
    }

    private Project validProject() {
        Project project = new Project();
        project.setId(1);
        project.setProjectManagerId(1);
        project.setTitle("Et projekt");
        project.setDescription("Beksrivelse");
        project.setStartDate(LocalDate.of(2030, 6, 1));
        project.setDeadline(LocalDate.of(2030, 12, 1));
        return project;
    }

    /**
     * saves a valid task and retrieves it from the database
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
        assertThat(saved.getTitle()).isEqualTo("lille delopgave");
        assertThat(saved.getDescription()).isEqualTo("lille beskrivelsen");
        assertThat(saved.getDone()).isEqualTo(false);
    }


    /**
     * saves a subtask to the database, changes values and updates it
     */
    @Test
    void updateSubTask_valid_subTaskCanBeFoundAgain() {

        Project project = validProject();
        projectRepository.save(project);

        Task task = validTask(project.getId());
        taskRepository.save(task);

        SubTask subTask = validSubTask(task.getId());
        subTaskRepository.save(subTask);

        subTask.setTitle("Ny title");
        subTask.setDescription("Ny beskrivelse");
        subTask.setDone(true);

        int rows = subTaskRepository.update(subTask, subTask.getId());

        SubTask found = subTaskRepository.findSubTaskById(subTask.getId()).orElseThrow();
        assertThat(rows).isEqualTo(1);
        assertThat(found.getTitle()).isEqualTo("Ny title");
        assertThat(found.getDescription()).isEqualTo("Ny beskrivelse");
        assertThat(found.getDone()).isEqualTo(true);
        assertThat(found.getId()).isEqualTo(subTask.getId());
        assertThat(found.getTaskId()).isEqualTo(task.getId());
    }

    /**
     * Deletes subtask from database with its id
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
