package lt.viko.eif.jkulbokas.Models;

public class Invitation {
    public int id;
    public String sender;
    public String team;

    public Invitation(int id, String sender, String team) {
        this.id = id;
        this.sender = sender;
        this.team = team;
    }
}
