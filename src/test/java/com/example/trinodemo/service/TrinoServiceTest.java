package com.example.trinodemo.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.sql.*;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

/**
 * TrinoService 單元測試
 * 使用 Mockito 來模擬 JDBC 連線和查詢結果，測試各項 Trino 查詢功能
 */
@ExtendWith(MockitoExtension.class)
class TrinoServiceTest {

    @Mock
    private Connection mockConnection;

    @Mock
    private Statement mockStatement;

    @Mock
    private ResultSet mockResultSet;

    @Mock
    private ResultSetMetaData mockMetaData;

    private TrinoService trinoService;

    /**
     * 測試前準備，初始化 TrinoService 實例
     */
    @BeforeEach
    void setUp() {
        trinoService = new TrinoService(mockConnection);
    }

    /**
     * 測試執行查詢成功的情況
     * 驗證能正確解析查詢結果並返回 List<Map> 格式的資料
     */
    @Test
    void testExecuteQuery_Success() throws SQLException {
        String query = "SELECT * FROM test_table";

        when(mockConnection.createStatement()).thenReturn(mockStatement);
        when(mockStatement.executeQuery(query)).thenReturn(mockResultSet);
        when(mockResultSet.getMetaData()).thenReturn(mockMetaData);
        when(mockMetaData.getColumnCount()).thenReturn(2);
        when(mockMetaData.getColumnName(1)).thenReturn("id");
        when(mockMetaData.getColumnName(2)).thenReturn("name");

        when(mockResultSet.next()).thenReturn(true, true, false);
        when(mockResultSet.getObject(1)).thenReturn(1, 2);
        when(mockResultSet.getObject(2)).thenReturn("test1", "test2");

        List<Map<String, Object>> results = trinoService.executeQuery(query);

        assertNotNull(results);
        assertEquals(2, results.size());
        assertEquals(1, results.get(0).get("id"));
        assertEquals("test1", results.get(0).get("name"));
        assertEquals(2, results.get(1).get("id"));
        assertEquals("test2", results.get(1).get("name"));

        verify(mockConnection).createStatement();
        verify(mockStatement).executeQuery(query);
        verify(mockResultSet).close();
        verify(mockStatement).close();
    }

    /**
     * 測試執行查詢時發生 SQL 異常的情況
     * 驗證異常能正確拋出並被捕獲
     */
    @Test
    void testExecuteQuery_SQLException() throws SQLException {
        String query = "INVALID SQL";

        when(mockConnection.createStatement()).thenReturn(mockStatement);
        when(mockStatement.executeQuery(query)).thenThrow(new SQLException("Syntax error"));

        assertThrows(SQLException.class, () -> trinoService.executeQuery(query));
    }

    /**
     * 測試取得 Catalogs 列表成功的情況
     * 驗證能正確返回 Catalog 名稱列表
     */
    @Test
    void testGetCatalogs_Success() throws SQLException {
        when(mockConnection.createStatement()).thenReturn(mockStatement);
        when(mockStatement.executeQuery(anyString())).thenReturn(mockResultSet);
        when(mockResultSet.getMetaData()).thenReturn(mockMetaData);
        when(mockMetaData.getColumnCount()).thenReturn(1);
        when(mockMetaData.getColumnName(1)).thenReturn("Catalog");

        when(mockResultSet.next()).thenReturn(true, true, false);
        when(mockResultSet.getObject(1)).thenReturn("system", "tpch");

        List<String> catalogs = trinoService.getCatalogs();

        assertNotNull(catalogs);
        assertEquals(2, catalogs.size());
        assertTrue(catalogs.contains("system"));
        assertTrue(catalogs.contains("tpch"));
    }

