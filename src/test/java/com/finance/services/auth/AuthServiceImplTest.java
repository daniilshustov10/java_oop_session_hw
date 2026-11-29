package com.finance.services.auth;

import com.finance.models.User;
import com.finance.models.Wallet;
import com.finance.repositories.Repository;
import com.finance.services.passwordencode.PasswordEncodeService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class AuthServiceImplTest {

    private Repository<String, User> userRepository;
    private Repository<UUID, Wallet> walletRepository;
    private PasswordEncodeService passwordEncodeService;
    private AuthServiceImpl authService;

    @SuppressWarnings("unchecked")
    @BeforeEach
    void setUp() {
        userRepository = mock(Repository.class);
        walletRepository = mock(Repository.class);
        passwordEncodeService = mock(PasswordEncodeService.class);

        authService = new AuthServiceImpl(
                userRepository,
                walletRepository,
                passwordEncodeService
        );
    }

    @Test
    void registerShouldCreateUserAndWallet() {
        when(passwordEncodeService.encode("password123"))
                .thenReturn("hashed-password");

        User user = authService.register("daniil", "password123");

        assertEquals("daniil", user.login());
        assertEquals("hashed-password", user.passwordHash());

        verify(userRepository).create(user);
        verify(walletRepository).create(argThat(wallet ->
                wallet.getUserId().equals(user.id())
        ));
    }

    @Test
    void registerShouldRejectInvalidLogin() {
        assertThrows(
                IllegalArgumentException.class,
                () -> authService.register("ab", "password123")
        );

        verifyNoInteractions(
                userRepository,
                walletRepository,
                passwordEncodeService
        );
    }

    @Test
    void registerShouldRejectShortPassword() {
        assertThrows(
                IllegalArgumentException.class,
                () -> authService.register("daniil", "12345")
        );

        verifyNoInteractions(
                userRepository,
                walletRepository,
                passwordEncodeService
        );
    }

    @Test
    void loginShouldReturnUserWhenPasswordIsCorrect() {
        User user = new User("daniil", "hashed-password");

        when(userRepository.get("daniil"))
                .thenReturn(Optional.of(user));

        when(passwordEncodeService.match(
                "password123",
                "hashed-password"
        )).thenReturn(true);

        User result = authService.login("daniil", "password123");

        assertEquals(user, result);
    }

    @Test
    void loginShouldRejectWrongPassword() {
        User user = new User("daniil", "hashed-password");

        when(userRepository.get("daniil"))
                .thenReturn(Optional.of(user));

        when(passwordEncodeService.match(
                "wrong-password",
                "hashed-password"
        )).thenReturn(false);

        assertThrows(
                IllegalArgumentException.class,
                () -> authService.login("daniil", "wrong-password")
        );
    }

    @Test
    void loginShouldRejectUnknownUser() {
        when(userRepository.get("unknown"))
                .thenReturn(Optional.empty());

        assertThrows(
                NoSuchElementException.class,
                () -> authService.login("unknown", "password123")
        );

        verifyNoInteractions(passwordEncodeService);
    }
}
