package lt.viko.eif.jkulbokas.Models;

public class Task {

    public int id;
    public String name;
    public String priority;
    public String status;
    public String priorityColour;
    public String statusColour;
    public String assignedUser;
    public int isCompleted;
    public String comment;
    public String taskColour;

    public Task(int id,
                String name,
                String priority,
                String status,
                String priorityColour,
                String statusColour,
                String assignedUser,
                int isCompleted,
                String comment,
                String taskColour) {

        this.id = id;
        this.name = name;
        this.priority = priority;
        this.status = status;
        this.priorityColour = priorityColour;
        this.statusColour = statusColour;
        this.assignedUser = assignedUser;
        this.isCompleted = isCompleted;
        this.comment = comment;
        this.taskColour = taskColour;
    }
}
