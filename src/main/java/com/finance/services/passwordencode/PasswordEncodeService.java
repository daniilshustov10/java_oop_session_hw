package com.finance.services.passwordencode;

public interface PasswordEncodeService {
    String encode(String password);
    boolean match(String password, String passwordHash);
}
