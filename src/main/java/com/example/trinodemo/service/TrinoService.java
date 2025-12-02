package com.example.trinodemo.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.sql.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Trino 資料查詢服務
 * 提供對 Trino 資料庫的查詢操作，包括執行自訂 SQL、取得 catalogs、schemas、tables 及表格資料
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class TrinoService {

    private final Connection trinoConnection;

    /**
     * 執行自訂 SQL 查詢並返回結果
     *
     * @param query 要執行的 SQL 查詢語句
     * @return 查詢結果，以 List<Map> 形式返回，每個 Map 代表一筆資料列
     * @throws SQLException 當查詢執行失敗時拋出
     */
    public List<Map<String, Object>> executeQuery(String query) throws SQLException {
        List<Map<String, Object>> results = new ArrayList<>();

        try (Statement statement = trinoConnection.createStatement();
             ResultSet resultSet = statement.executeQuery(query)) {

            ResultSetMetaData metaData = resultSet.getMetaData();
            int columnCount = metaData.getColumnCount();

            while (resultSet.next()) {
                Map<String, Object> row = new HashMap<>();
                for (int i = 1; i <= columnCount; i++) {
                    String columnName = metaData.getColumnName(i);
                    Object value = resultSet.getObject(i);
                    row.put(columnName, value);
                }
                results.add(row);
            }
        } catch (SQLException e) {
            log.error("Error executing Trino query: {}", query, e);
            throw e;
        }

        return results;
    }

    /**
     * 取得所有可用的 Catalog 列表
     * Catalog 是 Trino 中資料來源的最上層分類
     *
     * @return Catalog 名稱列表
     * @throws SQLException 當查詢執行失敗時拋出
     */
    public List<String> getCatalogs() throws SQLException {
        List<String> catalogs = new ArrayList<>();
        String query = "SHOW CATALOGS";

        List<Map<String, Object>> results = executeQuery(query);
        for (Map<String, Object> row : results) {
            catalogs.add(row.get("Catalog").toString());
        }

        return catalogs;
    }

    /**
     * 取得指定 Catalog 下的所有 Schema 列表
     * Schema 是資料庫中的邏輯分組，位於 Catalog 之下
     *
     * @param catalog Catalog 名稱
     * @return Schema 名稱列表
     * @throws SQLException 當查詢執行失敗時拋出
     */
    public List<String> getSchemas(String catalog) throws SQLException {
        List<String> schemas = new ArrayList<>();
        String query = String.format("SHOW SCHEMAS FROM %s", catalog);

        List<Map<String, Object>> results = executeQuery(query);
        for (Map<String, Object> row : results) {
            schemas.add(row.get("Schema").toString());
        }

        return schemas;
    }

    /**
     * 取得指定 Schema 下的所有 Table 列表
     *
     * @param catalog Catalog 名稱
     * @param schema Schema 名稱
     * @return Table 名稱列表
     * @throws SQLException 當查詢執行失敗時拋出
     */
    public List<String> getTables(String catalog, String schema) throws SQLException {
        List<String> tables = new ArrayList<>();
        String query = String.format("SHOW TABLES FROM %s.%s", catalog, schema);

        List<Map<String, Object>> results = executeQuery(query);
        for (Map<String, Object> row : results) {
            tables.add(row.get("Table").toString());
        }

        return tables;
    }

    /**
     * 取得指定 Table 的資料內容
     *
     * @param catalog Catalog 名稱
     * @param schema Schema 名稱
     * @param table Table 名稱
     * @param limit 限制返回的資料筆數，若為 null 或 0 則不限制
     * @return 表格資料，以 List<Map> 形式返回
     * @throws SQLException 當查詢執行失敗時拋出
     */
    public List<Map<String, Object>> getTableData(String catalog, String schema, String table, Integer limit) throws SQLException {
        String query = String.format("SELECT * FROM %s.%s.%s", catalog, schema, table);
        if (limit != null && limit > 0) {
            query += " LIMIT " + limit;
        }

        return executeQuery(query);
    }
}
