package com.solar.ai.model;

import lombok.Data;
import java.util.List;
import java.util.Map;

@Data
public class AnalysisResponse {
    private String answer;          // AI生成的回答
    private List<ApiQuery> queries; // 执行的API查询列表
    private Map<String, Object> data; // 查询到的数据
    private String chartData;       // 图表数据（JSON格式）
    private String chartType;       // 图表类型
    private String insights;        // 数据洞察
    private List<String> recommendations; // 建议
}
