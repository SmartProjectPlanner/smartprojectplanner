package dk.smartprojectplanner.model;

public class Associate extends Employee {

    private double workingHoursPerDay;

    public Associate(int id, String name, String email, double workingHoursPerDay) {
        super(id, name, email);
        this.workingHoursPerDay = workingHoursPerDay;
    }

    public Associate(){

    }

    public double getWorkingHoursPerDay() {
        return workingHoursPerDay;
    }

    public void setWorkingHoursPerDay(double workingHoursPerDay) {
        this.workingHoursPerDay = workingHoursPerDay;
    }
}
