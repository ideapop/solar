package com.solar.ai.service;

import com.solar.ai.model.ApiMetadata;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.JsonNode;

import java.util.*;

@Service
public class SwaggerImportService {

    @Autowired
    private ObjectMapper objectMapper;

    public List<ApiMetadata> importFromSwagger(String swaggerJson) {
        List<ApiMetadata> apis = new ArrayList<>();
        
        try {
            JsonNode swaggerNode = objectMapper.readTree(swaggerJson);
            
            // 解析paths
            JsonNode pathsNode = swaggerNode.get("paths");
            if (pathsNode != null) {
                Iterator<Map.Entry<String, JsonNode>> paths = pathsNode.fields();
                
                while (paths.hasNext()) {
                    Map.Entry<String, JsonNode> pathEntry = paths.next();
                    String path = pathEntry.getKey();
                    JsonNode pathNode = pathEntry.getValue();
                    
                    // 解析HTTP方法
                    Iterator<Map.Entry<String, JsonNode>> methods = pathNode.fields();
                    while (methods.hasNext()) {
                        Map.Entry<String, JsonNode> methodEntry = methods.next();
                        String method = methodEntry.getKey().toUpperCase();
                        JsonNode methodNode = methodEntry.getValue();
                        
                        ApiMetadata api = parseApiMetadata(path, method, methodNode);
                        if (api != null) {
                            apis.add(api);
                        }
                    }
                }
            }
            
        } catch (Exception e) {
            throw new RuntimeException("Swagger导入失败: " + e.getMessage(), e);
        }
        
        return apis;
    }

    private ApiMetadata parseApiMetadata(String path, String method, JsonNode methodNode) {
        ApiMetadata api = new ApiMetadata();
        api.setPath(path);
        api.setMethod(method);
        
        // 解析描述
        if (methodNode.has("summary")) {
            api.setDescription(methodNode.get("summary").asText());
        } else if (methodNode.has("description")) {
            api.setDescription(methodNode.get("description").asText());
        }
        
        // 解析参数
        List<String> parameters = new ArrayList<>();
        if (methodNode.has("parameters")) {
            JsonNode paramsNode = methodNode.get("parameters");
            for (JsonNode paramNode : paramsNode) {
                if (paramNode.has("name")) {
                    parameters.add(paramNode.get("name").asText());
                }
            }
        }
        api.setParameters(parameters);
        
        // 解析响应格式
        if (methodNode.has("responses")) {
            JsonNode responsesNode = methodNode.get("responses");
            if (responsesNode.has("200")) {
                JsonNode successResponse = responsesNode.get("200");
                if (successResponse.has("schema")) {
                    api.setResponseFormat("JSON");
                }
            }
        }
        
        // 生成示例
        api.setExample(generateExample(path, method, parameters));
        
        return api;
    }

    private String generateExample(String path, String method, List<String> parameters) {
        StringBuilder example = new StringBuilder();
        
        if ("GET".equals(method)) {
            example.append("{\n");
            example.append("  \"status\": \"success\",\n");
            example.append("  \"data\": {\n");
            
            // 根据路径生成示例数据
            if (path.contains("generation")) {
                example.append("    \"totalGeneration\": 1250.5,\n");
                example.append("    \"dailyAverage\": 41.68,\n");
                example.append("    \"peakHour\": \"14:00\"\n");
            } else if (path.contains("device")) {
                example.append("    \"totalDevices\": 50,\n");
                example.append("    \"onlineDevices\": 48,\n");
                example.append("    \"offlineDevices\": 2\n");
            } else if (path.contains("weather")) {
                example.append("    \"temperature\": 25.5,\n");
                example.append("    \"humidity\": 0.65,\n");
                example.append("    \"solarIrradiance\": 850.0\n");
            } else {
                example.append("    \"value\": 100.0,\n");
                example.append("    \"unit\": \"kWh\"\n");
            }
            
            example.append("  }\n");
            example.append("}");
        } else {
            example.append("{\n");
            example.append("  \"status\": \"success\",\n");
            example.append("  \"message\": \"操作成功\"\n");
            example.append("}");
        }
        
        return example.toString();
    }

