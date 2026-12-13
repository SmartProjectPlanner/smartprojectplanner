package dk.smartprojectplanner.model;

import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

/**
 * A task, which can belong to either a Project or a Sub Project. Sub Project is optional.
 * Matches one row in the task table.
 */
public class Task {

    private int id;
    private int projectId;
    private Integer subprojectId;
    private String title;
    private String description;
    private double timeEstimate;
    // The browsers date field sends dates as åååå-mm-dd, so Spring needs to know
    // that the format is ISO (International Organization for Standardization)
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate startDate;
    private boolean done;
    private Double requiredDailyHours;
    private LocalDate expectedEndDate;
    private double missingHours;
    private boolean delayed;

    /**
     * Creates a task with all fields, used when reading a row from the database.
     *
     * @param id            the id of the task
     * @param projectId     the id of the Project which the task belongs to
     * @param subprojectId  the id of the SubProject which the task belongs to. May be null
     *                      if the task doesn't belong to a subproject
     * @param title         the title of the task (max 100 characters)
     * @param description   the description of the task (max 250 characters). May be null
     * @param timeEstimate  the time estimate of the task
     * @param startDate     the start date of the task
     * @param done          the boolean for when the task is done - true if completed
     */
    public Task(int id, int projectId, Integer subprojectId, String title, String description,
                double timeEstimate, LocalDate startDate, boolean done){
        this.id = id;
        this.projectId = projectId;
        this.subprojectId = subprojectId;
        this.title = title;
        this.description = description;
        this.timeEstimate = timeEstimate;
        this.startDate = startDate;
        this.done = done;
    }

    /**
     * Creates an empty task, used by thymeleaf when binding to the create form.
     */
    public Task() {}


    //-----Getters-----

    public int getId() {
        return id;
    }

    public int getProjectId() {
        return projectId;
    }

    public Integer getSubprojectId() {
        return subprojectId;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public double getTimeEstimate() {
        return timeEstimate;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public boolean isDone() {
        return done;
    }

    public Double getRequiredDailyHours(){
        return requiredDailyHours;
    }

    public LocalDate getExpectedEndDate(){
        return expectedEndDate;
    }

    public double getMissingHours(){
        return missingHours;
    }

    public boolean isDelayed(){
        return delayed;
    }


    //-----Setters-----


    public void setId(int taskId) {
        this.id = taskId;
    }

    public void setProjectId(int projectId) {
        this.projectId = projectId;
    }

    public void setSubprojectId(Integer subprojectId) {
        this.subprojectId = subprojectId;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public void setTimeEstimate(double timeEstimate) {
        this.timeEstimate = timeEstimate;
    }

    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
    }

    public void setDone(boolean done) {
        this.done = done;
    }

    public void setRequiredDailyHours(Double requiredDailyHours){
        this.requiredDailyHours = requiredDailyHours;
    }

    public void setExpectedEndDate(LocalDate expectedEndDate){
        this.expectedEndDate = expectedEndDate;
    }

    public void setMissingHours(double missingHours){
        this.missingHours = missingHours;
    }

    public void setDelayed(boolean delayed){
        this.delayed = delayed;
    }
}
