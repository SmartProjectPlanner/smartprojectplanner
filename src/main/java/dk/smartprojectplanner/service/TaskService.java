package dk.smartprojectplanner.service;


import dk.smartprojectplanner.model.*;
import dk.smartprojectplanner.repository.*;
import dk.smartprojectplanner.utility.TaskValidator;
import dk.smartprojectplanner.utility.WorkingDays;
import org.springframework.stereotype.Service;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Business logic for tasks. Validates a task before it is saved.
 */
@Service
public class TaskService {

    private final TaskRepository taskRepository;
    private final ProjectRepository projectRepository;
    private final WorkingDays workingDays;
    private final SubProjectRepository subprojectRepository;
    private final TaskAssignmentRepository taskAssignmentRepository;
    private final AssociateRepository associateRepository;
    private final ProjectAssociateRepository projectAssociateRepository;
    private final TaskValidator taskValidator;


    /**
     * Creates the service with the repositories it needs.
     * TaskRepository saves, updates and deletes tasks. ProjectRepository is used
     * to check that the project of a task exists and to read its start date.
     *
     * @param taskRepository             the repository for tasks
     * @param projectRepository          the repository for projects
     * @param workingDays                the utility for calculating working days
     * @param subprojectRepository       the repository for subprojects
     * @param associateRepository        the repository for associates
     * @param projectAssociateRepository the repository for a projects associates
     * @param taskAssignmentRepository   the repository for a tasks associates
     * @param taskValidator              the utility class to validate a task
     */
    public TaskService(TaskRepository taskRepository, ProjectRepository projectRepository,
                       WorkingDays workingDays, SubProjectRepository subprojectRepository,
                       TaskAssignmentRepository taskAssignmentRepository,
                       AssociateRepository associateRepository,
                       ProjectAssociateRepository projectAssociateRepository,
                       TaskValidator taskValidator) {

        this.taskRepository = taskRepository;
        this.projectRepository = projectRepository;
        this.workingDays = workingDays;
        this.subprojectRepository = subprojectRepository;
        this.taskAssignmentRepository = taskAssignmentRepository;
        this.associateRepository = associateRepository;
        this.projectAssociateRepository = projectAssociateRepository;
        this.taskValidator = taskValidator;
    }

    /**
     * Validates and saves a new task.
     *
     * @param task             the task to create
     * @param projectManagerId the id of the logged in project manager
     * @throws IllegalArgumentException if the task has invalid values or the project is not owned by the manager
     */
    public void createTask(Task task, int projectManagerId) {
        validate(task, projectManagerId);
        taskRepository.save(task);
    }

    /**
     * Validates and updates an existing task. The project of a task cannot be changed,
     * so the project id is always taken from the stored task, not the form.
     *
     * @param task             the task with the new values - its id says which task to update
     * @param projectManagerId the id of the logged in project manager
     * @throws IllegalArgumentException if the task does not exist, is invalid or is not owned by the manager
     */
    public void updateTask(Task task, int projectManagerId) {
        Task existing = taskRepository.findById(task.getId())
                .orElseThrow(() -> new IllegalArgumentException("The task does not exist."));
        task.setProjectId(existing.getProjectId());
        validate(task, projectManagerId);
        taskRepository.update(task);
    }

