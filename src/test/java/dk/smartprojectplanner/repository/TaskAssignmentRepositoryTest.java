package dk.smartprojectplanner.repository;

import dk.smartprojectplanner.model.Associate;
import dk.smartprojectplanner.model.Project;
import dk.smartprojectplanner.model.Task;
import dk.smartprojectplanner.model.TaskAssignment;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.springframework.test.context.jdbc.Sql.ExecutionPhase.BEFORE_TEST_METHOD;

/**
 * Integration tests for TaskAssignmentRepository. The tests run against an H2 database that is recreated before each test method.
 */
@SpringBootTest
@ActiveProfiles("test")
@Transactional
@Sql(scripts = "classpath:h2init.sql", executionPhase = BEFORE_TEST_METHOD)
class TaskAssignmentRepositoryTest {

    //Initializing a double planned hours and sets it = 4.0
    private static final double PLANNED_HOURS = 4.0;

    @Autowired
    private TaskAssignmentRepository taskAssignmentRepository;

    @Autowired
    private TaskRepository taskRepository;

    @Autowired
    private ProjectRepository projectRepository;

    @Autowired
    private AssociateRepository associateRepository;

    //----testData----

    /**
     * Saves an associate and returns it again with the id given by the database.
     */
    private Associate saveAssociate(String name, String email) {
        Associate associate = new Associate();
        associate.setName(name);
        associate.setEmail(email);
        associate.setWorkingHoursPerDay(8.0);

        associateRepository.save(associate);

        Optional<Associate> found = associateRepository.findByEmail(email);

        if (found.isEmpty()) {
            throw new IllegalStateException("Associate with email " + email + " was not found");
        }

        return found.get();
    }

    /**
     * Saves a project owned by project manager with id = 1 and returns it with its id.
     */
    private Project saveProject(String title) {
        Project project = new Project();
        project.setProjectManagerId(1);
        project.setTitle(title);
        project.setStartDate(LocalDate.of(2026, 12, 1));
        project.setDeadline(LocalDate.of(2026, 12, 31));
        projectRepository.save(project);

        List<Project> projects = projectRepository.findByProjectManagerId(1);

        for (Project savedProject : projects) {
            if (savedProject.getTitle().equals(title)) {
                return savedProject;
            }
        }
        throw new IllegalArgumentException("The project " + title + " was not found.");
    }

    /**
     * Saves a task on the given project and returns it with its id.
     */
    private Task saveTask(Project project, String title) {
        Task task = new Task();
        task.setProjectId(project.getId());
        task.setTitle(title);
        task.setTimeEstimate(10.0);
        task.setStartDate(LocalDate.of(2026, 12, 5));
        taskRepository.save(task);

        List<Task> tasks = taskRepository.findByProjectId(project.getId());

        for (Task savedTask : tasks) {
            if (savedTask.getTitle().equals(title)) {
                return savedTask;
            }
        }
        throw new IllegalArgumentException("The task " + title + " was not found.");
    }

    //----assign----

    /**
     * An assigned associate can be found on the task again.
     */
    @Test
    void assign_associateCanBeFoundOnTask() {
        Associate associate = saveAssociate("Tester Torsten", "TT@spp.dk");
        Task task = saveTask(saveProject("Projekt 1"), "Task 1");

        taskAssignmentRepository.assign(task.getId(), associate.getId(), PLANNED_HOURS);

        List<Associate> associates = taskAssignmentRepository.findAssociatesByTaskId(task.getId());

        assertThat(associates).extracting(Associate::getEmail).containsExactly("TT@spp.dk");
    }

