package com.example.trinodemo.controller;

import com.example.trinodemo.service.TrinoService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.sql.SQLException;
import java.util.*;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * TrinoController 單元測試
 * 使用 MockMvc 進行 REST API 端點測試，模擬 HTTP 請求並驗證回應
 */
@WebMvcTest(TrinoController.class)
class TrinoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private TrinoService trinoService;

    /**
     * 測試執行查詢 API 成功的情況
     * 驗證 API 能正確接收查詢請求並返回結果
     */
    @Test
    void testExecuteQuery_Success() throws Exception {
        Map<String, String> request = new HashMap<>();
        request.put("query", "SELECT * FROM test");

        List<Map<String, Object>> mockResults = new ArrayList<>();
        Map<String, Object> row = new HashMap<>();
        row.put("id", 1);
        row.put("name", "test");
        mockResults.add(row);

        when(trinoService.executeQuery("SELECT * FROM test")).thenReturn(mockResults);

        mockMvc.perform(post("/api/trino/query")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].name").value("test"));
    }

    /**
     * 測試執行查詢 API 傳入空查詢字串的情況
     * 驗證 API 能正確返回 400 Bad Request 錯誤
     */
    @Test
    void testExecuteQuery_EmptyQuery() throws Exception {
        Map<String, String> request = new HashMap<>();
        request.put("query", "");

        mockMvc.perform(post("/api/trino/query")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(content().string("Query cannot be empty"));
    }

    /**
     * 測試執行查詢 API 未傳入查詢字串的情況
     * 驗證 API 能正確處理 null 值並返回錯誤訊息
     */
    @Test
    void testExecuteQuery_NullQuery() throws Exception {
        Map<String, String> request = new HashMap<>();

        mockMvc.perform(post("/api/trino/query")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(content().string("Query cannot be empty"));
    }

    /**
     * 測試執行查詢時發生 SQL 異常的情況
     * 驗證 API 能正確處理異常並返回 500 Internal Server Error
     */
    @Test
    void testExecuteQuery_SQLException() throws Exception {
        Map<String, String> request = new HashMap<>();
        request.put("query", "INVALID SQL");

        when(trinoService.executeQuery(anyString())).thenThrow(new SQLException("Syntax error"));

        mockMvc.perform(post("/api/trino/query")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isInternalServerError())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Error executing query")));
    }

    /**
     * 測試取得 Catalogs 列表 API 成功的情況
     * 驗證 API 能正確返回 Catalog 列表
     */
    @Test
    void testGetCatalogs_Success() throws Exception {
        List<String> mockCatalogs = Arrays.asList("system", "tpch", "memory");

        when(trinoService.getCatalogs()).thenReturn(mockCatalogs);

        mockMvc.perform(get("/api/trino/catalogs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0]").value("system"))
                .andExpect(jsonPath("$[1]").value("tpch"))
                .andExpect(jsonPath("$[2]").value("memory"));
    }

    /**
     * 測試取得 Catalogs 時發生 SQL 異常的情況
     * 驗證 API 能正確處理異常並返回錯誤訊息
     */
    @Test
    void testGetCatalogs_SQLException() throws Exception {
        when(trinoService.getCatalogs()).thenThrow(new SQLException("Connection error"));

        mockMvc.perform(get("/api/trino/catalogs"))
                .andExpect(status().isInternalServerError())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Error fetching catalogs")));
    }

    /**
     * 測試取得 Schemas 列表 API 成功的情況
     * 驗證 API 能正確返回指定 Catalog 下的 Schema 列表
     */
    @Test
    void testGetSchemas_Success() throws Exception {
        List<String> mockSchemas = Arrays.asList("information_schema", "runtime");

        when(trinoService.getSchemas("system")).thenReturn(mockSchemas);

        mockMvc.perform(get("/api/trino/catalogs/system/schemas"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0]").value("information_schema"))
                .andExpect(jsonPath("$[1]").value("runtime"));
    }

    /**
     * 測試取得 Schemas 時發生 SQL 異常的情況
     * 驗證 API 能正確處理異常並返回錯誤訊息
     */
    @Test
    void testGetSchemas_SQLException() throws Exception {
        when(trinoService.getSchemas(anyString())).thenThrow(new SQLException("Connection error"));

        mockMvc.perform(get("/api/trino/catalogs/system/schemas"))
                .andExpect(status().isInternalServerError())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Error fetching schemas")));
    }

    /**
     * 測試取得 Tables 列表 API 成功的情況
     * 驗證 API 能正確返回指定 Schema 下的 Table 列表
     */
    @Test
    void testGetTables_Success() throws Exception {
        List<String> mockTables = Arrays.asList("nodes", "queries", "tasks");

        when(trinoService.getTables("system", "runtime")).thenReturn(mockTables);

        mockMvc.perform(get("/api/trino/catalogs/system/schemas/runtime/tables"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0]").value("nodes"))
                .andExpect(jsonPath("$[1]").value("queries"))
                .andExpect(jsonPath("$[2]").value("tasks"));
    }

    /**
     * 測試取得 Tables 時發生 SQL 異常的情況
     * 驗證 API 能正確處理異常並返回錯誤訊息
     */
    @Test
    void testGetTables_SQLException() throws Exception {
        when(trinoService.getTables(anyString(), anyString())).thenThrow(new SQLException("Connection error"));

        mockMvc.perform(get("/api/trino/catalogs/system/schemas/runtime/tables"))
                .andExpect(status().isInternalServerError())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Error fetching tables")));
    }

    /**
     * 測試取得表格資料 API 成功的情況
     * 驗證 API 能正確返回表格資料內容
     */
    @Test
    void testGetTableData_Success() throws Exception {
        List<Map<String, Object>> mockData = new ArrayList<>();
        Map<String, Object> row1 = new HashMap<>();
        row1.put("node_id", "node1");
        row1.put("http_uri", "http://localhost:8080");
        mockData.add(row1);

        when(trinoService.getTableData("system", "runtime", "nodes", 100)).thenReturn(mockData);

        mockMvc.perform(get("/api/trino/catalogs/system/schemas/runtime/tables/nodes/data"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].node_id").value("node1"))
                .andExpect(jsonPath("$[0].http_uri").value("http://localhost:8080"));
    }

    /**
     * 測試取得表格資料時自訂筆數限制的情況
     * 驗證 API 能正確處理 limit 參數
     */
    @Test
    void testGetTableData_WithCustomLimit() throws Exception {
        List<Map<String, Object>> mockData = new ArrayList<>();

        when(trinoService.getTableData("system", "runtime", "nodes", 50)).thenReturn(mockData);

        mockMvc.perform(get("/api/trino/catalogs/system/schemas/runtime/tables/nodes/data")
                        .param("limit", "50"))
                .andExpect(status().isOk());
    }

    /**
     * 測試取得表格資料時發生 SQL 異常的情況
     * 驗證 API 能正確處理異常並返回錯誤訊息
     */
    @Test
    void testGetTableData_SQLException() throws Exception {
        when(trinoService.getTableData(anyString(), anyString(), anyString(), anyInt()))
                .thenThrow(new SQLException("Connection error"));

        mockMvc.perform(get("/api/trino/catalogs/system/schemas/runtime/tables/nodes/data"))
                .andExpect(status().isInternalServerError())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Error fetching table data")));
    }
}
