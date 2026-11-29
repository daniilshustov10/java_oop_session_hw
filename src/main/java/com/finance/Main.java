package com.finance;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.finance.app.ApplicationRunner;
import com.finance.cli.ConsoleRunner;
import com.finance.models.Wallet;
import com.finance.repositories.PersistentRepository;
import com.finance.repositories.UserRepository;
import com.finance.repositories.WalletRepository;
import com.finance.services.auth.AuthService;
import com.finance.services.auth.AuthServiceImpl;
import com.finance.services.budget.BudgetService;
import com.finance.services.budget.BudgetServiceImpl;
import com.finance.services.category.CategoryService;
import com.finance.services.category.CategoryServiceImpl;
import com.finance.services.passwordencode.BCryptPasswordEncodeService;
import com.finance.services.passwordencode.PasswordEncodeService;
import com.finance.services.statistics.StatisticsService;
import com.finance.services.statistics.StatisticsServiceImpl;
import com.finance.services.wallet.WalletService;
import com.finance.services.wallet.WalletServiceImpl;
import com.finance.storage.JsonFileStorage;
import com.finance.storage.Storage;
import com.finance.storage.jackson.WalletMixIn;

import java.nio.file.Path;
import java.util.List;

//TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or
// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.
public class Main {
    public static void main(String[] args) {
        ObjectMapper objectMapper = new ObjectMapper();
        objectMapper.registerModule(new JavaTimeModule());
        objectMapper.addMixIn(Wallet.class, WalletMixIn.class);
        objectMapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);

        Storage storage = new JsonFileStorage(objectMapper, Path.of("data"));

        PasswordEncodeService passwordEncodeService = new BCryptPasswordEncodeService();

        UserRepository userRepository = new UserRepository(storage);
        WalletRepository walletRepository = new WalletRepository(storage);

        AuthService authService = new AuthServiceImpl(userRepository, walletRepository, passwordEncodeService);
        CategoryService categoryService = new CategoryServiceImpl(walletRepository);
        BudgetService budgetService = new BudgetServiceImpl(walletRepository);
        WalletService walletService = new WalletServiceImpl(walletRepository);
        StatisticsService statisticsService = new StatisticsServiceImpl(walletRepository);

        ApplicationRunner applicationRunner = new ConsoleRunner(
                authService,
                categoryService,
                budgetService,
                walletService,
                statisticsService
        );

        List<PersistentRepository> persistentRepositories = List.of(userRepository, walletRepository);

        try {
            persistentRepositories.forEach(PersistentRepository::load);

            applicationRunner.start();
        } finally {
            persistentRepositories.forEach(PersistentRepository::save);
        }
    }
}