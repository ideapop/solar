package com.solar.ai.service;

import com.solar.ai.model.Intent;
import com.solar.ai.model.QueryRequest;
import org.springframework.ai.chat.ChatClient;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.util.Map;

@Service
public class IntentRecognitionService {

    @Autowired
    private ChatClient chatClient;
    
    @Autowired
    private ObjectMapper objectMapper;

    private static final String INTENT_RECOGNITION_PROMPT = """
        你是一个意图识别专家。根据用户的问题，识别其意图类型。
        
        可能的意图类型：
        1. DATA_QUERY - 数据查询（如：查询某段时间的发电量）
        2. DATA_ANALYSIS - 数据分析（如：分析发电效率趋势）
        3. CHART_GENERATION - 图表生成（如：生成发电量柱状图）
        4. COMPARISON - 数据对比（如：对比不同设备的性能）
        5. PREDICTION - 预测分析（如：预测下月发电量）
        6. ALERT - 告警查询（如：查看设备故障告警）
        
        请返回JSON格式：
        {
            "intent": "意图类型",
            "confidence": 0.95,
            "entities": {
                "timeRange": "时间范围",
                "deviceType": "设备类型",
                "metric": "指标类型"
            }
        }
        """;

    public Intent recognizeIntent(QueryRequest request) {
        try {
            String prompt = INTENT_RECOGNITION_PROMPT + "\n\n用户问题：" + request.getQuestion();
            
            Message userMessage = new UserMessage(prompt);
            Prompt aiPrompt = new Prompt(userMessage);
            
            String response = chatClient.call(aiPrompt).getResult().getOutput().getContent();
            
            // 解析AI响应
            Map<String, Object> result = objectMapper.readValue(response, Map.class);
            
            Intent intent = new Intent();
            intent.setType((String) result.get("intent"));
            intent.setConfidence(((Number) result.get("confidence")).doubleValue());
            
            if (result.containsKey("entities")) {
                Map<String, Object> entities = (Map<String, Object>) result.get("entities");
                intent.setTimeRange((String) entities.get("timeRange"));
                intent.setDeviceType((String) entities.get("deviceType"));
                intent.setMetric((String) entities.get("metric"));
            }
            
            return intent;
            
        } catch (Exception e) {
            // 如果AI识别失败，使用规则匹配
            return fallbackIntentRecognition(request.getQuestion());
        }
    }

    private Intent fallbackIntentRecognition(String question) {
        Intent intent = new Intent();
        intent.setConfidence(0.7);
        
        String lowerQuestion = question.toLowerCase();
        
        if (lowerQuestion.contains("查询") || lowerQuestion.contains("获取") || lowerQuestion.contains("显示")) {
            intent.setType("DATA_QUERY");
        } else if (lowerQuestion.contains("分析") || lowerQuestion.contains("趋势") || lowerQuestion.contains("效率")) {
            intent.setType("DATA_ANALYSIS");
        } else if (lowerQuestion.contains("图表") || lowerQuestion.contains("图") || lowerQuestion.contains("可视化")) {
            intent.setType("CHART_GENERATION");
        } else if (lowerQuestion.contains("对比") || lowerQuestion.contains("比较")) {
            intent.setType("COMPARISON");
        } else if (lowerQuestion.contains("预测") || lowerQuestion.contains("未来")) {
            intent.setType("PREDICTION");
        } else if (lowerQuestion.contains("告警") || lowerQuestion.contains("故障") || lowerQuestion.contains("异常")) {
            intent.setType("ALERT");
        } else {
            intent.setType("DATA_QUERY"); // 默认为数据查询
        }
        
        return intent;
    }
}
