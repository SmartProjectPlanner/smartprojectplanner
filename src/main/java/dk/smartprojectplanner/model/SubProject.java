package dk.smartprojectplanner.model;

import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

/**
 * A subproject, which splits a Project into smaller parts. Matches one row in the subproject table.
 */
public class SubProject {

    private int id;
    private int projectId;
    private String title;
    private String description;

    // The browsers date field sends dates as åååå-mm-dd, so Spring needs to know
    // that the format is ISO (International Organization for Standardization)
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate startDate;

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate endDate;


    /**
     * Creates a subproject with all fields, used when reading a row from the database.
     *
     * @param id            the id of the subproject
     * @param projectId     the id of the Project which the subproject belongs to
     * @param title         the title of the subproject (max 100 characters)
     * @param description   the description of the subproject (max 250 characters). May be null
     * @param startDate     the date the subproject starts
     * @param endDate       the date the subproject ends
     */
    public SubProject(int id, int projectId, String title, String description,
                      LocalDate startDate, LocalDate endDate) {
        this.id = id;
        this.projectId = projectId;
        this.title = title;
        this.description = description;
        this.startDate = startDate;
        this.endDate = endDate;
    }

    /**
     * Creates an empty subproject, used by Thymeleaf when binding to the create form.
     */
    public SubProject() {}


    //-----Getters-----

    public int getId() {
        return id;
    }

    public int getProjectId() {
        return projectId;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    //-----Setters-----

    public void setId(int id) {
        this.id = id;
    }

    public void setProjectId(int projectId) {
        this.projectId = projectId;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
    }

    public void setEndDate(LocalDate endDate) {
        this.endDate = endDate;
    }
}
