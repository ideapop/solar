package com.solar.ai.service;

import com.solar.ai.model.QueryRequest;
import com.solar.ai.model.AnalysisResponse;
import com.solar.ai.model.ApiQuery;
import com.solar.ai.model.Intent;
import com.solar.ai.service.MockAiService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.core.JsonProcessingException;

import java.util.List;
import java.util.Map;
import java.util.ArrayList;

@Service
public class AnalysisService {

    @Autowired
    private IntentRecognitionService intentRecognitionService;
    
    @Autowired
    private ApiSelectorService apiSelectorService;
    
    @Autowired
    private DataQueryService dataQueryService;
    
    @Autowired
    private DataAnalysisService dataAnalysisService;
    
    @Autowired
    private EnhancedChartGenerationService chartGenerationService;
    
    @Autowired
    private MockAiService mockAiService;
    
    @Autowired
    private ObjectMapper objectMapper;

    private static final String ANALYSIS_PROMPT = """
        你是一个光伏数据分析专家。根据提供的数据，生成专业的分析报告。
        
        请提供：
        1. 简洁明了的回答
        2. 数据洞察（关键发现）
        3. 具体建议（改进措施）
        
        回答要专业、准确、易懂。
        """;

    public AnalysisResponse analyze(QueryRequest request) {
        try {
            // 1. 意图识别和RAG检索
            Intent intent = intentRecognitionService.recognizeIntent(request);
            
            // 2. API选择器：从知识库选择最合适的API
            List<ApiQuery> queries = apiSelectorService.selectApis(intent, request.getQuestion());
            if (queries.isEmpty()) {
                // 如果AI选择失败，使用默认选择
                queries = apiSelectorService.selectDefaultApis(intent);
            }
            
            // 3. 执行器：调用后端API获取数据
            Map<String, Object> rawData = dataQueryService.executeQueries(queries);
            
            // 4. 分析器：数据聚合、统计、预测
            Map<String, Object> analyzedData = performDataAnalysis(rawData, intent);
            
            // 5. 可视化：生成ECharts/Plotly配置
            Map<String, Object> chartConfig = generateChartConfig(analyzedData, request.getQuestion(), intent);
            
            // 6. 生成分析报告
            String analysis = generateAnalysis(analyzedData, request.getQuestion(), intent);
            
            // 7. 构建响应
            AnalysisResponse response = new AnalysisResponse();
            response.setQueries(queries);
            response.setData(analyzedData);
            response.setChartData(objectMapper.writeValueAsString(chartConfig));
            response.setChartType((String) chartConfig.get("chartType"));
            response.setAnswer(analysis);
            
            // 8. 提取洞察和建议
            Map<String, Object> insightsMap = extractInsightsAndRecommendations(analysis);
            response.setInsights((String) insightsMap.get("insights"));
            response.setRecommendations((List<String>) insightsMap.get("recommendations"));
            
            return response;
            
        } catch (Exception e) {
            throw new RuntimeException("分析失败", e);
        }
    }

    private Map<String, Object> performDataAnalysis(Map<String, Object> rawData, Intent intent) {
        Map<String, Object> analyzedData = new java.util.HashMap<>();
        
        try {
            // 根据意图进行相应的数据分析
            switch (intent.getType()) {
                case "趋势分析":
                    analyzedData.put("trend", dataAnalysisService.analyzeTrend(rawData));
                    break;
                case "异常检测":
                    analyzedData.put("anomalies", dataAnalysisService.detectAnomalies(rawData));
                    break;
                case "预测分析":
                    analyzedData.put("prediction", dataAnalysisService.predictData(rawData, intent.getDataType()));
                    break;
                case "对比分析":
                    // 这里可以添加对比分析逻辑
                    analyzedData.put("comparison", dataAnalysisService.compareData(rawData, rawData));
                    break;
                default:
                    // 默认进行聚合分析
                    if (intent.getAggregation() != null) {
                        analyzedData.put("aggregated", dataAnalysisService.aggregateData(rawData, intent.getAggregation()));
                    }
            }
            
            // 保留原始数据
            analyzedData.put("rawData", rawData);
            
        } catch (Exception e) {
            analyzedData.put("error", "数据分析失败: " + e.getMessage());
            analyzedData.put("rawData", rawData);
        }
        
        return analyzedData;
    }

    private Map<String, Object> generateChartConfig(Map<String, Object> data, String question, Intent intent) {
        try {
            // 推荐图表类型
            String recommendedChartType = chartGenerationService.recommendChartType(intent, data);
            
            // 生成ECharts配置
            Map<String, Object> chartConfig = chartGenerationService.generateEChartsConfig(data, question, intent);
            
            // 如果AI生成失败，使用默认配置
            if (chartConfig == null || chartConfig.isEmpty()) {
                chartConfig = chartGenerationService.generateDefaultEChartsConfig(recommendedChartType, data);
            }
            
            return chartConfig;
            
        } catch (Exception e) {
            // 返回默认配置
            return chartGenerationService.generateDefaultEChartsConfig("line", data);
        }
    }

    private String generateAnalysis(Map<String, Object> data, String question, Intent intent) {
        try {
            String dataJson = objectMapper.writeValueAsString(data);
            
            String userPrompt = String.format("""
                用户问题：%s
                用户意图：%s
                数据：%s
                
                请基于数据生成专业的分析报告。
                """, question, intent.getType(), dataJson);

            return mockAiService.generateAnalysis(dataJson, question);
            
        } catch (JsonProcessingException e) {
            throw new RuntimeException("生成分析报告失败", e);
        }
    }

    private Map<String, Object> extractInsightsAndRecommendations(String analysis) {
        Map<String, Object> result = new java.util.HashMap<>();
        
        // 简单的文本解析逻辑，实际项目中可以使用更复杂的NLP技术
        String[] lines = analysis.split("\n");
        List<String> insights = new ArrayList<>();
        List<String> recommendations = new ArrayList<>();
        
        boolean inInsights = false;
        boolean inRecommendations = false;
        
        for (String line : lines) {
            if (line.contains("洞察") || line.contains("发现") || line.contains("关键")) {
                inInsights = true;
                inRecommendations = false;
                continue;
            }
            
            if (line.contains("建议") || line.contains("改进") || line.contains("措施")) {
                inInsights = false;
                inRecommendations = true;
                continue;
            }
            
            if (inInsights && line.trim().startsWith("-")) {
                insights.add(line.trim().substring(1).trim());
            }
            
            if (inRecommendations && line.trim().startsWith("-")) {
                recommendations.add(line.trim().substring(1).trim());
            }
        }
        
        result.put("insights", String.join("; ", insights));
        result.put("recommendations", recommendations);
        
        return result;
    }
}
