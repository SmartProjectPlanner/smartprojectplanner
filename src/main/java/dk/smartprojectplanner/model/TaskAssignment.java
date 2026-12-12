package dk.smartprojectplanner.model;

public class TaskAssignment {

    private Associate associate;
    private double plannedHoursPerDay;

    public TaskAssignment(Associate associate, double plannedHoursPerDay) {
        this.associate = associate;
        this.plannedHoursPerDay = plannedHoursPerDay;
    }

    public Associate getAssociate() {
        return associate;
    }

    public void setAssociate(Associate associate) {
        this.associate = associate;
    }

    public double getPlannedHoursPerDay() {
        return plannedHoursPerDay;
    }

    public void setPlannedHoursPerDay(double plannedHoursPerDay) {
        this.plannedHoursPerDay = plannedHoursPerDay;
    }
}