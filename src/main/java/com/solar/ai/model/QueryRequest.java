package com.solar.ai.model;

import lombok.Data;

@Data
public class QueryRequest {
    private String question;        // 用户自然语言问题
    private String userId;          // 用户ID
    private String plantId;         // 电站ID（可选）
    private String timeRange;       // 时间范围（可选）
    private String chartType;       // 期望的图表类型（可选）
}
