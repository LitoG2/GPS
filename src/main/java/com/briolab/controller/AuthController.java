package com.briolab.controller;

import com.briolab.dao.UserDAO;
import com.briolab.model.User;

public class AuthController {
    private final UserDAO userDAO;

    public AuthController() {
        this.userDAO = new UserDAO();
    }

    // Este método recibe los datos de la interfaz y los manda al DAO
    public User login(String username, String password) {
        if (username == null || username.isEmpty() || password == null || password.isEmpty()) {
            return null;
        }
        return userDAO.authenticate(username, password);
    }
}