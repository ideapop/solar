package com.solar.ai.service;

import com.solar.ai.model.ApiMetadata;
import org.springframework.ai.embedding.EmbeddingClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.util.*;

@Service
public class ApiKnowledgeService {

    @Autowired
    private EmbeddingClient embeddingClient;
    
    @Autowired
    private ObjectMapper objectMapper;

    // 模拟知识库数据
    private static final Map<String, Object> KNOWLEDGE_BASE = new HashMap<>();
    
    static {
        // API使用知识
        Map<String, Object> apiUsage = new HashMap<>();
        apiUsage.put("generation_data", "用于查询光伏发电量数据，支持时间范围、设备类型等参数");
        apiUsage.put("device_status", "用于查询设备运行状态，包括在线、离线、维护等状态");
        apiUsage.put("weather_data", "用于查询天气相关数据，影响发电效率的重要因素");
        KNOWLEDGE_BASE.put("api_usage", apiUsage);
        
        // 最佳实践
        Map<String, Object> bestPractices = new HashMap<>();
        bestPractices.put("data_query", "建议使用合适的时间范围，避免查询过大数据集");
        bestPractices.put("performance", "对于频繁查询的数据，建议使用缓存机制");
        bestPractices.put("error_handling", "始终检查API响应状态，处理异常情况");
        KNOWLEDGE_BASE.put("best_practices", bestPractices);
        
        // 常见问题
        Map<String, Object> commonIssues = new HashMap<>();
        commonIssues.put("timeout", "查询超时通常是由于时间范围过大或数据量过多");
        commonIssues.put("no_data", "无数据返回可能是参数设置不当或该时间段确实无数据");
        commonIssues.put("invalid_params", "参数错误通常是格式不正确或使用了不支持的值");
        KNOWLEDGE_BASE.put("common_issues", commonIssues);
    }

    public Map<String, Object> searchKnowledge(String query) {
        Map<String, Object> results = new HashMap<>();
        
        try {
            // 使用向量搜索（如果有embedding服务）
            if (embeddingClient != null) {
                results = performVectorSearch(query);
            } else {
                // 使用关键词搜索
                results = performKeywordSearch(query);
            }
            
        } catch (Exception e) {
            results.put("error", "知识搜索失败: " + e.getMessage());
        }
        
        return results;
    }

    private Map<String, Object> performVectorSearch(String query) {
        Map<String, Object> results = new HashMap<>();
        
        try {
            // 生成查询向量 - 简化实现
            List<Double> queryVector = Arrays.asList(0.1, 0.2, 0.3, 0.4, 0.5); // 模拟向量
            
            // 计算相似度并返回最相关的结果
            List<Map<String, Object>> relevantResults = new ArrayList<>();
            
            // 这里应该与知识库中的向量进行比较
            // 现在使用简化的实现
            relevantResults.add(createSearchResult("API使用指南", "关于如何使用光伏数据API的详细说明", 0.95));
            relevantResults.add(createSearchResult("最佳实践", "API使用的最佳实践和推荐做法", 0.88));
            relevantResults.add(createSearchResult("常见问题", "API使用中常见问题的解决方案", 0.82));
            
            results.put("results", relevantResults);
            results.put("totalCount", relevantResults.size());
            results.put("searchMethod", "vector_search");
            
        } catch (Exception e) {
            results.put("error", "向量搜索失败: " + e.getMessage());
        }
        
        return results;
    }

    private Map<String, Object> performKeywordSearch(String query) {
        Map<String, Object> results = new HashMap<>();
        List<Map<String, Object>> relevantResults = new ArrayList<>();
        
        String lowerQuery = query.toLowerCase();
        
        // 搜索API使用知识
        Map<String, Object> apiUsage = (Map<String, Object>) KNOWLEDGE_BASE.get("api_usage");
        for (Map.Entry<String, Object> entry : apiUsage.entrySet()) {
            if (entry.getKey().toLowerCase().contains(lowerQuery) || 
                entry.getValue().toString().toLowerCase().contains(lowerQuery)) {
                relevantResults.add(createSearchResult("API使用: " + entry.getKey(), 
                    entry.getValue().toString(), 0.85));
            }
        }
        
        // 搜索最佳实践
        Map<String, Object> bestPractices = (Map<String, Object>) KNOWLEDGE_BASE.get("best_practices");
        for (Map.Entry<String, Object> entry : bestPractices.entrySet()) {
            if (entry.getKey().toLowerCase().contains(lowerQuery) || 
                entry.getValue().toString().toLowerCase().contains(lowerQuery)) {
                relevantResults.add(createSearchResult("最佳实践: " + entry.getKey(), 
                    entry.getValue().toString(), 0.80));
            }
        }
        
        // 搜索常见问题
        Map<String, Object> commonIssues = (Map<String, Object>) KNOWLEDGE_BASE.get("common_issues");
        for (Map.Entry<String, Object> entry : commonIssues.entrySet()) {
            if (entry.getKey().toLowerCase().contains(lowerQuery) || 
                entry.getValue().toString().toLowerCase().contains(lowerQuery)) {
                relevantResults.add(createSearchResult("常见问题: " + entry.getKey(), 
                    entry.getValue().toString(), 0.75));
            }
        }
        
        results.put("results", relevantResults);
        results.put("totalCount", relevantResults.size());
        results.put("searchMethod", "keyword_search");
        
        return results;
    }

