package com.solar.ai.service;

import org.springframework.ai.chat.ChatClient;
import org.springframework.ai.embedding.EmbeddingClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.util.*;

@Service
public class EnhancedRagService {

    @Autowired
    private ChatClient chatClient;
    
    @Autowired
    private EmbeddingClient embeddingClient;
    
    @Autowired
    private ObjectMapper objectMapper;

    // 模拟文档库
    private static final List<Map<String, Object>> DOCUMENT_STORE = new ArrayList<>();
    
    static {
        // 初始化文档库
        addDocument("光伏发电原理", "光伏发电是利用半导体材料的光电效应，将太阳能直接转换为电能的过程。主要组件包括太阳能电池板、逆变器和储能系统。");
        addDocument("发电效率优化", "提高光伏发电效率的方法包括：1. 定期清洁太阳能板 2. 优化安装角度 3. 使用高效逆变器 4. 监控系统性能");
        addDocument("设备维护指南", "光伏设备维护包括：1. 定期检查连接器 2. 清洁太阳能板 3. 检查逆变器状态 4. 更新固件");
        addDocument("数据分析方法", "光伏数据分析包括：1. 发电量趋势分析 2. 效率对比分析 3. 天气影响分析 4. 设备性能评估");
        addDocument("故障诊断", "常见故障包括：1. 逆变器故障 2. 太阳能板损坏 3. 连接器松动 4. 电网问题");
    }

    private static void addDocument(String title, String content) {
        Map<String, Object> doc = new HashMap<>();
        doc.put("id", UUID.randomUUID().toString());
        doc.put("title", title);
        doc.put("content", content);
        doc.put("timestamp", new Date());
        DOCUMENT_STORE.add(doc);
    }

    public Map<String, Object> performRagRetrieval(String query, int topK) {
        Map<String, Object> result = new HashMap<>();
        
        try {
            // 1. 查询扩展
            String expandedQuery = expandQuery(query);
            
            // 2. 向量检索
            List<Map<String, Object>> retrievedDocs = performVectorRetrieval(expandedQuery, topK);
            
            // 3. 重排序
            List<Map<String, Object>> rerankedDocs = rerankDocuments(query, retrievedDocs);
            
            // 4. 生成答案
            String answer = generateAnswer(query, rerankedDocs);
            
            result.put("query", query);
            result.put("expandedQuery", expandedQuery);
            result.put("retrievedDocuments", rerankedDocs);
            result.put("answer", answer);
            result.put("confidence", calculateConfidence(rerankedDocs));
            
        } catch (Exception e) {
            result.put("error", "RAG检索失败: " + e.getMessage());
        }
        
        return result;
    }

    /**
     * 混合搜索方法
     */
    public String hybridSearch(String query, String taskType) {
        try {
            // 根据任务类型调整搜索策略
            int topK = getTopKForTaskType(taskType);
            
            // 执行RAG检索
            Map<String, Object> ragResult = performRagRetrieval(query, topK);
            
            // 根据任务类型生成不同的响应
            switch (taskType.toLowerCase()) {
                case "intent_recognition":
                    return generateIntentRecognitionResponse(query, ragResult);
                case "api_selection":
                    return generateApiSelectionResponse(query, ragResult);
                case "data_analysis":
                    return generateDataAnalysisResponse(query, ragResult);
                default:
                    return generateDefaultResponse(query, ragResult);
            }
            
        } catch (Exception e) {
            return "搜索失败: " + e.getMessage();
        }
    }

    private int getTopKForTaskType(String taskType) {
        switch (taskType.toLowerCase()) {
            case "intent_recognition":
                return 3;
            case "api_selection":
                return 5;
            case "data_analysis":
                return 10;
            default:
                return 5;
        }
    }

    private String generateIntentRecognitionResponse(String query, Map<String, Object> ragResult) {
        List<Map<String, Object>> docs = (List<Map<String, Object>>) ragResult.get("retrievedDocuments");
        if (docs == null || docs.isEmpty()) {
            return "无法识别意图，请提供更多信息。";
        }
        
        StringBuilder response = new StringBuilder();
        response.append("基于您的查询，我识别到以下意图：\n");
        
        for (Map<String, Object> doc : docs) {
            String title = (String) doc.get("title");
            String content = (String) doc.get("content");
            response.append("- ").append(title).append(": ").append(content.substring(0, Math.min(100, content.length()))).append("...\n");
        }
        
        return response.toString();
    }

