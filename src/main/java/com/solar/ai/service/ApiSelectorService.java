package com.solar.ai.service;

import com.solar.ai.model.ApiQuery;
import com.solar.ai.model.Intent;
import org.springframework.ai.chat.ChatClient;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.util.*;

@Service
public class ApiSelectorService {

    @Autowired
    private ChatClient chatClient;
    
    @Autowired
    private ObjectMapper objectMapper;

    // 预定义的API映射
    private static final Map<String, List<String>> INTENT_API_MAPPING = new HashMap<>();
    
    static {
        INTENT_API_MAPPING.put("DATA_QUERY", Arrays.asList(
            "/api/solar/generation-data",
            "/api/solar/device-status",
            "/api/solar/weather-data"
        ));
        
        INTENT_API_MAPPING.put("DATA_ANALYSIS", Arrays.asList(
            "/api/solar/efficiency-analysis",
            "/api/solar/trend-analysis",
            "/api/solar/performance-metrics"
        ));
        
        INTENT_API_MAPPING.put("CHART_GENERATION", Arrays.asList(
            "/api/solar/chart-data",
            "/api/solar/visualization-data"
        ));
        
        INTENT_API_MAPPING.put("COMPARISON", Arrays.asList(
            "/api/solar/device-comparison",
            "/api/solar/performance-comparison"
        ));
        
        INTENT_API_MAPPING.put("PREDICTION", Arrays.asList(
            "/api/solar/prediction-models",
            "/api/solar/forecast-data"
        ));
        
        INTENT_API_MAPPING.put("ALERT", Arrays.asList(
            "/api/solar/alerts",
            "/api/solar/device-faults"
        ));
    }

    private static final String API_SELECTION_PROMPT = """
        你是一个API选择专家。根据用户意图和问题，选择最合适的API端点。
        
        可用的API端点：
        - /api/solar/generation-data: 发电量数据查询
        - /api/solar/device-status: 设备状态查询
        - /api/solar/weather-data: 天气数据查询
        - /api/solar/efficiency-analysis: 效率分析
        - /api/solar/trend-analysis: 趋势分析
        - /api/solar/performance-metrics: 性能指标
        - /api/solar/chart-data: 图表数据
        - /api/solar/visualization-data: 可视化数据
        - /api/solar/device-comparison: 设备对比
        - /api/solar/performance-comparison: 性能对比
        - /api/solar/prediction-models: 预测模型
        - /api/solar/forecast-data: 预测数据
        - /api/solar/alerts: 告警信息
        - /api/solar/device-faults: 设备故障
        
        请返回JSON格式：
        [
            {
                "apiPath": "API路径",
                "method": "GET",
                "parameters": {
                    "param1": "value1",
                    "param2": "value2"
                },
                "priority": 1
            }
        ]
        """;

    public List<ApiQuery> selectApis(Intent intent, String question) {
        try {
            String prompt = API_SELECTION_PROMPT + "\n\n意图：" + intent.getType() + "\n问题：" + question;
            
            Message userMessage = new UserMessage(prompt);
            Prompt aiPrompt = new Prompt(userMessage);
            
            String response = chatClient.call(aiPrompt).getResult().getOutput().getContent();
            
            // 解析AI响应
            List<Map<String, Object>> apiList = objectMapper.readValue(response, List.class);
            
            List<ApiQuery> queries = new ArrayList<>();
            for (Map<String, Object> apiMap : apiList) {
                ApiQuery query = new ApiQuery();
                query.setApiPath((String) apiMap.get("apiPath"));
                query.setMethod((String) apiMap.get("method"));
                
                if (apiMap.containsKey("parameters")) {
                    Map<String, Object> params = (Map<String, Object>) apiMap.get("parameters");
                    query.setParameters(params);
                }
                
                queries.add(query);
            }
            
            return queries;
            
        } catch (Exception e) {
            // 如果AI选择失败，使用规则匹配
            return selectDefaultApis(intent);
        }
    }

    public List<ApiQuery> selectDefaultApis(Intent intent) {
        List<ApiQuery> queries = new ArrayList<>();
        
        List<String> apiPaths = INTENT_API_MAPPING.getOrDefault(intent.getType(), 
            Arrays.asList("/api/solar/generation-data"));
        
        for (String apiPath : apiPaths) {
            ApiQuery query = new ApiQuery();
            query.setApiPath(apiPath);
            query.setMethod("GET");
            
            // 根据意图设置默认参数
            Map<String, Object> params = new HashMap<>();
            if (intent.getTimeRange() != null) {
                params.put("timeRange", intent.getTimeRange());
            }
            if (intent.getDeviceType() != null) {
                params.put("deviceType", intent.getDeviceType());
            }
            if (intent.getMetric() != null) {
                params.put("metric", intent.getMetric());
            }
            
            query.setParameters(params);
            queries.add(query);
        }
        
        return queries;
    }
}
