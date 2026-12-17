package dk.smartprojectplanner.model;

/**
 * Represents a project manager, an employee who can log in
 * and manage projects and their associates.
 */
public class ProjectManager extends Employee {

    private String password;

    /**
     * Creates a project manager with all fields set.
     *
     * @param id        the unique id of all fields set
     * @param name      the name of the project manager
     * @param email     the email address of the project manager
     * @param password  the password used to log in
     */
    public ProjectManager(int id, String name, String email, String password) {
        super(id, name, email);
        this.password = password;
    }

    /**
     * Creates an empty project manager. Used when fields are set afterwards,
     * e.g. by a form binding or a row mapper.
     */
    public ProjectManager() {

    }

    //-----Getters-----

    public String getPassword() {
        return password;
    }


    //-----Setters-----

    public void setPassword(String password) {
        this.password = password;
    }
}