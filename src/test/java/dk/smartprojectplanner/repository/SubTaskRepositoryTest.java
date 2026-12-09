package dk.smartprojectplanner.repository;


import dk.smartprojectplanner.model.SubTask;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.jdbc.Sql;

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

    public SubTask validSubTask() {
        SubTask subTask = new SubTask();
        subTask.setId(3);
        subTask.setTaskId(3);
        subTask.setTitle("Stor opgave");
        subTask.setDescription("Beskrivelsen");
        subTask.setDone(false);
        return subTask;
    }

    @Test
    void saveSubTask_valid_subTaskCanBeFoundAgain() {

        // lave liste der kan finde subtask først
    }


}
