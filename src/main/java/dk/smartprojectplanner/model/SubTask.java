package dk.smartprojectplanner.model;

/**
 * Represents a subtask, a smaller piece of work that belongs to a task.
 */
public class SubTask {

    private int id;
    private int taskId;
    private String title;
    private String description;
    private boolean done;

    /**
     * Creates a subtask with all fields set.
     *
     * @param id           the unique id of the subtask
     * @param taskId       the id of the task the subtask belongs to
     * @param title        the title of the subtask
     * @param description  a description of the work to be done
     * @param done         true if the subtask is completed, false otherwise
     */
    public SubTask(int id, int taskId, String title, String description, boolean done) {
        this.id = id;
        this.taskId = taskId;
        this.title = title;
        this.description = description;
        this.done = done;
    }

    /**
     * Creates an empty subtask. Used when fields are set afterwards,
     * e.g. by a form binding or a row mapper.
     */
    public SubTask() {
    }

    //-----Getters-----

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

    //-----Setters-----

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