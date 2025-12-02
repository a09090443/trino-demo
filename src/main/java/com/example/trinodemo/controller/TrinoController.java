package com.example.trinodemo.controller;

import com.example.trinodemo.service.TrinoService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.sql.SQLException;
import java.util.List;
import java.util.Map;

/**
 * Trino REST API 控制器
 * 提供 Trino 資料查詢相關的 RESTful API 端點
 */
@RestController
@RequestMapping("/api/trino")
@RequiredArgsConstructor
public class TrinoController {

    private final TrinoService trinoService;

    /**
     * 執行自訂 SQL 查詢
     *
     * @param request 包含 SQL 查詢語句的請求物件，格式：{"query": "SELECT ..."}
     * @return 查詢結果或錯誤訊息
     */
    @PostMapping("/query")
    public ResponseEntity<?> executeQuery(@RequestBody Map<String, String> request) {
        try {
            String query = request.get("query");
            if (query == null || query.trim().isEmpty()) {
                return ResponseEntity.badRequest().body("Query cannot be empty");
            }

            List<Map<String, Object>> results = trinoService.executeQuery(query);
            return ResponseEntity.ok(results);
        } catch (SQLException e) {
            return ResponseEntity.internalServerError()
                    .body("Error executing query: " + e.getMessage());
        }
    }

    /**
     * 取得所有可用的 Catalog 列表
     *
     * @return Catalog 名稱列表或錯誤訊息
     */
    @GetMapping("/catalogs")
    public ResponseEntity<?> getCatalogs() {
        try {
            List<String> catalogs = trinoService.getCatalogs();
            return ResponseEntity.ok(catalogs);
        } catch (SQLException e) {
            return ResponseEntity.internalServerError()
                    .body("Error fetching catalogs: " + e.getMessage());
        }
    }

    /**
     * 取得指定 Catalog 下的所有 Schema 列表
     *
     * @param catalog Catalog 名稱
     * @return Schema 名稱列表或錯誤訊息
     */
    @GetMapping("/catalogs/{catalog}/schemas")
    public ResponseEntity<?> getSchemas(@PathVariable String catalog) {
        try {
            List<String> schemas = trinoService.getSchemas(catalog);
            return ResponseEntity.ok(schemas);
        } catch (SQLException e) {
            return ResponseEntity.internalServerError()
                    .body("Error fetching schemas: " + e.getMessage());
        }
    }

    /**
     * 取得指定 Schema 下的所有 Table 列表
     *
     * @param catalog Catalog 名稱
     * @param schema Schema 名稱
     * @return Table 名稱列表或錯誤訊息
     */
    @GetMapping("/catalogs/{catalog}/schemas/{schema}/tables")
    public ResponseEntity<?> getTables(@PathVariable String catalog, @PathVariable String schema) {
        try {
            List<String> tables = trinoService.getTables(catalog, schema);
            return ResponseEntity.ok(tables);
        } catch (SQLException e) {
            return ResponseEntity.internalServerError()
                    .body("Error fetching tables: " + e.getMessage());
        }
    }

    /**
     * 取得指定 Table 的資料內容
     *
     * @param catalog Catalog 名稱
     * @param schema Schema 名稱
     * @param table Table 名稱
     * @param limit 限制返回的資料筆數，預設為 100
     * @return 表格資料或錯誤訊息
     */
    @GetMapping("/catalogs/{catalog}/schemas/{schema}/tables/{table}/data")
    public ResponseEntity<?> getTableData(
            @PathVariable String catalog,
            @PathVariable String schema,
            @PathVariable String table,
            @RequestParam(required = false, defaultValue = "100") Integer limit) {
        try {
            List<Map<String, Object>> data = trinoService.getTableData(catalog, schema, table, limit);
            return ResponseEntity.ok(data);
        } catch (SQLException e) {
            return ResponseEntity.internalServerError()
                    .body("Error fetching table data: " + e.getMessage());
        }
    }
}
