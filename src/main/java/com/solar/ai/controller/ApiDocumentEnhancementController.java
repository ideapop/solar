package com.solar.ai.controller;

import com.solar.ai.entity.ApiDocument;
import com.solar.ai.service.ApiDocumentService;
import com.solar.ai.service.SwaggerImportService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.HashMap;
import java.util.Set;

@RestController
@RequestMapping("/api/document/enhancement")
@CrossOrigin(origins = "*")
public class ApiDocumentEnhancementController {

    @Autowired
    private ApiDocumentService apiDocumentService;
    
    @Autowired
    private SwaggerImportService swaggerImportService;

    /**
     * 批量补充API文档信息
     */
    @PostMapping("/batch-enhance")
    public ResponseEntity<Map<String, Object>> batchEnhanceDocuments(@RequestBody List<ApiDocument> enhancedDocs) {
        try {
            List<ApiDocument> saved = apiDocumentService.saveApiDocuments(enhancedDocs);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("enhancedCount", saved.size());
            response.put("documents", saved);
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("error", e.getMessage());
            
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * 补充单个API文档
     */
    @PostMapping("/enhance/{operationId}")
    public ResponseEntity<ApiDocument> enhanceDocument(@PathVariable String operationId, 
                                                      @RequestBody ApiDocument enhancedDoc) {
        try {
            ApiDocument existing = apiDocumentService.getByOperationId(operationId);
            if (existing == null) {
                return ResponseEntity.notFound().build();
            }
            
            // 合并信息
            mergeApiDocument(existing, enhancedDoc);
            ApiDocument saved = apiDocumentService.saveApiDocument(existing);
            
            return ResponseEntity.ok(saved);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    /**
     * 获取需要补充的API文档列表
     */
    @GetMapping("/needs-enhancement")
    public ResponseEntity<List<ApiDocument>> getDocumentsNeedingEnhancement() {
        try {
            List<ApiDocument> allDocs = apiDocumentService.getAllActive();
            
            // 过滤出需要补充的文档（缺少描述、字段信息等）
            List<ApiDocument> needsEnhancement = allDocs.stream()
                .filter(doc -> needsEnhancement(doc))
                .toList();
            
            return ResponseEntity.ok(needsEnhancement);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    /**
     * 验证API文档完整性
     */
    @GetMapping("/validate/{operationId}")
    public ResponseEntity<Map<String, Object>> validateDocument(@PathVariable String operationId) {
        try {
            ApiDocument doc = apiDocumentService.getByOperationId(operationId);
            if (doc == null) {
                return ResponseEntity.notFound().build();
            }
            
            Map<String, Object> validation = validateApiDocument(doc);
            
            return ResponseEntity.ok(validation);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    /**
     * 生成API文档模板
     */
    @PostMapping("/generate-template")
    public ResponseEntity<Map<String, Object>> generateTemplate(@RequestBody Map<String, String> request) {
        try {
            String operationId = request.get("operationId");
            String path = request.get("path");
            String method = request.get("method");
            
            ApiDocument template = generateApiDocumentTemplate(operationId, path, method);
            
            Map<String, Object> response = new HashMap<>();
            response.put("template", template);
            response.put("suggestions", generateSuggestions(path, method));
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("error", e.getMessage());
            
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * 合并API文档信息
     */
    private void mergeApiDocument(ApiDocument existing, ApiDocument enhanced) {
        if (enhanced.getSummary() != null) {
            existing.setSummary(enhanced.getSummary());
        }
        if (enhanced.getDescription() != null) {
            existing.setDescription(enhanced.getDescription());
        }
        if (enhanced.getBusinessTerms() != null) {
            existing.setBusinessTerms(enhanced.getBusinessTerms());
        }
        if (enhanced.getFieldsJson() != null) {
            existing.setFieldsJson(enhanced.getFieldsJson());
        }
        if (enhanced.getExamplesJson() != null) {
            existing.setExamplesJson(enhanced.getExamplesJson());
        }
    }

    /**
     * 判断是否需要补充
     */
    private boolean needsEnhancement(ApiDocument doc) {
        return doc.getDescription() == null || 
               doc.getDescription().trim().isEmpty() ||
               doc.getBusinessTerms() == null ||
               doc.getBusinessTerms().trim().isEmpty() ||
               doc.getFieldsJson() == null ||
               doc.getExamplesJson() == null;
    }

    /**
     * 验证API文档
     */
    private Map<String, Object> validateApiDocument(ApiDocument doc) {
        Map<String, Object> validation = new HashMap<>();
        List<String> issues = new java.util.ArrayList<>();
        
        // 检查基本信息
        if (doc.getSummary() == null || doc.getSummary().trim().isEmpty()) {
            issues.add("缺少API摘要");
        }
        if (doc.getDescription() == null || doc.getDescription().trim().isEmpty()) {
            issues.add("缺少API描述");
        }
        if (doc.getBusinessTerms() == null || doc.getBusinessTerms().trim().isEmpty()) {
            issues.add("缺少业务术语");
        }
        
        // 检查字段信息
        if (doc.getFieldsJson() == null) {
            issues.add("缺少字段信息");
        }
        
        // 检查示例信息
        if (doc.getExamplesJson() == null) {
            issues.add("缺少示例信息");
        }
        
        validation.put("operationId", doc.getOperationId());
        validation.put("isValid", issues.isEmpty());
        validation.put("issues", issues);
        validation.put("completeness", calculateCompleteness(doc));
        
        return validation;
    }

    /**
     * 计算完整性
     */
    private double calculateCompleteness(ApiDocument doc) {
        int totalFields = 5; // summary, description, businessTerms, fieldsJson, examplesJson
        int completedFields = 0;
        
        if (doc.getSummary() != null && !doc.getSummary().trim().isEmpty()) {
            completedFields++;
        }
        if (doc.getDescription() != null && !doc.getDescription().trim().isEmpty()) {
            completedFields++;
        }
        if (doc.getBusinessTerms() != null && !doc.getBusinessTerms().trim().isEmpty()) {
            completedFields++;
        }
        if (doc.getFieldsJson() != null) {
            completedFields++;
        }
        if (doc.getExamplesJson() != null) {
            completedFields++;
        }
        
        return (double) completedFields / totalFields;
    }

    /**
     * 生成API文档模板
     */
    private ApiDocument generateApiDocumentTemplate(String operationId, String path, String method) {
        ApiDocument template = new ApiDocument();
        template.setOperationId(operationId);
        template.setPath(path);
        template.setMethod(method);
        
        // 根据路径生成建议的摘要和描述
        String summary = generateSuggestedSummary(path, method);
        String description = generateSuggestedDescription(path, method);
        String businessTerms = generateSuggestedBusinessTerms(path);
        
        template.setSummary(summary);
        template.setDescription(description);
        template.setBusinessTerms(businessTerms);
        
        // 生成字段模板
        template.setFieldsJson(generateFieldsTemplate(path, method));
        
        // 生成示例模板
        template.setExamplesJson(generateExamplesTemplate(path, method));
        
        return template;
    }

    /**
     * 生成建议的摘要
     */
    private String generateSuggestedSummary(String path, String method) {
        String[] pathParts = path.split("/");
        String resource = pathParts[pathParts.length - 1];
        
        switch (method) {
            case "GET":
                return "获取" + resource + "信息";
            case "POST":
                return "创建" + resource;
            case "PUT":
                return "更新" + resource;
            case "DELETE":
                return "删除" + resource;
            default:
                return "操作" + resource;
        }
    }

    /**
     * 生成建议的描述
     */
    private String generateSuggestedDescription(String path, String method) {
        String summary = generateSuggestedSummary(path, method);
        return summary + "，支持分页和筛选功能";
    }

    /**
     * 生成建议的业务术语
     */
    private String generateSuggestedBusinessTerms(String path) {
        Set<String> terms = new java.util.HashSet<>();
        
        if (path.contains("power")) {
            terms.add("发电量,功率");
        }
        if (path.contains("efficiency")) {
            terms.add("效率,PR值");
        }
        if (path.contains("alerts")) {
            terms.add("告警,故障");
        }
        if (path.contains("weather")) {
            terms.add("天气,温度");
        }
        if (path.contains("statistics")) {
            terms.add("统计,分析");
        }
        
        return String.join(",", terms);
    }

    /**
     * 生成字段模板
     */
    private Map<String, Object> generateFieldsTemplate(String path, String method) {
        Map<String, Object> template = new HashMap<>();
        
        // 路径参数
        Map<String, Object> pathParams = new HashMap<>();
        if (path.contains("{plantId}")) {
            Map<String, Object> plantIdParam = new HashMap<>();
            plantIdParam.put("name", "plantId");
            plantIdParam.put("description", "电站ID");
            plantIdParam.put("type", "string");
            plantIdParam.put("required", true);
            pathParams.put("plantId", plantIdParam);
        }
        
        if (!pathParams.isEmpty()) {
            template.put("pathParameters", pathParams);
        }
        
        // 查询参数
        Map<String, Object> queryParams = new HashMap<>();
        if (path.contains("power") || path.contains("efficiency")) {
            Map<String, Object> timeParam = new HashMap<>();
            timeParam.put("name", "startTime");
            timeParam.put("description", "开始时间");
            timeParam.put("type", "string");
            timeParam.put("required", false);
            queryParams.put("startTime", timeParam);
            
            Map<String, Object> endTimeParam = new HashMap<>();
            endTimeParam.put("name", "endTime");
            endTimeParam.put("description", "结束时间");
            endTimeParam.put("type", "string");
            endTimeParam.put("required", false);
            queryParams.put("endTime", endTimeParam);
        }
        
        if (!queryParams.isEmpty()) {
            template.put("queryParameters", queryParams);
        }
        
        return template;
    }

    /**
     * 生成示例模板
     */
    private Map<String, Object> generateExamplesTemplate(String path, String method) {
        Map<String, Object> template = new HashMap<>();
        
        // 成功响应
        Map<String, Object> successResponse = new HashMap<>();
        successResponse.put("description", "操作成功");
        
        Map<String, Object> schema = new HashMap<>();
        schema.put("type", "object");
        schema.put("properties", new HashMap<>());
        successResponse.put("schema", schema);
        
        template.put("200", successResponse);
        
        // 错误响应
        Map<String, Object> errorResponse = new HashMap<>();
        errorResponse.put("description", "操作失败");
        template.put("400", errorResponse);
        
        return template;
    }

    /**
     * 生成建议
     */
    private List<String> generateSuggestions(String path, String method) {
        List<String> suggestions = new java.util.ArrayList<>();
        
        if (path.contains("power")) {
            suggestions.add("建议添加时间范围参数：startTime, endTime");
            suggestions.add("建议添加聚合方式参数：aggregation (hour, day, month)");
        }
        
        if (path.contains("efficiency")) {
            suggestions.add("建议添加效率类型参数：efficiencyType (PR, CUF)");
        }
        
        if (path.contains("alerts")) {
            suggestions.add("建议添加告警级别参数：level (info, warning, error)");
            suggestions.add("建议添加告警状态参数：status (active, resolved)");
        }
        
        return suggestions;
    }
}