    public Map<String, Object> validateSwaggerDocument(String swaggerJson) {
        Map<String, Object> validation = new HashMap<>();
        
        try {
            JsonNode swaggerNode = objectMapper.readTree(swaggerJson);
            
            List<String> errors = new ArrayList<>();
            List<String> warnings = new ArrayList<>();
            
            // 检查必需字段
            if (!swaggerNode.has("swagger") && !swaggerNode.has("openapi")) {
                errors.add("缺少swagger或openapi版本信息");
            }
            
            if (!swaggerNode.has("paths")) {
                errors.add("缺少paths定义");
            }
            
            if (!swaggerNode.has("info")) {
                warnings.add("缺少info信息");
            }
            
            // 检查paths
            if (swaggerNode.has("paths")) {
                JsonNode pathsNode = swaggerNode.get("paths");
                if (pathsNode.size() == 0) {
                    warnings.add("没有定义任何API路径");
                }
            }
            
            validation.put("valid", errors.isEmpty());
            validation.put("errors", errors);
            validation.put("warnings", warnings);
            validation.put("apiCount", countApis(swaggerNode));
            
        } catch (Exception e) {
            validation.put("valid", false);
            validation.put("errors", Arrays.asList("JSON格式错误: " + e.getMessage()));
            validation.put("warnings", new ArrayList<>());
            validation.put("apiCount", 0);
        }
        
        return validation;
    }

    private int countApis(JsonNode swaggerNode) {
        int count = 0;
        
        if (swaggerNode.has("paths")) {
            JsonNode pathsNode = swaggerNode.get("paths");
            Iterator<Map.Entry<String, JsonNode>> paths = pathsNode.fields();
            
            while (paths.hasNext()) {
                JsonNode pathNode = paths.next().getValue();
                Iterator<Map.Entry<String, JsonNode>> methods = pathNode.fields();
                
                while (methods.hasNext()) {
                    String method = methods.next().getKey();
                    if (Arrays.asList("get", "post", "put", "delete", "patch").contains(method.toLowerCase())) {
                        count++;
                    }
                }
            }
        }
        
        return count;
    }

    public String convertToOpenApi3(String swagger2Json) {
        // 简化的Swagger 2.0到OpenAPI 3.0转换
        // 在实际项目中，这里应该使用专门的转换库
        
        try {
            JsonNode swaggerNode = objectMapper.readTree(swagger2Json);
            
            Map<String, Object> openApi3 = new HashMap<>();
            openApi3.put("openapi", "3.0.0");
            
            // 转换info
            if (swaggerNode.has("info")) {
                openApi3.put("info", swaggerNode.get("info"));
            }
            
            // 转换paths
            if (swaggerNode.has("paths")) {
                openApi3.put("paths", swaggerNode.get("paths"));
            }
            
            return objectMapper.writeValueAsString(openApi3);
            
        } catch (Exception e) {
            throw new RuntimeException("转换失败: " + e.getMessage(), e);
        }
    }

