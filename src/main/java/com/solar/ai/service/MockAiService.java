package com.solar.ai.service;

import org.springframework.stereotype.Service;
import org.springframework.context.annotation.Primary;

/**
 * 模拟AI服务 - 暂时替代Spring AI功能
 */
@Service
@Primary
public class MockAiService {
    
    public String generateResponse(String prompt) {
        return "这是一个模拟的AI响应。由于Spring AI配置问题，暂时使用模拟响应。\n\n" +
               "您的问题：" + prompt + "\n\n" +
               "模拟回答：根据分析，这是一个测试响应。在实际环境中，这里会返回真实的AI分析结果。";
    }
    
    public String generateChartConfig(String data, String question) {
        return "{\"chartType\":\"line\",\"title\":\"模拟图表\",\"data\":[1,2,3,4,5]}";
    }
    
    public String generateAnalysis(String data, String question) {
        return "模拟分析结果：\n" +
               "1. 数据概览：这是一个模拟的数据分析\n" +
               "2. 关键发现：模拟的关键发现\n" +
               "3. 建议：模拟的建议";
    }
}
