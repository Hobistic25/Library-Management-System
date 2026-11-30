
package common.database;

import java.sql.Connection;
import java.sql.SQLException;

// Central class for managing database access
public class DatabaseManager {

    // Get a connection using the existing connection class
    public static Connection getConnection() throws SQLException {
        return DatabaseConnection.getConnection();
    }

    // Close a database connection safely
    public static void closeConnection(Connection connection) {

        if (connection != null) {
            try {
                connection.close();
            } catch (SQLException e) {
                System.out.println(
                    "Error closing database connection: "
                    + e.getMessage()
                );
            }
        }
    }
}
