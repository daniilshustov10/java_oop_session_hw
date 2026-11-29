package com.finance.services.auth;

import com.finance.models.User;

public interface AuthService {
    User register(String login, String password);
    User login(String login, String password);
}
