package app.services;

import app.entities.User;
import app.exceptions.DatabaseException;
import app.persistence.ConnectionPool;
import app.persistence.UserMapper;

public class UserService {
    private UserMapper userMapper;


    public UserService(UserMapper userMapper){
        this.userMapper = userMapper;
    }

    public void register(String email, String password, String name) throws DatabaseException {
        if (email == null || email.isBlank()
                || password == null || password.isBlank() || name == null || name.isBlank()) {
            throw new IllegalArgumentException("Udfyld alle felter!");
        }
        userMapper.createUser(email,password,name);
    }

    public User login(String email, String password) throws DatabaseException {
        if (email == null || email.isBlank() || password == null || password.isBlank()){
            return null;
        }
        User user =userMapper.getUserByEmail(email);


        if (user==null || !user.getPassword().equals(password)){
            return null;
        } else {
            return user;
        }
    }
}
