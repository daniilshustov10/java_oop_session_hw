package com.finance.cli;

import com.finance.models.User;

import java.util.Optional;

public class ConsoleContext {
    private User currentUser;
    private boolean running = true;

    public User getCurrentUser() {
        return currentUser;
    }

    public void setCurrentUser(User user) {
        currentUser = user;
    }

    public boolean isRunning() {
        return running;
    }

    public void setRunning(boolean running) {
        this.running = running;
    }
}