    /**
     * Two associates can be assigned to the same task.
     */
    @Test
    void assign_twoAssociatesOnSameTask_bothAreFound() {
        Associate first = saveAssociate("Tester Torsten", "TT@spp.dk");
        Associate second = saveAssociate("Leder Lars", "LL@spp.dk");
        Task task = saveTask(saveProject("Projekt 1"), "Task 1");

        taskAssignmentRepository.assign(task.getId(), first.getId(), PLANNED_HOURS);
        taskAssignmentRepository.assign(task.getId(), second.getId(), PLANNED_HOURS);

        assertThat(taskAssignmentRepository.findAssociatesByTaskId(task.getId())).hasSize(2);
    }

    /**
     * The same associate cannot be assigned to the same task twice.
     */
    @Test
    void assign_sameAssociateTwice_throwsException() {
        Associate associate = saveAssociate("Tester Torsten", "TT@spp.dk");
        Task task = saveTask(saveProject("Projekt 1"), "Task 1");
        taskAssignmentRepository.assign(task.getId(), associate.getId(), PLANNED_HOURS);

        assertThrows(DuplicateKeyException.class,
                () -> taskAssignmentRepository.assign(task.getId(), associate.getId(), PLANNED_HOURS));
    }

    /**
     * An unknown task is rejected by the foreign key.
     */
    @Test
    void assign_unknownTask_throwsException() {
        Associate associate = saveAssociate("Tester Torsten", "TT@spp.dk");

        assertThrows(DataIntegrityViolationException.class,
                () -> taskAssignmentRepository.assign(999, associate.getId(), PLANNED_HOURS));
    }

    /**
     * An unknown associate is rejected by the foreign key.
     */
    @Test
    void assign_unknownAssociate_throwsException() {
        Task task = saveTask(saveProject("Projekt 1"), "Task 1");

        assertThrows(DataIntegrityViolationException.class,
                () -> taskAssignmentRepository.assign(task.getId(), 999, PLANNED_HOURS));
    }

    //----findAssociatesByTaskId----

    /**
     * An associate assigned to one task is not returned for another task.
     */
    @Test
    void findAssociatesByTaskId_associateOnOtherTask_isNotReturned() {
        Associate associate = saveAssociate("Tester Torsten", "TT@spp.dk");
        Project project = saveProject("Projekt 1");
        Task task = saveTask(project, "Task 1");
        Task otherTask = saveTask(project, "Task 2");
        taskAssignmentRepository.assign(task.getId(), associate.getId(), PLANNED_HOURS);

        assertThat(taskAssignmentRepository.findAssociatesByTaskId(otherTask.getId())).isEmpty();
    }

    /**
     * An unknown task gives an empty list.
     */
    @Test
    void findAssociatesByTaskId_unknownTask_returnsEmptyList() {
        assertThat(taskAssignmentRepository.findAssociatesByTaskId(999)).isEmpty();
    }

    //----isAssigned-----

    /**
     * isAssigned is false before the associate is assigned and true after the associate is assigned.
     */
    @Test
    void isAssigned_returnsFalseBeforeAndTrueAfterAssign() {
        Associate associate = saveAssociate("Tester Torsten", "TT@spp.dk");
        Task task = saveTask(saveProject("Projekt 1"), "Task 1");

        assertThat(taskAssignmentRepository.isAssigned(task.getId(), associate.getId())).isFalse();

        taskAssignmentRepository.assign(task.getId(), associate.getId(), PLANNED_HOURS);

        assertThat(taskAssignmentRepository.isAssigned(task.getId(), associate.getId())).isTrue();
    }

    /**
     * An associate assigned to one task is not assigned to another task.
     */
    @Test
    void isAssigned_associateOnOtherTask_returnsFalse() {
        Associate associate = saveAssociate("Tester Torsten", "TT@spp.dk");
        Project project = saveProject("Projekt 1");
        Task task = saveTask(project, "Task 1");
        Task otherTask = saveTask(project, "Task 2");
        taskAssignmentRepository.assign(task.getId(), associate.getId(), PLANNED_HOURS);

        assertThat(taskAssignmentRepository.isAssigned(otherTask.getId(), associate.getId())).isFalse();
    }

    //----unassign----

