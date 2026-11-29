package com.finance.services.passwordencode;

import org.mindrot.jbcrypt.BCrypt;

public class BCryptPasswordEncodeService implements PasswordEncodeService {
    @Override
    public String encode(String password) {
        return BCrypt.hashpw(password, BCrypt.gensalt(12));
    }

    @Override
    public boolean match(String password, String passwordHash) {
        return BCrypt.checkpw(password, passwordHash);
    }
}