    /**
     * 測試取得 Schemas 列表成功的情況
     * 驗證能正確返回指定 Catalog 下的 Schema 名稱列表
     */
    @Test
    void testGetSchemas_Success() throws SQLException {
        String catalog = "system";

        when(mockConnection.createStatement()).thenReturn(mockStatement);
        when(mockStatement.executeQuery(anyString())).thenReturn(mockResultSet);
        when(mockResultSet.getMetaData()).thenReturn(mockMetaData);
        when(mockMetaData.getColumnCount()).thenReturn(1);
        when(mockMetaData.getColumnName(1)).thenReturn("Schema");

        when(mockResultSet.next()).thenReturn(true, true, false);
        when(mockResultSet.getObject(1)).thenReturn("information_schema", "runtime");

        List<String> schemas = trinoService.getSchemas(catalog);

        assertNotNull(schemas);
        assertEquals(2, schemas.size());
        assertTrue(schemas.contains("information_schema"));
        assertTrue(schemas.contains("runtime"));
    }

    /**
     * 測試取得 Tables 列表成功的情況
     * 驗證能正確返回指定 Schema 下的 Table 名稱列表
     */
    @Test
    void testGetTables_Success() throws SQLException {
        String catalog = "system";
        String schema = "runtime";

        when(mockConnection.createStatement()).thenReturn(mockStatement);
        when(mockStatement.executeQuery(anyString())).thenReturn(mockResultSet);
        when(mockResultSet.getMetaData()).thenReturn(mockMetaData);
        when(mockMetaData.getColumnCount()).thenReturn(1);
        when(mockMetaData.getColumnName(1)).thenReturn("Table");

        when(mockResultSet.next()).thenReturn(true, true, false);
        when(mockResultSet.getObject(1)).thenReturn("nodes", "queries");

        List<String> tables = trinoService.getTables(catalog, schema);

        assertNotNull(tables);
        assertEquals(2, tables.size());
        assertTrue(tables.contains("nodes"));
        assertTrue(tables.contains("queries"));
    }

    /**
     * 測試取得表格資料時有指定筆數限制的情況
     * 驗證能正確返回指定數量的資料
     */
    @Test
    void testGetTableData_WithLimit() throws SQLException {
        String catalog = "system";
        String schema = "runtime";
        String table = "nodes";
        Integer limit = 10;

        when(mockConnection.createStatement()).thenReturn(mockStatement);
        when(mockStatement.executeQuery(anyString())).thenReturn(mockResultSet);
        when(mockResultSet.getMetaData()).thenReturn(mockMetaData);
        when(mockMetaData.getColumnCount()).thenReturn(2);
        when(mockMetaData.getColumnName(1)).thenReturn("node_id");
        when(mockMetaData.getColumnName(2)).thenReturn("http_uri");

        when(mockResultSet.next()).thenReturn(true, false);
        when(mockResultSet.getObject(1)).thenReturn("node1");
        when(mockResultSet.getObject(2)).thenReturn("http://localhost:8080");

        List<Map<String, Object>> data = trinoService.getTableData(catalog, schema, table, limit);

        assertNotNull(data);
        assertEquals(1, data.size());
        assertEquals("node1", data.get(0).get("node_id"));
        assertEquals("http://localhost:8080", data.get(0).get("http_uri"));
    }

    /**
     * 測試取得表格資料時沒有指定筆數限制的情況
     * 驗證能正確返回所有資料
     */
    @Test
    void testGetTableData_WithoutLimit() throws SQLException {
        String catalog = "system";
        String schema = "runtime";
        String table = "nodes";

        when(mockConnection.createStatement()).thenReturn(mockStatement);
        when(mockStatement.executeQuery(anyString())).thenReturn(mockResultSet);
        when(mockResultSet.getMetaData()).thenReturn(mockMetaData);
        when(mockMetaData.getColumnCount()).thenReturn(1);
        when(mockMetaData.getColumnName(1)).thenReturn("node_id");

        when(mockResultSet.next()).thenReturn(true, false);
        when(mockResultSet.getObject(1)).thenReturn("node1");

        List<Map<String, Object>> data = trinoService.getTableData(catalog, schema, table, null);

        assertNotNull(data);
        assertEquals(1, data.size());
    }
}
