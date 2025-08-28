package com.solar.ai.controller;

import com.solar.ai.entity.ApiDocument;
import com.solar.ai.service.ApiDocumentService;
import com.solar.ai.service.ConstrainedApiSelectorService;
import com.solar.ai.model.Intent;
import com.solar.ai.model.ApiQuery;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.util.List;
import java.util.Map;
import java.util.HashMap;

@RestController
@RequestMapping("/api/document")
@CrossOrigin(origins = "*")
public class ApiDocumentController {

    @Autowired
    private ApiDocumentService apiDocumentService;
    
    @Autowired
    private ConstrainedApiSelectorService constrainedApiSelector;
    
    @Autowired
    private ObjectMapper objectMapper;

    /**
     * 获取所有活跃的API文档
     */
    @GetMapping("/list")
    public ResponseEntity<List<ApiDocument>> getAllActiveDocuments() {
        try {
            List<ApiDocument> documents = apiDocumentService.getAllActive();
            return ResponseEntity.ok(documents);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    /**
     * 根据ID获取API文档
     */
    @GetMapping("/{id}")
    public ResponseEntity<ApiDocument> getDocumentById(@PathVariable Long id) {
        try {
            ApiDocument document = apiDocumentService.getById(id);
            if (document != null) {
                return ResponseEntity.ok(document);
            } else {
                return ResponseEntity.notFound().build();
            }
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    /**
     * 创建或更新API文档
     */
    @PostMapping("/save")
    public ResponseEntity<ApiDocument> saveDocument(@RequestBody ApiDocument apiDocument) {
        try {
            ApiDocument saved = apiDocumentService.saveApiDocument(apiDocument);
            return ResponseEntity.ok(saved);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    /**
     * 批量保存API文档
     */
    @PostMapping("/batch-save")
    public ResponseEntity<List<ApiDocument>> batchSaveDocuments(@RequestBody List<ApiDocument> apiDocuments) {
        try {
            List<ApiDocument> saved = apiDocumentService.saveApiDocuments(apiDocuments);
            return ResponseEntity.ok(saved);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    /**
     * 删除API文档（软删除）
     */
    @DeleteMapping("/{operationId}")
    public ResponseEntity<String> deleteDocument(@PathVariable String operationId) {
        try {
            apiDocumentService.deleteApiDocument(operationId);
            return ResponseEntity.ok("删除成功");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("删除失败: " + e.getMessage());
        }
    }

    @Autowired
    private com.solar.ai.service.SwaggerImportService swaggerImportService;

    /**
     * 从Swagger文档导入API
     */
    @PostMapping("/import-swagger")
    public ResponseEntity<Map<String, Object>> importFromSwagger(@RequestBody Map<String, Object> swaggerDoc) {
        try {
            // 验证Swagger文档格式
            if (!swaggerImportService.validateSwaggerFormat(swaggerDoc)) {
                Map<String, Object> response = new HashMap<>();
                response.put("success", false);
                response.put("error", "Swagger文档格式不正确");
                return ResponseEntity.badRequest().body(response);
            }
            
            List<ApiDocument> imported = swaggerImportService.importFromSwagger(swaggerDoc);
            Map<String, Object> stats = swaggerImportService.getImportStats(imported);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("importedCount", imported.size());
            response.put("documents", imported);
            response.put("stats", stats);
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("error", e.getMessage());
            response.put("stackTrace", java.util.Arrays.toString(e.getStackTrace()));
            
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * 向量相似度搜索
     */
    @PostMapping("/search-similar")
    public ResponseEntity<List<ApiDocument>> searchSimilar(@RequestBody Map<String, String> request) {
        try {
            String query = request.get("query");
            int limit = Integer.parseInt(request.getOrDefault("limit", "5"));
            
            List<ApiDocument> results = apiDocumentService.searchSimilar(query, limit);
            return ResponseEntity.ok(results);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    /**
     * 全文搜索
     */
    @PostMapping("/search-text")
    public ResponseEntity<List<ApiDocument>> fullTextSearch(@RequestBody Map<String, String> request) {
        try {
            String query = request.get("query");
            int limit = Integer.parseInt(request.getOrDefault("limit", "5"));
            
            List<ApiDocument> results = apiDocumentService.fullTextSearch(query, limit);
            return ResponseEntity.ok(results);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    /**
     * 混合搜索
     */
    @PostMapping("/search-hybrid")
    public ResponseEntity<List<ApiDocument>> hybridSearch(@RequestBody Map<String, String> request) {
        try {
            String query = request.get("query");
            int limit = Integer.parseInt(request.getOrDefault("limit", "5"));
            
            List<ApiDocument> results = apiDocumentService.hybridSearch(query, limit);
            return ResponseEntity.ok(results);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    /**
     * 测试强约束API选择
     */
    @PostMapping("/test-constrained-selection")
    public ResponseEntity<Map<String, Object>> testConstrainedSelection(@RequestBody Map<String, Object> request) {
        try {
            String userQuestion = (String) request.get("userQuestion");
            String historyContext = (String) request.get("historyContext");
            Intent intent = objectMapper.convertValue(request.get("intent"), Intent.class);
            
            ApiQuery selectedApi = constrainedApiSelector.selectConstrainedApi(userQuestion, historyContext, intent);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("selectedApi", selectedApi);
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("error", e.getMessage());
            
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * 根据标签获取API文档
     */
    @GetMapping("/by-tag/{tag}")
    public ResponseEntity<List<ApiDocument>> getDocumentsByTag(@PathVariable String tag) {
        try {
            List<ApiDocument> documents = apiDocumentService.getByTag(tag);
            return ResponseEntity.ok(documents);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    /**
     * 根据方法获取API文档
     */
    @GetMapping("/by-method/{method}")
    public ResponseEntity<List<ApiDocument>> getDocumentsByMethod(@PathVariable String method) {
        try {
            List<ApiDocument> documents = apiDocumentService.getByMethod(method);
            return ResponseEntity.ok(documents);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    /**
     * 获取API文档统计信息
     */
    @GetMapping("/stats")
    public ResponseEntity<Map<String, Object>> getDocumentStats() {
        try {
            List<ApiDocument> allDocuments = apiDocumentService.getAllActive();
            
            Map<String, Object> stats = new HashMap<>();
            stats.put("totalCount", allDocuments.size());
            
            // 按方法统计
            Map<String, Long> methodStats = allDocuments.stream()
                .collect(java.util.stream.Collectors.groupingBy(
                    ApiDocument::getMethod, 
                    java.util.stream.Collectors.counting()
                ));
            stats.put("methodStats", methodStats);
            
            // 按标签统计
            Map<String, Long> tagStats = allDocuments.stream()
                .collect(java.util.stream.Collectors.groupingBy(
                    ApiDocument::getTag, 
                    java.util.stream.Collectors.counting()
                ));
            stats.put("tagStats", tagStats);
            
            return ResponseEntity.ok(stats);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
}
