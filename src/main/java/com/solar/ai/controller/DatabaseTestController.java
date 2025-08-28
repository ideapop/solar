package com.solar.ai.controller;

import com.solar.ai.entity.ApiDocument;
import com.solar.ai.service.ApiDocumentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 数据库测试控制器
 * 提供数据库连接和功能测试的API端点
 */
@RestController
@RequestMapping("/api/database")
public class DatabaseTestController {

    @Autowired
    private ApiDocumentService apiDocumentService;

    /**
     * 测试数据库连接
     */
    @GetMapping("/test-connection")
    public ResponseEntity<Map<String, Object>> testConnection() {
        Map<String, Object> result = new HashMap<>();
        
        try {
            boolean connected = apiDocumentService.checkDatabaseConnection();
            result.put("connected", connected);
            result.put("message", connected ? "数据库连接成功" : "数据库连接失败");
            result.put("timestamp", System.currentTimeMillis());
            
            if (connected) {
                // 获取统计信息
                Map<String, Object> stats = apiDocumentService.getStatistics();
                result.put("statistics", stats);
                
                return ResponseEntity.ok(result);
            } else {
                return ResponseEntity.status(500).body(result);
            }
        } catch (Exception e) {
            result.put("connected", false);
            result.put("message", "数据库连接异常: " + e.getMessage());
            result.put("error", e.getClass().getSimpleName());
            result.put("timestamp", System.currentTimeMillis());
            
            return ResponseEntity.status(500).body(result);
        }
    }

    /**
     * 获取数据库统计信息
     */
    @GetMapping("/statistics")
    public ResponseEntity<Map<String, Object>> getStatistics() {
        try {
            Map<String, Object> stats = apiDocumentService.getStatistics();
            return ResponseEntity.ok(stats);
        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("error", "获取统计信息失败: " + e.getMessage());
            return ResponseEntity.status(500).body(error);
        }
    }

    /**
     * 测试CRUD操作
     */
    @PostMapping("/test-crud")
    public ResponseEntity<Map<String, Object>> testCrud() {
        Map<String, Object> result = new HashMap<>();
        
        try {
            // 创建测试文档
            ApiDocument testDoc = new ApiDocument();
            testDoc.setOperationId("crudTest_" + System.currentTimeMillis());
            testDoc.setMethod("GET");
            testDoc.setPath("/api/test/crud");
            testDoc.setTag("CRUD测试");
            testDoc.setSummary("CRUD操作测试");
            testDoc.setDescription("用于测试数据库CRUD操作的API");
            testDoc.setBusinessTerms("测试,CRUD,数据库");
            testDoc.setVersion("1.0");

            // 保存文档
            ApiDocument saved = apiDocumentService.saveApiDocument(testDoc);
            result.put("created", true);
            result.put("documentId", saved.getId());
            result.put("operationId", saved.getOperationId());

            // 查询文档
            ApiDocument found = apiDocumentService.getApiDocumentByOperationId(saved.getOperationId());
            result.put("found", found != null);

            // 更新文档
            if (found != null) {
                found.setSummary("更新后的摘要");
                ApiDocument updated = apiDocumentService.saveApiDocument(found);
                result.put("updated", updated.getSummary().equals("更新后的摘要"));
            }

            // 删除文档（逻辑删除）
            apiDocumentService.deleteApiDocument(saved.getOperationId());
            ApiDocument deleted = apiDocumentService.getApiDocumentByOperationId(saved.getOperationId());
            result.put("deleted", deleted == null);

            result.put("message", "CRUD测试完成");
            result.put("success", true);

            return ResponseEntity.ok(result);
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "CRUD测试失败: " + e.getMessage());
            result.put("error", e.getClass().getSimpleName());
            
            return ResponseEntity.status(500).body(result);
        }
    }

    /**
     * 测试搜索功能
     */
    @GetMapping("/test-search")
    public ResponseEntity<Map<String, Object>> testSearch(@RequestParam(defaultValue = "API") String query) {
        Map<String, Object> result = new HashMap<>();
        
        try {
            // 全文搜索测试
            List<ApiDocument> textResults = apiDocumentService.fullTextSearch(query, 5);
            result.put("fullTextSearchResults", textResults.size());
            result.put("fullTextSearchData", textResults);

            // 简单搜索测试
            List<ApiDocument> simpleResults = apiDocumentService.simpleSearch(query, 5);
            result.put("simpleSearchResults", simpleResults.size());

            // 混合搜索测试
            List<ApiDocument> hybridResults = apiDocumentService.hybridSearch(query, 5);
            result.put("hybridSearchResults", hybridResults.size());

            result.put("query", query);
            result.put("message", "搜索测试完成");
            result.put("success", true);

            return ResponseEntity.ok(result);
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "搜索测试失败: " + e.getMessage());
            result.put("error", e.getClass().getSimpleName());
            
            return ResponseEntity.status(500).body(result);
        }
    }

    /**
     * 获取所有API文档
     */
    @GetMapping("/all-docs")
    public ResponseEntity<List<ApiDocument>> getAllDocs() {
        try {
            List<ApiDocument> docs = apiDocumentService.getAllActive();
            return ResponseEntity.ok(docs);
        } catch (Exception e) {
            return ResponseEntity.status(500).build();
        }
    }

    /**
     * 数据库健康检查
     */
    @GetMapping("/health")
    public ResponseEntity<Map<String, Object>> healthCheck() {
        Map<String, Object> health = new HashMap<>();
        
        try {
            boolean dbConnected = apiDocumentService.checkDatabaseConnection();
            
            health.put("database", dbConnected ? "UP" : "DOWN");
            health.put("timestamp", System.currentTimeMillis());
            
            if (dbConnected) {
                long count = apiDocumentService.getStatistics()
                    .get("totalCount") != null ? 
                    (Long) apiDocumentService.getStatistics().get("totalCount") : 0L;
                health.put("documentCount", count);
            }
            
            health.put("status", dbConnected ? "HEALTHY" : "UNHEALTHY");
            
            return ResponseEntity.ok(health);
        } catch (Exception e) {
            health.put("database", "ERROR");
            health.put("error", e.getMessage());
            health.put("status", "UNHEALTHY");
            health.put("timestamp", System.currentTimeMillis());
            
            return ResponseEntity.status(500).body(health);
        }
    }
}

