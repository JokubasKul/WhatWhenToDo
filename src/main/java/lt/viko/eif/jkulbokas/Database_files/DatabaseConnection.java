package lt.viko.eif.jkulbokas.Database_files;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.Statement;

/**
 * Centralized database connection utility.
 * All database classes use this to get connections.
 */
public class DatabaseConnection {

    private static final String URL = "jdbc:sqlite:whatwhentodo.db";

    public static Connection connect() throws Exception {
        Connection conn = DriverManager.getConnection(URL);

        try (Statement stmt = conn.createStatement()) {
            stmt.execute("PRAGMA foreign_keys = OFF;");
        }

        return conn;
    }

    public static void printFullSchema() {

        String sql = "SELECT name, sql FROM sqlite_master WHERE type='table'";

        try (Connection conn = connect();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {

                String tableName = rs.getString("name");
                String ddl = rs.getString("sql");

                System.out.println("=================================");
                System.out.println("TABLE: " + tableName);
                System.out.println("---------------------------------");

                if (ddl != null) {
                    System.out.println(ddl);
                } else {
                    System.out.println("(No DDL found)");
                }

                System.out.println();
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void printTable(String tableName) {

        try (Connection conn = connect();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT * FROM " + tableName)) {

            int columnCount = rs.getMetaData().getColumnCount();

            System.out.println("\nTABLE: " + tableName);

            while (rs.next()) {
                for (int i = 1; i <= columnCount; i++) {
                    System.out.print(
                            rs.getMetaData().getColumnName(i) + ": " +
                                    rs.getString(i) + " | "
                    );
                }
                System.out.println();
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static boolean execute(String sql) {

        try (Connection conn = connect();
             Statement stmt = conn.createStatement()) {

            stmt.execute(sql);

            System.out.println("Data change successful");
            return true;

        } catch (Exception e) {
            e.printStackTrace();
        }

        return false;
    }

    public static void executeAndPrint(String sql) {

        try (Connection conn = connect();
             Statement stmt = conn.createStatement()) {

            boolean hasResultSet = stmt.execute(sql);

            // ✅ SELECT (has results)
            if (hasResultSet) {
                ResultSet rs = stmt.getResultSet();
                int columnCount = rs.getMetaData().getColumnCount();

                while (rs.next()) {
                    for (int i = 1; i <= columnCount; i++) {
                        String colName = rs.getMetaData().getColumnName(i);
                        String value = rs.getString(i);

                        System.out.print(colName + ": " + value + " | ");
                    }
                    System.out.println();
                }

                // ✅ INSERT / UPDATE / DELETE
            } else {
                int rowsAffected = stmt.getUpdateCount();
                System.out.println("Rows affected: " + rowsAffected);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    //DELETE from table
    //
    //UPDATE table
    //set dataNumber=2
    //where id=3

    public static void main(String[] args){
        //execute("""
        //       DELETE from invitations
        //       """);

        printTable("colours");
        printTable("roles");
        printTable("invitation_status");
        printTable("invitation_type");
        printTable("task_priority");
        printTable("task_status");

    }

}
