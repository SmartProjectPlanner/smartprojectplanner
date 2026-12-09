package dk.smartprojectplanner.model;

//The blueprint/model of a sub task
public class SubTask {

    //subtask attributes
    private int id;
    private int taskId;
    private String title;
    private String description;
    private boolean done;

    // initialize a objects start values with arguments
    public SubTask(int id, int taskId, String title, String description, boolean done) {
        this.id = id;
        this.taskId = taskId;
        this.title = title;
        this.description = description;
        this.done = done;
    }

    public SubTask() {

    }

    // Getters to get a private attribute from a class
    public int getId() {
        return id;
    }

    public int getTaskId() {
        return taskId;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public boolean getDone() {
        return done;
    }

    // Setters for setting the value of private attributes

    public void setId(int id) {
        this.id = id;
    }

    public void setTaskId(int taskId) {
        this.taskId = taskId;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public void setDone(boolean done) {
        this.done = done;
    }
}
