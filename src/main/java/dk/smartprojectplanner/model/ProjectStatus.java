package dk.smartprojectplanner.model;


/**
 * Whether a project is expected to be finished on time.
 */
public enum ProjectStatus {

    ON_TRACK("On track"),
    AT_RISK("At risk of delay"),
    NOT_PLANNED("Not planned");

    private final String label;

    /**
     * Creates a status with a user-friendly label.
     *
     * @param label the text shown to the user
     */
    ProjectStatus(String label) {
        this.label = label;
    }

   //-----Getters-----

    public String getLabel() {
        return label;
    }
}
