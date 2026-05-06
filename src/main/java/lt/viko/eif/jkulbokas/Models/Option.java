package lt.viko.eif.jkulbokas.Models;

public class Option {
    public int id;
    public String name;

    public Option(int id, String name) {
        this.id = id;
        this.name = name;
    }

    @Override
    public String toString() {
        return name;
    }
}
