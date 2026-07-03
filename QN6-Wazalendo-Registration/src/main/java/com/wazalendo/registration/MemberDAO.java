package com.wazalendo.registration;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class MemberDAO {

   
    public void insertMember(Member member) throws SQLException {
        String sql = "INSERT INTO Members (MemberID, FullName, NIN, PhoneNumber, InitialDeposit) "
                + "VALUES (?, ?, ?, ?, ?)";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, member.getMemberId());
            statement.setString(2, member.getFullName());
            statement.setString(3, member.getNin());
            statement.setString(4, member.getPhoneNumber());
            statement.setDouble(5, member.getInitialDeposit());

            statement.executeUpdate();
        }
    }
}
