package dk.smartprojectplanner.model;

public class Associate extends Employee {

    private Double workingHoursPerDay;

    public Associate(int id, String name, String email, double workingHoursPerDay) {
        super(id, name, email);
        this.workingHoursPerDay = workingHoursPerDay;
    }

    public Associate(){

    }

    public Double getWorkingHoursPerDay() {
        return workingHoursPerDay;
    }

    public void setWorkingHoursPerDay(Double workingHoursPerDay) {
        this.workingHoursPerDay = workingHoursPerDay;
    }
}