    /**
     * An assigned associate is removed from the task.
     */
    @Test
    void unassign_removesAssociateFromTask() {
        Associate associate = saveAssociate("Tester Torsten", "TT@spp.dk");
        Task task = saveTask(saveProject("Projekt 1"), "Task 1");
        taskAssignmentRepository.assign(task.getId(), associate.getId(), PLANNED_HOURS);

        boolean removed = taskAssignmentRepository.unassign(task.getId(), associate.getId());

        assertThat(removed).isTrue();
        assertThat(taskAssignmentRepository.isAssigned(task.getId(), associate.getId())).isFalse();
    }

    /**
     * Removing an associate who is not on the task returns false.
     */
    @Test
    void unassign_associateNotOnTask_returnsFalse() {
        Associate associate = saveAssociate("Tester Torsten", "TT@spp.dk");
        Task task = saveTask(saveProject("Projekt 1"), "Task 1");

        assertThat(taskAssignmentRepository.unassign(task.getId(), associate.getId())).isFalse();
    }

    /**
     * Only the chosen associate is removed, the other stays on the task.
     */
    @Test
    void unassign_onlyRemovesTheChosenAssociate() {
        Associate first = saveAssociate("Tester Torsten", "TT@spp.dk");
        Associate second = saveAssociate("Leder Lars", "LL@spp.dk");
        Task task = saveTask(saveProject("Projekt 1"), "Task 1");
        taskAssignmentRepository.assign(task.getId(), first.getId(), PLANNED_HOURS);
        taskAssignmentRepository.assign(task.getId(), second.getId(), PLANNED_HOURS);

        taskAssignmentRepository.unassign(task.getId(), first.getId());

        assertThat(taskAssignmentRepository.isAssigned(task.getId(), first.getId())).isFalse();
        assertThat(taskAssignmentRepository.isAssigned(task.getId(), second.getId())).isTrue();
    }

    //----findAssignmentsByTaskId----

    /**
     * The assignment contains both the associate and the planned hours.
     */
    @Test
    void findAssignmentsByTaskId_returnsAssociateAndPlannedHours() {
        Associate associate = saveAssociate("Tester Torsten", "TT@spp.dk");
        Task task = saveTask(saveProject("Projekt 1"), "Task 1");
        taskAssignmentRepository.assign(task.getId(), associate.getId(), 4.0);

        List<TaskAssignment> assignments = taskAssignmentRepository.findAssignmentsByTaskId(task.getId());

        assertThat(assignments).hasSize(1);
        assertThat(assignments.get(0).getAssociate().getEmail()).isEqualTo("TT@spp.dk");
        assertThat(assignments.get(0).getPlannedHoursPerDay()).isEqualTo(4.0);
    }

    /**
     * Each associate keeps their own planned hours.
     */
    @Test
    void findAssignmentsByTaskId_keepsHoursSeparatePerAssociate() {
        Associate first = saveAssociate("Tester Torsten", "TT@spp.dk");
        Associate second = saveAssociate("Leder Lars", "LL@spp.dk");
        Task task = saveTask(saveProject("Projekt 1"), "Task 1");
        taskAssignmentRepository.assign(task.getId(), first.getId(), 4.0);
        taskAssignmentRepository.assign(task.getId(), second.getId(), 6.5);

        List<TaskAssignment> assignments = taskAssignmentRepository.findAssignmentsByTaskId(task.getId());

        assertThat(assignments).hasSize(2);
        for (TaskAssignment assignment : assignments) {
            if (assignment.getAssociate().getEmail().equals("TT@spp.dk")) {
                assertThat(assignment.getPlannedHoursPerDay()).isEqualTo(4.0);
            } else {
                assertThat(assignment.getPlannedHoursPerDay()).isEqualTo(6.5);
            }
        }
    }