    /**
     * Deletes a task. Anything that belongs to the task is deleted with it (ON DELETE CASCADE).
     *
     * @param id               the id of the task to delete
     * @param projectManagerId the id of the logged in project manager
     * @throws IllegalArgumentException if no task has that id, or the project is not owned by the manager
     */
    public void deleteTask(int id, int projectManagerId) {
        Task existing = taskRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("The task does not exist."));
        getOwnedProject(existing.getProjectId(), projectManagerId);
        taskRepository.delete(id);
    }

    /**
     * Finds a project and checks that it belongs to the given project manager.
     *
     * @param projectId        the id of the project
     * @param projectManagerId the id of the project manager that must own it
     * @return the project
     * @throws IllegalArgumentException if the project does not exist or belong to someone else
     */
    private Project getOwnedProject(int projectId, int projectManagerId) {
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new IllegalArgumentException("The project does not exist."));

        if (project.getProjectManagerId() != projectManagerId) {
            throw new IllegalArgumentException("You do not have access to the project.");
        }
        return project;
    }

    /**
     * Finds all tasks in a project owned by the logged in project manager.
     *
     * @param projectId        the id of the project
     * @param projectManagerId the id of the logged in project manager
     * @return the task of the project ordered by start date, or an empty list of there are none
     * @throws IllegalArgumentException if the project does not exist or belongs to another manager
     */
    public List<Task> getTasksForProject(int projectId, int projectManagerId) {
        getOwnedProject(projectId, projectManagerId);
        return taskRepository.findByProjectId(projectId);
    }

    /**
     * Finds all tasks in a subproject owned by the logged in project manager.
     *
     * @param subprojectId     the id of the subproject
     * @param projectManagerId the id of the logged in project manager
     * @return the tasks for the subproject ordered by start date or an empty list if there are none
     * @throws IllegalArgumentException if the subproject does not exist or its project belongs to another manager
     */
    public List<Task> getTasksForSubproject(int subprojectId, int projectManagerId) {
        SubProject subproject = subprojectRepository.findById(subprojectId)
                .orElseThrow(() ->
                        new IllegalArgumentException("The subproject does not exist."));

        getOwnedProject(subproject.getProjectId(), projectManagerId);

        return taskRepository.findBySubprojectId(subprojectId);
    }

    /**
     * Calculates the required daily hours for a task based on
     * the project deadline or the subproject end date.
     *
     * @param task the task to calculate the required daily hours for
     * @param projectManagerId the id of the logged in project manager
     * @return the required number of working hours per day
     */
    public double calculateRequiredDailyHoursForTask(Task task, int projectManagerId) {
        LocalDate relevantEndDate = getRelevantEndDate(task, projectManagerId);

        return calculateRequiredDailyHours(task, relevantEndDate);
    }

    /**
     * Calculates the daily number of hours required to complete a task before the relevant end date.
     *
     * @param task            the task with the start date and time estimate
     * @param relevantEndDate the projects deadline or subprojects end date
     * @return the required number of working hours per day
     * @throws IllegalArgumentException if the period contains no working days
     */
    public double calculateRequiredDailyHours(Task task, LocalDate relevantEndDate) {
        int numberOfWorkingDays = workingDays.countDaysBetween(task.getStartDate(), relevantEndDate);

        if (numberOfWorkingDays <= 0) {
            throw new IllegalArgumentException("The period must contain at least one working day.");
        }
        return task.getTimeEstimate() / numberOfWorkingDays;
    }

    /**
     * Calculates the expected end date for a task and finds whether the task is expected
     * to go over its relevant end date.
     * If the task is delayed the missing planned hours are calculated.
     *
     * @param task the task to calculate planning status for
     * @param projectManagerId the id of the logged in project manager
     */
    public void calculateTaskPlanningStatus(Task task, int projectManagerId){
        LocalDate relevantEndDate = getRelevantEndDate(task, projectManagerId);

        double totalPlannedHoursPerDay = getTotalPlannedHours(task);

        if(totalPlannedHoursPerDay <= 0){
            task.setExpectedEndDate(null);
            task.setDelayed(false);
            task.setMissingHours(0);
            return;
        }

        LocalDate expectedEndDate = calculateExpectedEndDate(task, totalPlannedHoursPerDay);

        task.setExpectedEndDate(expectedEndDate);

        boolean delayed = expectedEndDate.isAfter(relevantEndDate);

        task.setDelayed(delayed);

        if(delayed){
            double missingHours = calculateMissingHours(task, relevantEndDate, totalPlannedHoursPerDay);
            task.setMissingHours(missingHours);
        } else {
            task.setMissingHours(0);
        }
    }

    /**
     * Finds task by task id and validates if the tasks project id matches the actual project id.
     *
     * @param projectId        the id of the project, used for validating if the task project id matches the actual project id
     * @param taskId           the id of the task, used for calling repository method findById
     * @param projectManagerId the id of the project manager, used for getOwnedProject method which
     *                         validates if the manager id matches to the project matches the manager id of the logged-in user
     * @return the task object from repository
     * @throws IllegalArgumentException if the project id of task does not match actual project id
     */
    public Task getTaskById(int projectId, int taskId, int projectManagerId) {

        Task task = taskRepository.findById(taskId).orElseThrow(() -> new IllegalArgumentException("The task could not be found."));

        getOwnedProject(task.getProjectId(), projectManagerId);

        if (task.getProjectId() != projectId) {
            throw new IllegalArgumentException("This task does not belong to this project.");
        }

        return task;
    }

    /**
     * Assigns an associate to a task with a number of planned hours per day.
     *
     * @param taskId             id of the task
     * @param associateId        id of the associate
     * @param plannedHoursPerDay hours per day the associate is planned to work on the task
     * @param projectManagerId   id of the project manager
     */
    public void assignAssociate(int taskId, int associateId, double plannedHoursPerDay, int projectManagerId) {
        Task task = getOwnedTask(taskId, projectManagerId);

        taskValidator.validatePlannedHours(plannedHoursPerDay);

        Associate associate = getAssociate(associateId);

        checkAssociateDailyCapacity(plannedHoursPerDay, associate);

        if (!projectAssociateRepository.isAssigned(task.getProjectId(), associateId)) {
            throw new IllegalArgumentException("The associate must be assigned to the project before being assigned to a task.");
        }
        if (taskAssignmentRepository.isAssigned(taskId, associateId)) {
            throw new IllegalArgumentException("The associate is already assigned to this task.");
        }

        checkCapacity(task, associate, plannedHoursPerDay);

        taskAssignmentRepository.assign(taskId, associateId, plannedHoursPerDay);
    }

    /**
     * Changes the planned hours per day for an associate on a task.
     * The same as when assigning an associate, but the associate's "old" hours on the task are not counted.
     *
     * @param taskId             id of the task
     * @param associateId        id of the associate
     * @param plannedHoursPerDay the new number of planned hours per day
     * @param projectManagerId   id of the logged in project manager
     */
    public void updatePlannedHours(int taskId, int associateId, double plannedHoursPerDay, int projectManagerId) {
        Task task = getOwnedTask(taskId, projectManagerId);

        taskValidator.validatePlannedHours(plannedHoursPerDay);

        Associate associate = getAssociate(associateId);

        checkAssociateDailyCapacity(plannedHoursPerDay, associate);

        if (!taskAssignmentRepository.isAssigned(taskId, associateId)) {
            throw new IllegalArgumentException("The associate is not assigned to this task.");
        }

        checkCapacity(task, associate, plannedHoursPerDay);

        taskAssignmentRepository.updatePlannedHours(taskId, associateId, plannedHoursPerDay);
    }

    /**
     * Removes an associate from a task.
     *
     * @param taskId           id of the task
     * @param associateId      id of the associate
     * @param projectManagerId id of the logged in project manager
     */
    public void unassignAssociate(int taskId, int associateId, int projectManagerId) {
        getOwnedTask(taskId, projectManagerId);

        boolean removed = taskAssignmentRepository.unassign(taskId, associateId);

        if (!removed) {
            throw new IllegalArgumentException("The associate is not assigned to this task.");
        }
    }

    /**
     * Gets the associates assigned to a task, each with the planned hours per day.
     *
     * @param taskId           id of the task
     * @param projectManagerId id of the logged in project manager
     * @return a list of assignments, empty if no one is assigned
     */
    public List<TaskAssignment> getAssignmentsForTask(int taskId, int projectManagerId) {
        getOwnedTask(taskId, projectManagerId);

        return taskAssignmentRepository.findAssignmentsByTaskId(taskId);
    }

    /**
     * Finds a task and cheks that it belongs to a project owned by the given project manager.
     *
     * @param taskId            the id of the task to find
     * @param projectManagerId  the id of the project manager wgo must own the task's project
     * @return                  the task, if it exists and belongs to a project owned by the project manager
     * @throws IllegalArgumentException if the task does not exist, or if the project manager
     *                                  does not own the project the task belongs to
     */
    private Task getOwnedTask(int taskId, int projectManagerId) {
        Optional<Task> optionalTask = taskRepository.findById(taskId);

        if (optionalTask.isEmpty()) {
            throw new IllegalArgumentException("The task does not exist.");
        }
        Task task = optionalTask.get();

        getOwnedProject(task.getProjectId(), projectManagerId);

        return task;
    }

    /**
     * Finds an associate by id.
     *
     * @param associateId   the id of the associate to find
     * @return              the associate with the given id
     * @throws IllegalArgumentException if no associate with the given id exists
     */
    private Associate getAssociate(int associateId) {
        Optional<Associate> optionalAssociate = associateRepository.findById(associateId);

        if (optionalAssociate.isEmpty()) {
            throw new IllegalArgumentException("Associate with id: " + associateId + " was not found");
        }
        return optionalAssociate.get();
    }

    /**
     * Checks that the planned hours per day do not exceed the daily working hours of the associate.
     *
     * @param plannedHoursPerDay the number of hours per day the associate is planned to work
     * @param associate          the associates whose daily capacity is checked against
     * @throws IllegalArgumentException if the planned hours per day are higher than the associate's
     *                                  working hours per day
     */
    private void checkAssociateDailyCapacity(double plannedHoursPerDay, Associate associate) {
        if (plannedHoursPerDay > associate.getWorkingHoursPerDay()) {
            throw new IllegalArgumentException("Planned hours per day cannot be higher than the daily capacity of "
                    + associate.getName() + " (" + associate.getWorkingHoursPerDay() + " hours).");
        }
    }

    /**
     * Calculates the expected end date of a task.
     * Necessary working days = total time estimate / total planned hours per day, rounded up.
     *
     * @param task                    the task with the start date and time estimate
     * @param totalPlannedHoursPerDay the sum of the planned hours per day of all associates on the task
     * @return the expected end date of the task, if there is no planned hours on the task it throws exception.
     */
    public LocalDate calculateExpectedEndDate(Task task, double totalPlannedHoursPerDay) {
        if (totalPlannedHoursPerDay <= 0) {
            throw new IllegalArgumentException("The task is not planned, so it has no expected end date.");
        }

        int necessaryWorkingDays = (int) Math.ceil(task.getTimeEstimate() / totalPlannedHoursPerDay);

        if (necessaryWorkingDays < 1) {
            necessaryWorkingDays = 1;
        }
        return workingDays.calculateEndDate(task.getStartDate(), necessaryWorkingDays);
    }

    /**
     * Gets the total planned hours per day of an associate on all tasks that are not done.
     *
     * @param associateId id of the associate
     * @return the total planned hours per day
     */
    public double getTotalPlannedHoursPerDay(int associateId) {
        return taskAssignmentRepository.findTotalPlannedHoursPerDay(associateId);
    }

    /**
     * Checks that the associate is not overloaded on any working day.
     *
     * @param task               the task the associate is planned on
     * @param associate          the associate
     * @param plannedHoursPerDay the new planned hours per day for the associate on the task
     */
    private void checkCapacity(Task task, Associate associate, double plannedHoursPerDay) {
        // The new hours + the hours the other associates already have on this task
        double totalOnThisTask = plannedHoursPerDay
                + getTotalPlannedHours(task) - getHoursForAssociate(task, associate);
        LocalDate endDate = calculateExpectedEndDate(task, totalOnThisTask);

        // For each of the associate's other tasks we find the expected end date and the associate's hours.
        // The lists have the same order, so index 0 in both of them belongs to the first other task.
        List<Task> otherTasks = getOtherTasksForAssociate(task, associate);
        List<LocalDate> otherEndDates = new ArrayList<>();
        List<Double> otherHours = new ArrayList<>();

        for (Task otherTask : otherTasks) {
            otherEndDates.add(calculateExpectedEndDate(otherTask, getTotalPlannedHours(otherTask)));
            otherHours.add(getHoursForAssociate(otherTask, associate));
        }

        for (LocalDate day = task.getStartDate(); !day.isAfter(endDate); day = day.plusDays(1)) {

            // Weekends have no working hours, so they are skipped
            if (workingDays.isWorkingDay(day)) {
                double plannedThisDay = plannedHoursPerDay
                        + getHoursOnOtherTasks(day, otherTasks, otherEndDates, otherHours);

                if (plannedThisDay > associate.getWorkingHoursPerDay()) {
                    throw new IllegalArgumentException("Capacity exceeded on " + day + ": "
                            + associate.getName() + " would be planned for " + plannedThisDay
                            + " hours, but only works " + associate.getWorkingHoursPerDay() + " hours per day.");
                }
            }
        }
    }

    /**
     * Calculates the total planned hours per day on a task, summed across all associates assigned to it.
     *
     * @param task  the task to calculate the total planned hours for
     * @return      the sum of the planned hours per day of all assignments on the task, 0 if there are none
     */
    private double getTotalPlannedHours(Task task) {
        double total = 0;

        for (TaskAssignment assignment : taskAssignmentRepository.findAssignmentsByTaskId(task.getId())) {
            total += assignment.getPlannedHoursPerDay();
        }
        return total;
    }

    /**
     * Finds the planne hours per day an associate is assigned to work on a task.
     *
     * @param task      the task to look up the assignment on
     * @param associate the associate whose planned hours are found
     * @return          the associate's planned hours per day on the task, 0 if there are none
     */
    private double getHoursForAssociate(Task task, Associate associate) {
        for (TaskAssignment assignment : taskAssignmentRepository.findAssignmentsByTaskId(task.getId())) {
            if (assignment.getAssociate().getId() == associate.getId()) {
                return assignment.getPlannedHoursPerDay();
            }
        }
        return 0;
    }

    /**
     * Calculates how many hours per day an associate is already planned to work on other tasks on a given day.
     * Only tasks that have started and not yet ended on the given day are counted.
     *
     * @param day           the day to calculate the hours for
     * @param otherTasks    the associate's other tasks, used for their start dates
     * @param otherEndDates the end dates of the other tasks, in the same order as otherTasks
     * @param otherHours    the planned hours per day on the other tasks, in the same order as otherTasks
     * @return              the total planned hours on other tasks on the given day, 0 if there are none
     */
    private double getHoursOnOtherTasks(LocalDate day, List<Task> otherTasks,
                                        List<LocalDate> otherEndDates, List<Double> otherHours) {
        double hours = 0;

        for (int i = 0; i < otherTasks.size(); i++) {
            boolean started = !day.isBefore(otherTasks.get(i).getStartDate());
            boolean notEnded = !day.isAfter(otherEndDates.get(i));

            if (started && notEnded) {
                hours += otherHours.get(i);
            }
        }
        return hours;
    }

    /**
     * Finds the unfinished tasks assigned to an associate, excluding the given task.
     *
     * @param task      the task to exclude from the result
     * @param associate the associate whose assigned tasks are found
     * @return          a list of the associate's other unfinished tasks, empty if there are none
     */
    private List<Task> getOtherTasksForAssociate(Task task, Associate associate) {
        List<Task> otherTasks = new ArrayList<>();

        for (Task assignedTask : taskAssignmentRepository.findUnfinishedTasksByAssociateId(associate.getId())) {
            if (assignedTask.getId() != task.getId()) {
                otherTasks.add(assignedTask);
            }
        }
        return otherTasks;
    }

    /**
     * Finds the relevant end date for a task.
     * Uses the project deadline or the subproject end date depending on the tasks location.
     *
     * @param task the task to find the relevant end date for
     * @param projectManagerId the id of the logged in project manager
     * @return the relevant end date for the task
     */
    private LocalDate getRelevantEndDate(Task task, int projectManagerId){
        Project project = getOwnedProject(task.getProjectId(), projectManagerId);

        LocalDate relevantEndDate = project.getDeadline();

        if(task.getSubprojectId() != null){
            SubProject subproject = subprojectRepository.findById(task.getSubprojectId())
                    .orElseThrow(() -> new IllegalArgumentException("The subproject does not exist."));

            if(subproject.getProjectId() != task.getProjectId()){
                throw new IllegalArgumentException("The subproject does not belong to the project.");
            }

            relevantEndDate = subproject.getEndDate();

        }
        return relevantEndDate;
    }

    /**
     * Calculates the number of planned hours missing before the relevant end date.
     *
     * @param task the task to calculate missing hours for
     * @param relevantEndDate the project deadline or subproject end date
     * @param totalPlannedHoursPerDay the total planned hours per day
     * @return the number of missing hours or zero if enough hours are planned
     */
    private double calculateMissingHours(Task task, LocalDate relevantEndDate, double totalPlannedHoursPerDay){
        int numberOfWorkingDays = workingDays.countDaysBetween(task.getStartDate(), relevantEndDate);

        double availablePlannedHours = numberOfWorkingDays * totalPlannedHoursPerDay;

        double missingHours = task.getTimeEstimate() - availablePlannedHours;

        //returns 0 if the planned hours exceed estimated hours
        if(missingHours < 0){
            return 0;
        }
        return missingHours;
    }

    /**
     * Checks all rules for a task before it is saved.
     * The fields are checked with TaskValidator, then the project is found to check that it is owned by the manager.
     * If the task belongs to a subproject, the subproject must exist, belong to the same project
     * and the start date of the task must lie within the start and end date of the subproject.
     *
     * @param task             the task to validate
     * @param projectManagerId the id of the project manager
     * @throws IllegalArgumentException with the first rule that is broken
     */
    private void validate(Task task, int projectManagerId) {
        taskValidator.validate(task);

        Project project = getOwnedProject(task.getProjectId(), projectManagerId);

        taskValidator.validateProjectDates(task, project);

        if (task.getSubprojectId() != null) {
            SubProject subProject = subprojectRepository.findById(task.getSubprojectId())
                    .orElseThrow(() -> new IllegalArgumentException("Subproject does not exist."));

            taskValidator.validateSubProjectDates(task, subProject);
        }
    }
}