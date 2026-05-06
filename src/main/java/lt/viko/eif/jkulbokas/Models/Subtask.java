package lt.viko.eif.jkulbokas.Models;

public class Subtask {

    public int id;
    public String name;
    public String priority;
    public String status;
    public String priorityColour;
    public String statusColour;
    public int isCompleted;
    public String taskColour;

    public Subtask(int id,
                   String name,
                   String priority,
                   String status,
                   String priorityColour,
                   String statusColour,
                   int isCompleted,
                   String taskColour) {

        this.id = id;
        this.name = name;
        this.priority = priority;
        this.status = status;
        this.priorityColour = priorityColour;
        this.statusColour = statusColour;
        this.isCompleted = isCompleted;
        this.taskColour = taskColour;
    }
}