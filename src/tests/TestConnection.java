package tests;

import common.database.DatabaseConnection;
import java.sql.Connection;
import java.sql.SQLException;
 public class TestConnection {

    public static void main(String[] args) {
        try {
            Connection connection = DatabaseConnection.getConnection();
            System.out.println("Connected to MySQL successfully!");
            connection.close();
        } 
        catch (SQLException e) {
            System.out.println("Connection failed!");
            e.printStackTrace();
        }
    }
}

