package lt.viko.eif.jkulbokas.Models;

public class Session {
    private static int userId;

    public static void setUser(int id) {
        userId = id;
    }

    public static int getUser() {
        return userId;
    }
}
