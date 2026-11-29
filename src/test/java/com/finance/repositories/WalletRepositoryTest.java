package com.finance.repositories;

import com.finance.models.Wallet;
import com.finance.storage.Storage;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class WalletRepositoryTest {

    private Storage storage;
    private WalletRepository repository;

    @BeforeEach
    void setUp() {
        storage = mock(Storage.class);
        repository = new WalletRepository(storage);
    }

    @Test
    void createShouldSaveWalletInMemory() {
        UUID userId = UUID.randomUUID();
        Wallet wallet = new Wallet(userId);

        repository.create(wallet);

        assertSame(
                wallet,
                repository.get(userId).orElseThrow()
        );
    }

    @Test
    void createShouldRejectSecondWalletForSameUser() {
        UUID userId = UUID.randomUUID();

        repository.create(new Wallet(userId));

        assertThrows(
                IllegalArgumentException.class,
                () -> repository.create(new Wallet(userId))
        );

        assertEquals(1, repository.getList().size());
    }

    @Test
    void updateShouldReplaceExistingWallet() {
        UUID userId = UUID.randomUUID();
        Wallet original = new Wallet(userId);
        Wallet replacement = new Wallet(userId);

        repository.create(original);
        repository.update(replacement);

        assertSame(
                replacement,
                repository.get(userId).orElseThrow()
        );
    }

    @Test
    void updateShouldRejectMissingWallet() {
        assertThrows(
                NoSuchElementException.class,
                () -> repository.update(
                        new Wallet(UUID.randomUUID())
                )
        );
    }

    @Test
    void deleteShouldRemoveWallet() {
        UUID userId = UUID.randomUUID();
        repository.create(new Wallet(userId));

        repository.delete(userId);

        assertTrue(repository.get(userId).isEmpty());
    }

    @Test
    void deleteShouldRejectMissingWallet() {
        assertThrows(
                NoSuchElementException.class,
                () -> repository.delete(UUID.randomUUID())
        );
    }

    @Test
    void loadShouldRestoreWallets() {
        Wallet first = new Wallet(UUID.randomUUID());
        Wallet second = new Wallet(UUID.randomUUID());

        when(storage.load("wallets", Wallet.class))
                .thenReturn(List.of(first, second));

        repository.load();

        assertEquals(2, repository.getList().size());
        assertSame(
                first,
                repository.get(first.getUserId()).orElseThrow()
        );
        assertSame(
                second,
                repository.get(second.getUserId()).orElseThrow()
        );
    }

    @Test
    void loadShouldRejectDuplicateUserIds() {
        UUID userId = UUID.randomUUID();

        when(storage.load("wallets", Wallet.class))
                .thenReturn(List.of(
                        new Wallet(userId),
                        new Wallet(userId)
                ));

        assertThrows(
                IllegalStateException.class,
                repository::load
        );
    }

    @Test
    void failedLoadShouldKeepPreviousState() {
        Wallet existing = new Wallet(UUID.randomUUID());
        repository.create(existing);

        UUID duplicateUserId = UUID.randomUUID();

        when(storage.load("wallets", Wallet.class))
                .thenReturn(List.of(
                        new Wallet(duplicateUserId),
                        new Wallet(duplicateUserId)
                ));

        assertThrows(
                IllegalStateException.class,
                repository::load
        );

        assertSame(
                existing,
                repository.get(existing.getUserId()).orElseThrow()
        );
    }

    @Test
    void saveShouldPassWalletsToStorage() {
        Wallet wallet = new Wallet(UUID.randomUUID());
        repository.create(wallet);

        @SuppressWarnings("unchecked")
        ArgumentCaptor<List<Wallet>> captor =
                ArgumentCaptor.forClass(List.class);

        repository.save();

        verify(storage).save(eq("wallets"), captor.capture());

        assertEquals(1, captor.getValue().size());
        assertSame(wallet, captor.getValue().get(0));
    }
}