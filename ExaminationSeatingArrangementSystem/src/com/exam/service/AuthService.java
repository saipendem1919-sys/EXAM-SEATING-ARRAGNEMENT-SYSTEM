package com.exam.service;

import com.exam.dao.AdminDAO;

public class AuthService {
    private final AdminDAO adminDAO = new AdminDAO();

    public boolean login(String username, String password) {
        return adminDAO.validateLogin(username, password);
    }
}