    private Map<String, Object> createSearchResult(String title, String content, double relevance) {
        Map<String, Object> result = new HashMap<>();
        result.put("title", title);
        result.put("content", content);
        result.put("relevance", relevance);
        result.put("timestamp", new Date());
        return result;
    }

    /**
     * 初始化API知识库
     */
    public void initializeApiKnowledge() {
        // 初始化知识库数据
        Map<String, Object> apiUsage = new HashMap<>();
        apiUsage.put("认证", "使用Bearer Token进行API认证，在请求头中添加Authorization: Bearer <token>");
        apiUsage.put("限流", "API调用频率限制为每分钟100次，超过限制会返回429状态码");
        apiUsage.put("错误处理", "所有API错误都会返回标准格式的错误响应，包含错误代码和描述");
        apiUsage.put("数据格式", "请求和响应都使用JSON格式，字符编码为UTF-8");
        KNOWLEDGE_BASE.put("api_usage", apiUsage);

        Map<String, Object> bestPractices = new HashMap<>();
        bestPractices.put("缓存策略", "对于频繁查询的数据，建议使用缓存减少API调用次数");
        bestPractices.put("批量操作", "对于大量数据操作，使用批量API而不是多次单次调用");
        bestPractices.put("错误重试", "实现指数退避重试机制，避免频繁重试导致限流");
        bestPractices.put("日志记录", "记录所有API调用日志，便于问题排查和性能监控");
        KNOWLEDGE_BASE.put("best_practices", bestPractices);

        Map<String, Object> commonIssues = new HashMap<>();
        commonIssues.put("认证失败", "检查Token是否有效，确保Token没有过期");
        commonIssues.put("限流错误", "检查调用频率，实现请求队列和重试机制");
        commonIssues.put("数据格式错误", "确保请求参数格式正确，检查必填字段");
        commonIssues.put("网络超时", "设置合理的超时时间，实现连接池管理");
        KNOWLEDGE_BASE.put("common_issues", commonIssues);
    }

    /**
     * 搜索相关API
     */
    public List<ApiMetadata> searchRelevantApis(String query) {
        List<ApiMetadata> relevantApis = new ArrayList<>();
        
        String lowerQuery = query.toLowerCase();
        
        // 搜索API使用知识
        Map<String, Object> apiUsage = (Map<String, Object>) KNOWLEDGE_BASE.get("api_usage");
        for (Map.Entry<String, Object> entry : apiUsage.entrySet()) {
            if (entry.getKey().toLowerCase().contains(lowerQuery) || 
                entry.getValue().toString().toLowerCase().contains(lowerQuery)) {
                // 创建相关的API元数据
                ApiMetadata api = new ApiMetadata();
                api.setPath("/api/knowledge/" + entry.getKey().replaceAll("\\s+", "-"));
                api.setMethod("GET");
                api.setDescription("获取" + entry.getKey() + "相关信息");
                api.setParameters(Arrays.asList("query"));
                api.setResponseFormat("JSON");
                api.setExample("{\"title\": \"" + entry.getKey() + "\", \"content\": \"" + entry.getValue() + "\"}");
                relevantApis.add(api);
            }
        }
        
        // 搜索最佳实践
        Map<String, Object> bestPractices = (Map<String, Object>) KNOWLEDGE_BASE.get("best_practices");
        for (Map.Entry<String, Object> entry : bestPractices.entrySet()) {
            if (entry.getKey().toLowerCase().contains(lowerQuery) || 
                entry.getValue().toString().toLowerCase().contains(lowerQuery)) {
                ApiMetadata api = new ApiMetadata();
                api.setPath("/api/best-practices/" + entry.getKey().replaceAll("\\s+", "-"));
                api.setMethod("GET");
                api.setDescription("获取" + entry.getKey() + "最佳实践");
                api.setParameters(Arrays.asList("category"));
                api.setResponseFormat("JSON");
                api.setExample("{\"practice\": \"" + entry.getKey() + "\", \"description\": \"" + entry.getValue() + "\"}");
                relevantApis.add(api);
            }
        }
        
        // 搜索常见问题
        Map<String, Object> commonIssues = (Map<String, Object>) KNOWLEDGE_BASE.get("common_issues");
        for (Map.Entry<String, Object> entry : commonIssues.entrySet()) {
            if (entry.getKey().toLowerCase().contains(lowerQuery) || 
                entry.getValue().toString().toLowerCase().contains(lowerQuery)) {
                ApiMetadata api = new ApiMetadata();
                api.setPath("/api/troubleshooting/" + entry.getKey().replaceAll("\\s+", "-"));
                api.setMethod("GET");
                api.setDescription("获取" + entry.getKey() + "解决方案");
                api.setParameters(Arrays.asList("issue"));
                api.setResponseFormat("JSON");
                api.setExample("{\"issue\": \"" + entry.getKey() + "\", \"solution\": \"" + entry.getValue() + "\"}");
                relevantApis.add(api);
            }
        }
        
        return relevantApis;
    }

