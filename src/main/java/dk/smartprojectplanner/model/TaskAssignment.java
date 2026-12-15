package dk.smartprojectplanner.model;

/**
 * Represents the assignment of an associate to a task,
 * including how many hours per day the associate is planned to work on it.
 */
public class TaskAssignment {

    private Associate associate;
    private double plannedHoursPerDay;

    /**
     * Creates a task assignment.
     *
     * @param associate             the associate assigned to the task
     * @param plannedHoursPerDay    the number of hours per day the associate is planned to work on the task
     */
    public TaskAssignment(Associate associate, double plannedHoursPerDay) {
        this.associate = associate;
        this.plannedHoursPerDay = plannedHoursPerDay;
    }

    //-----Getters-----

    public double getPlannedHoursPerDay() {
        return plannedHoursPerDay;
    }

    public Associate getAssociate() {
        return associate;
    }

    //-----Setters-----

    public void setPlannedHoursPerDay(double plannedHoursPerDay) {
        this.plannedHoursPerDay = plannedHoursPerDay;
    }

    public void setAssociate(Associate associate) {
        this.associate = associate;
    }
}