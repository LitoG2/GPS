package com.briolab.controller;

import com.briolab.dao.UserDAO;
import com.briolab.model.User;
import java.util.List;

public class UserController {
    private final UserDAO userDAO;

    public UserController() {
        this.userDAO = new UserDAO();
    }

    public List<User> getAllUsers() {
        return userDAO.getAllUsers();
    }

    public boolean registerUser(String username, String password, String email, User.UserRole role) {
        // 1. Validar si el usuario ya existe
        if (userDAO.usernameExists(username)) {
            return false;
        }

        // 2. Crear objeto y persistir
        User newUser = new User(username, password, email, role);
        return userDAO.addUser(newUser) > 0;
    }
}