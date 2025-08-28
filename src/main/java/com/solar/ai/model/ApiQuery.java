package com.solar.ai.model;

import lombok.Data;
import java.util.Map;

@Data
public class ApiQuery {
    private String apiPath;         // API路径
    private String method;          // HTTP方法
    private Map<String, Object> parameters;  // 查询参数
    private String description;     // 查询描述
}
