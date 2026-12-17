package dk.smartprojectplanner.model;

/**
 * Abstract base class for all employees, holding the data they have in common.
 * Subclasses, such as Associate, add role-specific data.
 */
public abstract class Employee {

    private int id;
    private String name;
    private String email;

    /**
     * Creates an employee with all fields set.
     *
     * @param id    the unique id of the employee
     * @param name  the name of the employee
     * @param email the email address of the employee
     */
    public Employee(int id, String name, String email) {
        this.id = id;
        this.name = name;
        this.email = email;
    }

    /**
     * Creates an empty employee. Used when fields are set afterwards,
     * e.g. by a form binding or a row mapper.
     */
    public Employee() {

    }

    //-----Getters-----

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    //-----Setters-----

    public void setId(int id) {
        this.id = id;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setEmail(String email) {
        this.email = email;
    }
}