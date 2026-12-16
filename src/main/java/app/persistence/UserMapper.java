package app.persistence;

import app.entities.User;
import app.exceptions.DatabaseException;

import javax.xml.crypto.Data;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.UUID;

public class UserMapper {
    ConnectionPool connectionPool;

    public UserMapper(ConnectionPool connectionPool){
        this.connectionPool=connectionPool;

    }


    public void createUser(String email, String password, String name, String address, int zip, int phone) throws DatabaseException {
        String query = "INSERT INTO users (email, password, name, address, zip, phone, role) VALUES (?,?,?,?,?,?,'customer')";



        try (Connection connection = connectionPool.getConnection();
        PreparedStatement preparedStatement = connection.prepareStatement(query)){

            preparedStatement.setString(1, email);
            preparedStatement.setString(2, password);
            preparedStatement.setString(3, name);
            preparedStatement.setString(4, address);
            preparedStatement.setInt(5, zip);
            preparedStatement.setInt(6, phone);
            preparedStatement.executeUpdate();

        } catch (SQLException e) {
            throw new DatabaseException("Kunne ikke oprette ny bruger", e.getMessage());
        }
    }

    public User getUserByEmail(String email) throws DatabaseException {
        String query = "SELECT user_id, email, password, role, name, address, zip, phone " +
                "FROM users WHERE email = ?";

        try (Connection connection = connectionPool.getConnection();
             PreparedStatement ps = connection.prepareStatement(query)) {

            ps.setString(1, email);

            try (ResultSet resultSet = ps.executeQuery()) {
                if (!resultSet.next()) {
                    return null;
                }
                UUID user_id = resultSet.getObject("user_id", UUID.class);
                String password = resultSet.getString("password");
                String role = resultSet.getString("role");
                String name = resultSet.getString("name");
                String address = resultSet.getString("address");
                int zip = resultSet.getInt("zip");
                String phone = resultSet.getString("phone");

                return new User(user_id, email, password, role, name, address, zip, phone);

            }

        } catch (SQLException e) {
            throw new DatabaseException("Kunne ikke finde bruger", e.getMessage());
        }
    }

    public User getUserById(UUID userId) throws DatabaseException {
        String query = "SELECT user_id, email, password, role, name, address, zip, phone FROM users WHERE user_id = ?";

        try (Connection connection = connectionPool.getConnection();
             PreparedStatement ps = connection.prepareStatement(query)) {

            ps.setObject(1, userId);

            try (ResultSet resultSet = ps.executeQuery()) {
                if (!resultSet.next()) {
                    return null;
                }

                String email = resultSet.getString("email");
                String password = resultSet.getString("password");
                String role = resultSet.getString("role");
                String name = resultSet.getString("name");
                String address = resultSet.getString("address");
                int zip = resultSet.getInt("zip");
                String phone = resultSet.getString("phone");

                return new User(userId, email, password, role, name, address, zip, phone);

            }

        } catch (SQLException e) {
            throw new DatabaseException("Kunne ikke finde bruger", e.getMessage());
        }
    }

}
