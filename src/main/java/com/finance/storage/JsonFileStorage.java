package com.finance.storage;

import com.fasterxml.jackson.databind.JavaType;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public class JsonFileStorage implements Storage {
    private final ObjectMapper objectMapper;
    private final Path directory;

    public JsonFileStorage(ObjectMapper objectMapper, Path directory) {
        this.objectMapper = objectMapper;
        this.directory = directory;
    }

    @Override
    public <T> List<T> load(String name, Class<T> type) {
        Path path = resolvePath(name);

        if (Files.notExists(path)) {
            return List.of();
        }

        JavaType listType = objectMapper
                .getTypeFactory()
                .constructCollectionType(List.class, type);

        try {
            return objectMapper.readValue(path.toFile(), listType);
        } catch (IOException e) {
            throw new IllegalStateException("Не удалось загрузить данные: " + name, e);
        }
    }

    @Override
    public <T> void save(String name, List<T> data) {
        Path path = resolvePath(name);

        try {
            Files.createDirectories(directory);

            objectMapper
                    .writerWithDefaultPrettyPrinter()
                    .writeValue(path.toFile(), data);

        } catch (IOException e) {
            throw new IllegalStateException("Не удалось сохранить данные: " + name, e);
        }
    }

    private Path resolvePath(String name) {
        if (name == null || !name.matches("[a-zA-Z0-9_-]+")) {
            throw new IllegalArgumentException("Недопустимое имя хранилища");
        }

        return directory.resolve(name + ".json");
    }
}