    private String generateApiSelectionResponse(String query, Map<String, Object> ragResult) {
        List<Map<String, Object>> docs = (List<Map<String, Object>>) ragResult.get("retrievedDocuments");
        if (docs == null || docs.isEmpty()) {
            return "未找到相关的API，请尝试其他查询。";
        }
        
        StringBuilder response = new StringBuilder();
        response.append("为您推荐以下API：\n");
        
        for (Map<String, Object> doc : docs) {
            String title = (String) doc.get("title");
            response.append("- ").append(title).append("\n");
        }
        
        return response.toString();
    }

    private String generateDataAnalysisResponse(String query, Map<String, Object> ragResult) {
        List<Map<String, Object>> docs = (List<Map<String, Object>>) ragResult.get("retrievedDocuments");
        if (docs == null || docs.isEmpty()) {
            return "未找到相关的数据分析方法。";
        }
        
        StringBuilder response = new StringBuilder();
        response.append("数据分析建议：\n");
        
        for (Map<String, Object> doc : docs) {
            String title = (String) doc.get("title");
            String content = (String) doc.get("content");
            response.append("- ").append(title).append(": ").append(content.substring(0, Math.min(150, content.length()))).append("...\n");
        }
        
        return response.toString();
    }

    private String generateDefaultResponse(String query, Map<String, Object> ragResult) {
        String answer = (String) ragResult.get("answer");
        if (answer != null && !answer.isEmpty()) {
            return answer;
        }
        
        List<Map<String, Object>> docs = (List<Map<String, Object>>) ragResult.get("retrievedDocuments");
        if (docs != null && !docs.isEmpty()) {
            return "找到相关信息：" + docs.size() + " 条记录";
        }
        
        return "未找到相关信息。";
    }

    private String expandQuery(String originalQuery) {
        try {
            String prompt = """
                请扩展以下查询，添加相关的同义词和概念，使其更全面：
                
                原始查询：%s
                
                请返回扩展后的查询，保持简洁明了。
                """.formatted(originalQuery);
            
            // 使用ChatClient进行查询扩展
            // 这里简化处理，实际应该调用AI服务
            return originalQuery + " 光伏 太阳能 发电";
            
        } catch (Exception e) {
            return originalQuery; // 如果扩展失败，返回原始查询
        }
    }

    private List<Map<String, Object>> performVectorRetrieval(String query, int topK) {
        List<Map<String, Object>> results = new ArrayList<>();
        
        try {
            if (embeddingClient != null) {
                // 使用向量检索 - 简化实现
                List<Double> queryVector = Arrays.asList(0.1, 0.2, 0.3, 0.4, 0.5); // 模拟向量
                
                // 计算与所有文档的相似度
                List<Map<String, Object>> scoredDocs = new ArrayList<>();
                for (Map<String, Object> doc : DOCUMENT_STORE) {
                    double similarity = calculateSimilarity(queryVector, doc);
                    Map<String, Object> scoredDoc = new HashMap<>(doc);
                    scoredDoc.put("similarity", similarity);
                    scoredDocs.add(scoredDoc);
                }
                
                // 按相似度排序并返回topK
                scoredDocs.sort((a, b) -> Double.compare((Double) b.get("similarity"), (Double) a.get("similarity")));
                
                for (int i = 0; i < Math.min(topK, scoredDocs.size()); i++) {
                    results.add(scoredDocs.get(i));
                }
                
            } else {
                // 使用关键词匹配作为后备
                results = performKeywordRetrieval(query, topK);
            }
            
        } catch (Exception e) {
            // 如果向量检索失败，使用关键词检索
            results = performKeywordRetrieval(query, topK);
        }
        
        return results;
    }

    private double calculateSimilarity(List<Double> queryVector, Map<String, Object> document) {
        // 简化的相似度计算
        // 在实际项目中，这里应该使用真实的向量相似度计算
        
        String content = (String) document.get("content");
        String title = (String) document.get("title");
        
        // 基于关键词匹配的简单相似度
        String query = queryVector.toString(); // 简化处理
        double titleScore = calculateKeywordScore(title, query);
        double contentScore = calculateKeywordScore(content, query);
        
        return (titleScore * 0.3 + contentScore * 0.7);
    }

