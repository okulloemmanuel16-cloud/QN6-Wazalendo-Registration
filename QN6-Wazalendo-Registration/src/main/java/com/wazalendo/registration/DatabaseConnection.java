package com.wazalendo.registration;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;


public class DatabaseConnection {

    private static final String DB_FILE_NAME = "WazalendoSACCO.accdb";

    private static final String CONNECTION_URL =
            "jdbc:ucanaccess://" + DB_FILE_NAME + ";newDatabaseVersion=V2010";

    
    public static Connection getConnection() throws SQLException {
        try {         
            Class.forName("net.ucanaccess.jdbc.UcanaccessDriver");
        } catch (ClassNotFoundException e) {
            throw new SQLException(
                    "UCanAccess JDBC driver not found on the classpath. "
                    + "Check the net.sf.ucanaccess dependency in pom.xml.", e);
        }

        Connection connection = DriverManager.getConnection(CONNECTION_URL);
        ensureMembersTableExists(connection);
        return connection;
    }

    
    private static void ensureMembersTableExists(Connection connection) throws SQLException {
        if (tableExists(connection, "Members")) {
            return;
        }
        try (Statement statement = connection.createStatement()) {
            statement.execute(
                    "CREATE TABLE Members (" +
                    "MemberID VARCHAR(20) PRIMARY KEY, " +
                    "FullName VARCHAR(100) NOT NULL, " +
                    "NIN VARCHAR(14) NOT NULL, " +
                    "PhoneNumber VARCHAR(10) NOT NULL, " +
                    "InitialDeposit DOUBLE NOT NULL" +
                    ")"
            );
        }
    }

    private static boolean tableExists(Connection connection, String tableName) throws SQLException {
        try (ResultSet tables = connection.getMetaData().getTables(null, null, tableName, null)) {
            return tables.next();
        }
    }
}
