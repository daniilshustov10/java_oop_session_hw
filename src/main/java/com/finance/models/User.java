package com.finance.models;

import java.util.UUID;

public record User(
        UUID id,
        String login,
        String passwordHash
) {

    public User(String login, String passwordHash) {
        this(UUID.randomUUID(), login, passwordHash);
    }

    @Override
    public String toString() {
        return "User[id=" + id + ", login=" + login + "]";
    }
}