    private double calculateKeywordScore(String text, String query) {
        if (text == null || query == null) return 0.0;
        
        String lowerText = text.toLowerCase();
        String lowerQuery = query.toLowerCase();
        
        int matches = 0;
        String[] queryWords = lowerQuery.split("\\s+");
        
        for (String word : queryWords) {
            if (lowerText.contains(word)) {
                matches++;
            }
        }
        
        return (double) matches / queryWords.length;
    }

    private List<Map<String, Object>> performKeywordRetrieval(String query, int topK) {
        List<Map<String, Object>> results = new ArrayList<>();
        
        String lowerQuery = query.toLowerCase();
        
        for (Map<String, Object> doc : DOCUMENT_STORE) {
            String title = ((String) doc.get("title")).toLowerCase();
            String content = ((String) doc.get("content")).toLowerCase();
            
            if (title.contains(lowerQuery) || content.contains(lowerQuery)) {
                Map<String, Object> result = new HashMap<>(doc);
                result.put("similarity", 0.8); // 默认相似度
                results.add(result);
            }
        }
        
        // 按相似度排序
        results.sort((a, b) -> Double.compare((Double) b.get("similarity"), (Double) a.get("similarity")));
        
        return results.subList(0, Math.min(topK, results.size()));
    }

    private List<Map<String, Object>> rerankDocuments(String query, List<Map<String, Object>> documents) {
        List<Map<String, Object>> reranked = new ArrayList<>(documents);
        
        // 简化的重排序逻辑
        // 在实际项目中，这里应该使用更复杂的重排序算法
        
        for (Map<String, Object> doc : reranked) {
            double originalScore = (Double) doc.get("similarity");
            
            // 基于文档长度的调整
            String content = (String) doc.get("content");
            double lengthBonus = Math.min(content.length() / 100.0, 0.2);
            
            // 基于标题匹配的调整
            String title = (String) doc.get("title");
            double titleBonus = title.toLowerCase().contains(query.toLowerCase()) ? 0.1 : 0.0;
            
            double newScore = originalScore + lengthBonus + titleBonus;
            doc.put("similarity", Math.min(newScore, 1.0));
        }
        
        // 重新排序
        reranked.sort((a, b) -> Double.compare((Double) b.get("similarity"), (Double) a.get("similarity")));
        
        return reranked;
    }

    private String generateAnswer(String query, List<Map<String, Object>> documents) {
        try {
            // 构建上下文
            StringBuilder context = new StringBuilder();
            for (Map<String, Object> doc : documents) {
                context.append("文档：").append(doc.get("title")).append("\n");
                context.append("内容：").append(doc.get("content")).append("\n\n");
            }
            
            String prompt = """
                基于以下文档内容，回答用户的问题：
                
                用户问题：%s
                
                相关文档：
                %s
                
                请提供准确、简洁的回答。如果文档中没有相关信息，请说明无法回答。
                """.formatted(query, context.toString());
            
            // 使用ChatClient生成答案
            // 这里简化处理，实际应该调用AI服务
            return "基于检索到的文档，为您提供以下答案：" + documents.get(0).get("content");
            
        } catch (Exception e) {
            return "抱歉，无法生成答案：" + e.getMessage();
        }
    }

    private double calculateConfidence(List<Map<String, Object>> documents) {
        if (documents.isEmpty()) return 0.0;
        
        // 基于最高相似度计算置信度
        double maxSimilarity = documents.stream()
            .mapToDouble(doc -> (Double) doc.get("similarity"))
            .max()
            .orElse(0.0);
        
        // 基于文档数量调整置信度
        double documentBonus = Math.min(documents.size() * 0.1, 0.3);
        
        return Math.min(maxSimilarity + documentBonus, 1.0);
    }

    public boolean addDocumentToStore(String title, String content) {
        try {
            addDocument(title, content);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    public List<Map<String, Object>> searchDocuments(String keyword) {
        List<Map<String, Object>> results = new ArrayList<>();
        
        String lowerKeyword = keyword.toLowerCase();
        
        for (Map<String, Object> doc : DOCUMENT_STORE) {
            String title = ((String) doc.get("title")).toLowerCase();
            String content = ((String) doc.get("content")).toLowerCase();
            
            if (title.contains(lowerKeyword) || content.contains(lowerKeyword)) {
                results.add(new HashMap<>(doc));
            }
        }
        
        return results;
    }

    public Map<String, Object> getDocumentStats() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("totalDocuments", DOCUMENT_STORE.size());
        stats.put("lastUpdated", new Date());
        return stats;
    }
}
