package com.solar.ai.model;

import lombok.Data;
import java.util.List;
import java.util.Map;

@Data
public class Intent {
    private String type;                    // 意图类型
    private List<String> subIntents;        // 子意图
    private Map<String, Object> entities;   // 实体识别结果
    private Double confidence;              // 置信度
    private String timeRange;               // 时间范围
    private String dataType;                // 数据类型
    private String chartType;               // 期望图表类型
    private List<String> filters;           // 过滤条件
    private String aggregation;             // 聚合方式
    private String deviceType;              // 设备类型
    private String metric;                  // 指标类型
}
