package com.brawlstats.service;

import com.brawlstats.exception.AppException;
import com.brawlstats.model.User;
import com.brawlstats.repository.UserRepository;
import com.brawlstats.util.Passwords;

import java.util.regex.Pattern;

public class AuthService {
    private static final Pattern USERNAME = Pattern.compile("[A-Za-z0-9]{3,20}");

    private final UserRepository users;

    public AuthService(UserRepository users) {
        this.users = users;
    }

    public User register(String username, String password) {
        if (username == null || !USERNAME.matcher(username).matches()) {
            throw new AppException(400, "BAD_USERNAME", "Логин от 3 до 20 символов, только буквы и цифры");
        }
        if (password == null || password.length() < 3 || password.length() > 20) {
            throw new AppException(400, "BAD_PASSWORD", "Пароль должен быть от 3 до 20 символов");
        }
        String hash = Passwords.hash(password);
        long id = users.addUser(username, hash);
        return new User(id, username, hash);
    }

    public User login(String username, String password) {
        User u = (username == null || password == null) ? null : users.findUserByUsername(username);
        if (u == null || !Passwords.verify(password, u.getPasswordHash())) {
            throw new AppException(401, "WRONG_PASSWORD_OR_USERNAME", "Неверный логин или пароль");
        }
        return u;
    }
}