    /**
     * A task without assignments gives an empty list.
     */
    @Test
    void findAssignmentsByTaskId_otherTask_returnsEmptyList() {
        Associate associate = saveAssociate("Tester Torsten", "TT@spp.dk");
        Project project = saveProject("Projekt 1");
        Task task = saveTask(project, "Task 1");
        Task otherTask = saveTask(project, "Task 2");
        taskAssignmentRepository.assign(task.getId(), associate.getId(), 4.0);

        assertThat(taskAssignmentRepository.findAssignmentsByTaskId(otherTask.getId())).isEmpty();
    }

    //----updatePlannedHours----

    /**
     * The planned hours are changed and can be read again.
     */
    @Test
    void updatePlannedHours_changesTheHours() {
        Associate associate = saveAssociate("Tester Torsten", "TT@spp.dk");
        Task task = saveTask(saveProject("Projekt 1"), "Task 1");
        taskAssignmentRepository.assign(task.getId(), associate.getId(), 4.0);

        boolean updated = taskAssignmentRepository.updatePlannedHours(task.getId(), associate.getId(), 6.5);

        assertThat(updated).isTrue();
        List<TaskAssignment> assignments = taskAssignmentRepository.findAssignmentsByTaskId(task.getId());
        assertThat(assignments.get(0).getPlannedHoursPerDay()).isEqualTo(6.5);
    }

    /**
     * Only the chosen associate's hours are changed.
     */
    @Test
    void updatePlannedHours_onlyChangesTheChosenAssociate() {
        Associate first = saveAssociate("Tester Torsten", "TT@spp.dk");
        Associate second = saveAssociate("Leder Lars", "LL@spp.dk");
        Task task = saveTask(saveProject("Projekt 1"), "Task 1");
        taskAssignmentRepository.assign(task.getId(), first.getId(), 4.0);
        taskAssignmentRepository.assign(task.getId(), second.getId(), 4.0);

        taskAssignmentRepository.updatePlannedHours(task.getId(), first.getId(), 6.5);

        for (TaskAssignment assignment : taskAssignmentRepository.findAssignmentsByTaskId(task.getId())) {
            if (assignment.getAssociate().getId() == second.getId()) {
                assertThat(assignment.getPlannedHoursPerDay()).isEqualTo(4.0);
            }
        }
    }

    /**
     * Updating an associate who is not on the task returns false.
     */
    @Test
    void updatePlannedHours_associateNotOnTask_returnsFalse() {
        Associate associate = saveAssociate("Tester Torsten", "TT@spp.dk");
        Task task = saveTask(saveProject("Projekt 1"), "Task 1");

        assertThat(taskAssignmentRepository.updatePlannedHours(task.getId(), associate.getId(), 6.5)).isFalse();
    }

    //----delete----

    /**
     * Deleting a task removes the assignment, but the associate still exists.
     */
    @Test
    void deleteTask_removesTheAssignmentButKeepsTheAssociate() {
        Associate associate = saveAssociate("Tester Torsten", "TT@spp.dk");
        Task task = saveTask(saveProject("Projekt 1"), "Task 1");
        taskAssignmentRepository.assign(task.getId(), associate.getId(), PLANNED_HOURS);

        taskRepository.delete(task.getId());

        assertThat(taskAssignmentRepository.isAssigned(task.getId(), associate.getId())).isFalse();
        assertThat(associateRepository.findById(associate.getId())).isPresent();
    }

    /**
     * Deleting an associate removes the assignment, but the task still exists.
     */
    @Test
    void deleteAssociate_removesTheAssignmentButKeepsTheTask() {
        Associate associate = saveAssociate("Tester Torsten", "TT@spp.dk");
        Task task = saveTask(saveProject("Projekt 1"), "Task 1");
        taskAssignmentRepository.assign(task.getId(), associate.getId(), PLANNED_HOURS);

        associateRepository.delete(associate.getId());

        assertThat(taskAssignmentRepository.isAssigned(task.getId(), associate.getId())).isFalse();
        assertThat(taskRepository.findById(task.getId())).isPresent();
    }
}