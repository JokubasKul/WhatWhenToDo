package lt.viko.eif.jkulbokas.Models;

public class Team {
    public int id;
    public String name;
    public int roleId;

    public Team(int id, String name, int roleId) {
        this.id = id;
        this.name = name;
        this.roleId = roleId;
    }

    public boolean isLeader() {
        return roleId == 2;
    }
}