    public Map<String, Object> getApiRecommendations(String question, List<ApiMetadata> availableApis) {
        Map<String, Object> recommendations = new HashMap<>();
        
        try {
            List<Map<String, Object>> apiRecommendations = new ArrayList<>();
            
            // 根据问题内容推荐API
            String lowerQuestion = question.toLowerCase();
            
            for (ApiMetadata api : availableApis) {
                double score = calculateApiRelevance(api, lowerQuestion);
                if (score > 0.5) {
                    Map<String, Object> recommendation = new HashMap<>();
                    recommendation.put("api", api);
                    recommendation.put("score", score);
                    recommendation.put("reason", generateRecommendationReason(api, lowerQuestion));
                    apiRecommendations.add(recommendation);
                }
            }
            
            // 按相关性排序
            apiRecommendations.sort((a, b) -> Double.compare((Double) b.get("score"), (Double) a.get("score")));
            
            recommendations.put("recommendations", apiRecommendations);
            recommendations.put("totalCount", apiRecommendations.size());
            
        } catch (Exception e) {
            recommendations.put("error", "API推荐失败: " + e.getMessage());
        }
        
        return recommendations;
    }

    private double calculateApiRelevance(ApiMetadata api, String question) {
        double score = 0.0;
        
        // 基于路径匹配
        if (question.contains("发电") || question.contains("generation")) {
            if (api.getPath().contains("generation")) {
                score += 0.4;
            }
        }
        
        if (question.contains("设备") || question.contains("device")) {
            if (api.getPath().contains("device")) {
                score += 0.4;
            }
        }
        
        if (question.contains("天气") || question.contains("weather")) {
            if (api.getPath().contains("weather")) {
                score += 0.4;
            }
        }
        
        // 基于描述匹配
        if (api.getDescription() != null) {
            String lowerDesc = api.getDescription().toLowerCase();
            if (lowerDesc.contains("发电") && question.contains("发电")) {
                score += 0.3;
            }
            if (lowerDesc.contains("设备") && question.contains("设备")) {
                score += 0.3;
            }
            if (lowerDesc.contains("天气") && question.contains("天气")) {
                score += 0.3;
            }
        }
        
        return Math.min(score, 1.0);
    }

    private String generateRecommendationReason(ApiMetadata api, String question) {
        if (question.contains("发电") && api.getPath().contains("generation")) {
            return "该API专门用于查询发电量数据，非常适合您的问题";
        }
        
        if (question.contains("设备") && api.getPath().contains("device")) {
            return "该API用于查询设备状态信息，符合您的需求";
        }
        
        if (question.contains("天气") && api.getPath().contains("weather")) {
            return "该API提供天气数据，有助于分析发电效率";
        }
        
        return "该API可能包含您需要的信息";
    }

    public boolean addKnowledge(String category, String key, String content) {
        try {
            if (!KNOWLEDGE_BASE.containsKey(category)) {
                KNOWLEDGE_BASE.put(category, new HashMap<String, Object>());
            }
            
            Map<String, Object> categoryData = (Map<String, Object>) KNOWLEDGE_BASE.get(category);
            categoryData.put(key, content);
            
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    public Map<String, Object> getKnowledgeBase() {
        return new HashMap<>(KNOWLEDGE_BASE);
    }
}
