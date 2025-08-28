package com.solar.ai.service;

import org.springframework.ai.chat.ChatClient;
import org.springframework.ai.chat.ChatResponse;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.solar.ai.model.Intent;
import com.fasterxml.jackson.core.JsonProcessingException;

import java.util.List;
import java.util.Map;

@Service
public class EnhancedChartGenerationService {

    @Autowired
    private ChatClient chatClient;
    
    @Autowired
    private ObjectMapper objectMapper;

    private static final String ECHARTS_PROMPT = """
        你是一个ECharts图表配置专家。根据提供的数据和需求，生成最适合的ECharts配置。
        
        可用的图表类型：
        1. line - 折线图（适合时间序列数据）
        2. bar - 柱状图（适合分类数据对比）
        3. pie - 饼图（适合占比数据）
        4. area - 面积图（适合累计数据）
        5. scatter - 散点图（适合相关性分析）
        6. radar - 雷达图（适合多维度对比）
        7. heatmap - 热力图（适合矩阵数据）
        8. gauge - 仪表盘（适合指标展示）
        
        请返回JSON格式的ECharts配置，格式如下：
        {
            "chartType": "图表类型",
            "echartsConfig": {
                "title": {
                    "text": "图表标题",
                    "subtext": "副标题"
                },
                "tooltip": {
                    "trigger": "axis"
                },
                "legend": {
                    "data": ["图例1", "图例2"]
                },
                "xAxis": {
                    "type": "category",
                    "data": ["标签1", "标签2"]
                },
                "yAxis": {
                    "type": "value",
                    "name": "Y轴名称"
                },
                "series": [{
                    "name": "系列名称",
                    "type": "图表类型",
                    "data": [数值1, 数值2]
                }]
            },
            "options": {
                "title": "图表标题",
                "xAxis": "X轴标签",
                "yAxis": "Y轴标签",
                "theme": "主题"
            }
        }
        """;

    private static final String PLOTLY_PROMPT = """
        你是一个Plotly图表配置专家。根据提供的数据和需求，生成最适合的Plotly配置。
        
        请返回JSON格式的Plotly配置，格式如下：
        {
            "chartType": "图表类型",
            "plotlyConfig": {
                "data": [{
                    "x": ["标签1", "标签2"],
                    "y": [数值1, 数值2],
                    "type": "图表类型",
                    "name": "系列名称"
                }],
                "layout": {
                    "title": "图表标题",
                    "xaxis": {"title": "X轴标题"},
                    "yaxis": {"title": "Y轴标题"}
                }
            },
            "options": {
                "title": "图表标题",
                "xAxis": "X轴标签",
                "yAxis": "Y轴标签",
                "theme": "主题"
            }
        }
        """;

    public Map<String, Object> generateEChartsConfig(Map<String, Object> data, String originalQuestion, Intent intent) {
        try {
            String dataJson = objectMapper.writeValueAsString(data);
            
            String userPrompt = String.format("""
                原始问题：%s
                用户意图：%s
                数据：%s
                
                请根据数据生成最适合的ECharts配置。
                """, originalQuestion, intent.getType(), dataJson);

            Message systemMessage = new UserMessage(ECHARTS_PROMPT);
            Message userMessage = new UserMessage(userPrompt);
            
            Prompt prompt = new Prompt(List.of(systemMessage, userMessage));
            ChatResponse response = chatClient.call(prompt);
            
            String content = response.getResult().getOutput().getContent();
            
            return objectMapper.readValue(content, Map.class);
            
        } catch (JsonProcessingException e) {
            throw new RuntimeException("生成ECharts配置失败", e);
        }
    }

    public Map<String, Object> generatePlotlyConfig(Map<String, Object> data, String originalQuestion, Intent intent) {
        try {
            String dataJson = objectMapper.writeValueAsString(data);
            
            String userPrompt = String.format("""
                原始问题：%s
                用户意图：%s
                数据：%s
                
                请根据数据生成最适合的Plotly配置。
                """, originalQuestion, intent.getType(), dataJson);

            Message systemMessage = new UserMessage(PLOTLY_PROMPT);
            Message userMessage = new UserMessage(userPrompt);
            
            Prompt prompt = new Prompt(List.of(systemMessage, userMessage));
            ChatResponse response = chatClient.call(prompt);
            
            String content = response.getResult().getOutput().getContent();
            
            return objectMapper.readValue(content, Map.class);
            
        } catch (JsonProcessingException e) {
            throw new RuntimeException("生成Plotly配置失败", e);
        }
    }

    // 根据意图类型推荐图表类型
    public String recommendChartType(Intent intent, Map<String, Object> data) {
        String primaryIntent = intent.getType();
        String dataType = intent.getDataType();
        
        switch (primaryIntent) {
            case "趋势分析":
                return "line";
            case "对比分析":
                return "bar";
            case "占比分析":
                return "pie";
            case "异常检测":
                return "scatter";
            case "预测分析":
                return "line";
            case "报表生成":
                return "bar";
            default:
                // 根据数据类型推荐
                if (dataType != null) {
                    switch (dataType) {
                        case "power":
                            return "line";
                        case "efficiency":
                            return "gauge";
                        case "alerts":
                            return "bar";
                        default:
                            return "line";
                    }
                }
                return "line";
        }
    }

    // 生成默认的ECharts配置
    public Map<String, Object> generateDefaultEChartsConfig(String chartType, Map<String, Object> data) {
        Map<String, Object> config = new java.util.HashMap<>();
        
        config.put("chartType", chartType);
        
        Map<String, Object> echartsConfig = new java.util.HashMap<>();
        echartsConfig.put("title", Map.of("text", "数据图表"));
        echartsConfig.put("tooltip", Map.of("trigger", "axis"));
        echartsConfig.put("xAxis", Map.of("type", "category", "data", List.of("暂无数据")));
        echartsConfig.put("yAxis", Map.of("type", "value", "name", "数值"));
        echartsConfig.put("series", List.of(Map.of(
            "name", "数据",
            "type", chartType,
            "data", List.of(0)
        )));
        
        config.put("echartsConfig", echartsConfig);
        config.put("options", Map.of(
            "title", "数据图表",
            "xAxis", "类别",
            "yAxis", "数值"
        ));
        
        return config;
    }
}
