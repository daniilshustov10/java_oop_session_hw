package com.finance.repositories;

import com.finance.models.User;
import com.finance.storage.Storage;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.util.List;
import java.util.NoSuchElementException;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class UserRepositoryTest {

    private Storage storage;
    private UserRepository repository;

    @BeforeEach
    void setUp() {
        storage = mock(Storage.class);
        repository = new UserRepository(storage);
    }

    @Test
    void createShouldSaveUserInMemory() {
        User user = new User("daniil", "hash");

        User result = repository.create(user);

        assertEquals(user, result);
        assertEquals(user, repository.get("daniil").orElseThrow());
        assertEquals(1, repository.getList().size());
    }

    @Test
    void createShouldRejectDuplicateLogin() {
        repository.create(new User("daniil", "hash1"));

        assertThrows(
                IllegalArgumentException.class,
                () -> repository.create(
                        new User("daniil", "hash2")
                )
        );

        assertEquals(1, repository.getList().size());
    }

    @Test
    void updateShouldReplaceExistingUser() {
        User original = new User("daniil", "old-hash");
        repository.create(original);

        User updated = new User(
                original.id(),
                "daniil",
                "new-hash"
        );

        repository.update(updated);

        assertEquals(
                "new-hash",
                repository.get("daniil").orElseThrow().passwordHash()
        );
    }

    @Test
    void updateShouldRejectMissingUser() {
        assertThrows(
                NoSuchElementException.class,
                () -> repository.update(
                        new User("unknown", "hash")
                )
        );
    }

    @Test
    void deleteShouldRemoveUser() {
        repository.create(new User("daniil", "hash"));

        repository.delete("daniil");

        assertTrue(repository.get("daniil").isEmpty());
        assertTrue(repository.getList().isEmpty());
    }

    @Test
    void deleteShouldRejectMissingUser() {
        assertThrows(
                NoSuchElementException.class,
                () -> repository.delete("unknown")
        );
    }

    @Test
    void loadShouldRestoreUsers() {
        User first = new User("daniil", "hash1");
        User second = new User("alex", "hash2");

        when(storage.load("users", User.class))
                .thenReturn(List.of(first, second));

        repository.load();

        assertEquals(2, repository.getList().size());
        assertEquals(first, repository.get("daniil").orElseThrow());
        assertEquals(second, repository.get("alex").orElseThrow());
    }

    @Test
    void loadShouldReplacePreviousState() {
        repository.create(new User("olduser", "old-hash"));

        User newUser = new User("newuser", "new-hash");

        when(storage.load("users", User.class))
                .thenReturn(List.of(newUser));

        repository.load();

        assertTrue(repository.get("olduser").isEmpty());
        assertEquals(newUser, repository.get("newuser").orElseThrow());
    }

    @Test
    void loadShouldRejectDuplicateLogins() {
        User first = new User("daniil", "hash1");
        User second = new User("daniil", "hash2");

        when(storage.load("users", User.class))
                .thenReturn(List.of(first, second));

        assertThrows(
                IllegalStateException.class,
                repository::load
        );
    }

    @Test
    void failedLoadShouldKeepPreviousState() {
        User existing = new User("existing", "hash");
        repository.create(existing);

        when(storage.load("users", User.class))
                .thenReturn(List.of(
                        new User("duplicate", "hash1"),
                        new User("duplicate", "hash2")
                ));

        assertThrows(
                IllegalStateException.class,
                repository::load
        );

        assertEquals(existing,
                repository.get("existing").orElseThrow());
    }

    @Test
    void saveShouldPassUsersToStorage() {
        User user = new User("daniil", "hash");
        repository.create(user);

        @SuppressWarnings("unchecked")
        ArgumentCaptor<List<User>> captor =
                ArgumentCaptor.forClass(List.class);

        repository.save();

        verify(storage).save(eq("users"), captor.capture());

        assertEquals(List.of(user), captor.getValue());
    }
}