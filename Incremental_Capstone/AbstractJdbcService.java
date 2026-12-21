package com.travelmate.dao;

import java.sql.SQLException;
import java.util.List;
import java.util.Map;

public abstract class AbstractJdbcService implements CrudService {
    protected final JdbcRepository repository;
    private final String table;

    protected AbstractJdbcService(String table) {
        this.repository = new JdbcRepository();
        this.table = table;
    }

    @Override public List<Map<String, Object>> getAll() throws SQLException {
        return repository.findAll(table);
    }
    @Override public Map<String, Object> getById(int id) throws SQLException {
        Map<String, Object> result = repository.findById(table, id);
        if (result.isEmpty()) throw new IllegalArgumentException(table + " record not found for ID " + id);
        return result;
    }
    @Override public int add(Map<String, Object> values) throws SQLException {
        return repository.insert(table, values);
    }
    @Override public boolean update(int id, Map<String, Object> values) throws SQLException {
        return repository.update(table, id, values);
    }
    @Override public boolean delete(int id) throws SQLException {
        return repository.delete(table, id);
    }
}
