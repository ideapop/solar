package com.solar.ai.model;

import lombok.Data;
import java.util.List;
import java.util.Map;

@Data
public class ApiMetadata {
    private String path;                    // API路径
    private String method;                  // HTTP方法
    private String summary;                 // 接口摘要
    private String description;             // 详细描述
    private String businessMeaning;         // 业务含义
    private String useCase;                 // 使用场景
    private List<String> keywords;          // 关键词标签
    private List<String> parameters;        // 参数说明
    private String responseFormat;          // 响应格式
    private String example;                  // 使用示例
    private String category;                // 分类（如：电站管理、数据查询、告警等）
    private Integer priority;               // 优先级
    private Boolean isDeprecated;           // 是否已废弃
}
