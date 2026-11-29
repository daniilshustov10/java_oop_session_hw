package com.finance.storage;

import java.util.List;

public interface Storage {
    <T> List<T> load(String name, Class<T> type);
    <T> void save(String name, List<T> data);
}