    /**
     * 验证Swagger文档格式
     */
    public boolean validateSwaggerFormat(Map<String, Object> swaggerDoc) {
        try {
            // 检查必需字段
            if (!swaggerDoc.containsKey("swagger") && !swaggerDoc.containsKey("openapi")) {
                return false;
            }
            
            if (!swaggerDoc.containsKey("paths")) {
                return false;
            }
            
            // 检查paths是否为空
            Object paths = swaggerDoc.get("paths");
            if (paths instanceof Map && ((Map<?, ?>) paths).isEmpty()) {
                return false;
            }
            
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * 从Map格式导入Swagger文档
     */
    public List<com.solar.ai.entity.ApiDocument> importFromSwagger(Map<String, Object> swaggerDoc) {
        List<com.solar.ai.entity.ApiDocument> documents = new ArrayList<>();
        
        try {
            // 将Map转换为JSON字符串
            String swaggerJson = objectMapper.writeValueAsString(swaggerDoc);
            
            // 解析paths
            Map<String, Object> paths = (Map<String, Object>) swaggerDoc.get("paths");
            if (paths != null) {
                for (Map.Entry<String, Object> pathEntry : paths.entrySet()) {
                    String path = pathEntry.getKey();
                    Map<String, Object> pathMethods = (Map<String, Object>) pathEntry.getValue();
                    
                    for (Map.Entry<String, Object> methodEntry : pathMethods.entrySet()) {
                        String method = methodEntry.getKey().toUpperCase();
                        Map<String, Object> methodInfo = (Map<String, Object>) methodEntry.getValue();
                        
                        com.solar.ai.entity.ApiDocument document = parseApiDocument(path, method, methodInfo);
                        if (document != null) {
                            documents.add(document);
                        }
                    }
                }
            }
            
        } catch (Exception e) {
            throw new RuntimeException("Swagger导入失败: " + e.getMessage(), e);
        }
        
        return documents;
    }

    /**
     * 解析API文档
     */
    private com.solar.ai.entity.ApiDocument parseApiDocument(String path, String method, Map<String, Object> methodInfo) {
        com.solar.ai.entity.ApiDocument document = new com.solar.ai.entity.ApiDocument();
        
        // 生成操作ID
        String operationId = method.toLowerCase() + "_" + path.replaceAll("[^a-zA-Z0-9]", "_");
        document.setOperationId(operationId);
        document.setMethod(method);
        document.setPath(path);
        
        // 设置摘要和描述
        if (methodInfo.containsKey("summary")) {
            document.setSummary((String) methodInfo.get("summary"));
        }
        
        if (methodInfo.containsKey("description")) {
            document.setDescription((String) methodInfo.get("description"));
        }
        
        // 设置标签
        if (methodInfo.containsKey("tags") && methodInfo.get("tags") instanceof List) {
            List<String> tags = (List<String>) methodInfo.get("tags");
            if (!tags.isEmpty()) {
                document.setTag(tags.get(0));
            }
        }
        
        // 设置字段信息
        Map<String, Object> fieldsJson = new HashMap<>();
        if (methodInfo.containsKey("parameters")) {
            List<Map<String, Object>> parameters = (List<Map<String, Object>>) methodInfo.get("parameters");
            for (Map<String, Object> param : parameters) {
                String name = (String) param.get("name");
                String type = (String) param.get("type");
                fieldsJson.put(name, type);
            }
        }
        document.setFieldsJson(fieldsJson);
        
        // 设置示例信息
        Map<String, Object> examplesJson = new HashMap<>();
        examplesJson.put("request", generateRequestExample(method, path, fieldsJson));
        examplesJson.put("response", generateResponseExample(method, path));
        document.setExamplesJson(examplesJson);
        
        // 设置版本
        document.setVersion("1.0.0");
        document.setIsActive(true);
        
        return document;
    }

    /**
     * 生成请求示例
     */
    private String generateRequestExample(String method, String path, Map<String, Object> fields) {
        if ("GET".equals(method)) {
            StringBuilder example = new StringBuilder();
            example.append("GET ").append(path);
            if (!fields.isEmpty()) {
                example.append("?");
                List<String> params = new ArrayList<>();
                for (Map.Entry<String, Object> entry : fields.entrySet()) {
                    params.add(entry.getKey() + "=value");
                }
                example.append(String.join("&", params));
            }
            return example.toString();
        } else {
            return "POST " + path + "\nContent-Type: application/json\n\n{\n  // 请求体\n}";
        }
    }

    /**
     * 生成响应示例
     */
    private String generateResponseExample(String method, String path) {
        if (path.contains("generation")) {
            return "{\n  \"status\": \"success\",\n  \"data\": {\n    \"totalGeneration\": 1250.5,\n    \"dailyAverage\": 41.68\n  }\n}";
        } else if (path.contains("device")) {
            return "{\n  \"status\": \"success\",\n  \"data\": {\n    \"totalDevices\": 50,\n    \"onlineDevices\": 48\n  }\n}";
        } else {
            return "{\n  \"status\": \"success\",\n  \"data\": {}\n}";
        }
    }

    /**
     * 获取导入统计信息
     */
    public Map<String, Object> getImportStats(List<com.solar.ai.entity.ApiDocument> documents) {
        Map<String, Object> stats = new HashMap<>();
        
        stats.put("totalImported", documents.size());
        
        // 按方法统计
        Map<String, Long> methodStats = documents.stream()
            .collect(java.util.stream.Collectors.groupingBy(
                com.solar.ai.entity.ApiDocument::getMethod,
                java.util.stream.Collectors.counting()
            ));
        stats.put("methodStats", methodStats);
        
        // 按标签统计
        Map<String, Long> tagStats = documents.stream()
            .filter(doc -> doc.getTag() != null)
            .collect(java.util.stream.Collectors.groupingBy(
                com.solar.ai.entity.ApiDocument::getTag,
                java.util.stream.Collectors.counting()
            ));
        stats.put("tagStats", tagStats);
        
        // 按路径前缀统计
        Map<String, Long> pathStats = documents.stream()
            .collect(java.util.stream.Collectors.groupingBy(
                doc -> {
                    String path = doc.getPath();
                    if (path.startsWith("/api/")) {
                        String[] parts = path.split("/");
                        return parts.length > 2 ? "/" + parts[1] + "/" + parts[2] : path;
                    }
                    return path;
                },
                java.util.stream.Collectors.counting()
            ));
        stats.put("pathStats", pathStats);
        
        return stats;
    }
}
