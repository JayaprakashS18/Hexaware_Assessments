package com.travelmate.dao;

import java.sql.SQLException;
import java.util.List;
import java.util.Map;

public interface CrudService {
    List<Map<String, Object>> getAll() throws SQLException;
    Map<String, Object> getById(int id) throws SQLException;
    int add(Map<String, Object> values) throws SQLException;
    boolean update(int id, Map<String, Object> values) throws SQLException;
    boolean delete(int id) throws SQLException;
}
