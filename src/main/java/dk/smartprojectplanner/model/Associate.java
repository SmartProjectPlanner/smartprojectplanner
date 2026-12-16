package dk.smartprojectplanner.model;

/**
 * Represents an associate, an employee who works on projects
 * and has a defined number of working hours per day.
 */
public class Associate extends Employee {

    private Double workingHoursPerDay;

    /**
     * Creates an associate with all the fields set.
     *
     * @param id                    the unique id of the associate
     * @param name                  the name of the associate
     * @param email                 the email address of the associate
     * @param workingHoursPerDay    the number of hours the associate works per day
     */
    public Associate(int id, String name, String email, double workingHoursPerDay) {
        super(id, name, email);
        this.workingHoursPerDay = workingHoursPerDay;
    }

    /**
     * Creates an empty associate. Used when fields are set afterwards,
     * e.g. by a form binding or a row mapper.
     */
    public Associate(){
    }

    //-----Getters-----

    public Double getWorkingHoursPerDay() {
        return workingHoursPerDay;
    }

    //-----Setters-----

    public void setWorkingHoursPerDay(Double workingHoursPerDay) {
        this.workingHoursPerDay = workingHoursPerDay;
    }
}