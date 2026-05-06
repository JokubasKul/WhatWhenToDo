package lt.viko.eif.jkulbokas.Models;


public class Organisation {
    public int id;
    public String name;
    public String owner;

    public Organisation(int id, String name, String owner) {
        this.id = id;
        this.name = name;
        this.owner = owner;
    }

    @Override
    public String toString() {
        return name;
    }
}
