package com.solar.ai.service;

import com.solar.ai.model.ApiQuery;
import com.solar.ai.model.Intent;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.util.*;

@Service
public class ConstrainedApiSelectorService {

    @Autowired
    private ObjectMapper objectMapper;

    // API约束规则
    private static final Map<String, List<String>> API_CONSTRAINTS = new HashMap<>();
    
    static {
        // 数据查询约束
        API_CONSTRAINTS.put("DATA_QUERY", Arrays.asList(
            "/api/solar/generation-data",
            "/api/solar/device-status",
            "/api/solar/weather-data"
        ));
        
        // 数据分析约束
        API_CONSTRAINTS.put("DATA_ANALYSIS", Arrays.asList(
            "/api/solar/efficiency-analysis",
            "/api/solar/trend-analysis",
            "/api/solar/performance-metrics"
        ));
        
        // 图表生成约束
        API_CONSTRAINTS.put("CHART_GENERATION", Arrays.asList(
            "/api/solar/chart-data",
            "/api/solar/visualization-data"
        ));
        
        // 对比分析约束
        API_CONSTRAINTS.put("COMPARISON", Arrays.asList(
            "/api/solar/device-comparison",
            "/api/solar/performance-comparison"
        ));
        
        // 预测分析约束
        API_CONSTRAINTS.put("PREDICTION", Arrays.asList(
            "/api/solar/prediction-models",
            "/api/solar/forecast-data"
        ));
        
        // 告警查询约束
        API_CONSTRAINTS.put("ALERT", Arrays.asList(
            "/api/solar/alerts",
            "/api/solar/device-faults"
        ));
    }

    // 参数约束规则
    private static final Map<String, Map<String, Object>> PARAMETER_CONSTRAINTS = new HashMap<>();
    
    static {
        // 时间范围约束
        Map<String, Object> timeConstraints = new HashMap<>();
        timeConstraints.put("allowedValues", Arrays.asList("last7days", "last30days", "last90days", "lastYear"));
        timeConstraints.put("defaultValue", "last30days");
        PARAMETER_CONSTRAINTS.put("timeRange", timeConstraints);
        
        // 设备类型约束
        Map<String, Object> deviceConstraints = new HashMap<>();
        deviceConstraints.put("allowedValues", Arrays.asList("inverter", "panel", "battery", "all"));
        deviceConstraints.put("defaultValue", "all");
        PARAMETER_CONSTRAINTS.put("deviceType", deviceConstraints);
        
        // 指标类型约束
        Map<String, Object> metricConstraints = new HashMap<>();
        metricConstraints.put("allowedValues", Arrays.asList("generation", "efficiency", "temperature", "voltage"));
        metricConstraints.put("defaultValue", "generation");
        PARAMETER_CONSTRAINTS.put("metric", metricConstraints);
    }

    public List<ApiQuery> selectConstrainedApis(Intent intent, String question, Map<String, Object> constraints) {
        List<ApiQuery> queries = new ArrayList<>();
        
        // 获取允许的API路径
        List<String> allowedApis = API_CONSTRAINTS.getOrDefault(intent.getType(), 
            Arrays.asList("/api/solar/generation-data"));
        
        // 应用约束条件
        List<String> filteredApis = applyApiConstraints(allowedApis, constraints);
        
        // 为每个API创建查询
        for (String apiPath : filteredApis) {
            ApiQuery query = new ApiQuery();
            query.setApiPath(apiPath);
            query.setMethod("GET");
            
            // 应用参数约束
            Map<String, Object> parameters = applyParameterConstraints(intent, constraints);
            query.setParameters(parameters);
            
            queries.add(query);
        }
        
        return queries;
    }

    private List<String> applyApiConstraints(List<String> apis, Map<String, Object> constraints) {
        List<String> filteredApis = new ArrayList<>(apis);
        
        // 根据约束条件过滤API
        if (constraints.containsKey("excludeApis")) {
            List<String> excludeApis = (List<String>) constraints.get("excludeApis");
            filteredApis.removeAll(excludeApis);
        }
        
        if (constraints.containsKey("includeOnlyApis")) {
            List<String> includeApis = (List<String>) constraints.get("includeOnlyApis");
            filteredApis.retainAll(includeApis);
        }
        
        // 如果没有匹配的API，返回默认API
        if (filteredApis.isEmpty()) {
            filteredApis.add("/api/solar/generation-data");
        }
        
        return filteredApis;
    }

    private Map<String, Object> applyParameterConstraints(Intent intent, Map<String, Object> constraints) {
        Map<String, Object> parameters = new HashMap<>();
        
        // 应用时间范围约束
        if (constraints.containsKey("timeRange")) {
            String timeRange = (String) constraints.get("timeRange");
            if (isValidParameterValue("timeRange", timeRange)) {
                parameters.put("timeRange", timeRange);
            } else {
                parameters.put("timeRange", getDefaultParameterValue("timeRange"));
            }
        } else if (intent.getTimeRange() != null) {
            parameters.put("timeRange", intent.getTimeRange());
        } else {
            parameters.put("timeRange", getDefaultParameterValue("timeRange"));
        }
        
        // 应用设备类型约束
        if (constraints.containsKey("deviceType")) {
            String deviceType = (String) constraints.get("deviceType");
            if (isValidParameterValue("deviceType", deviceType)) {
                parameters.put("deviceType", deviceType);
            } else {
                parameters.put("deviceType", getDefaultParameterValue("deviceType"));
            }
        } else if (intent.getDeviceType() != null) {
            parameters.put("deviceType", intent.getDeviceType());
        } else {
            parameters.put("deviceType", getDefaultParameterValue("deviceType"));
        }
        
        // 应用指标类型约束
        if (constraints.containsKey("metric")) {
            String metric = (String) constraints.get("metric");
            if (isValidParameterValue("metric", metric)) {
                parameters.put("metric", metric);
            } else {
                parameters.put("metric", getDefaultParameterValue("metric"));
            }
        } else if (intent.getMetric() != null) {
            parameters.put("metric", intent.getMetric());
        } else {
            parameters.put("metric", getDefaultParameterValue("metric"));
        }
        
        return parameters;
    }

    private boolean isValidParameterValue(String paramName, String value) {
        Map<String, Object> constraints = PARAMETER_CONSTRAINTS.get(paramName);
        if (constraints != null && constraints.containsKey("allowedValues")) {
            List<String> allowedValues = (List<String>) constraints.get("allowedValues");
            return allowedValues.contains(value);
        }
        return true; // 如果没有约束，认为有效
    }

    private String getDefaultParameterValue(String paramName) {
        Map<String, Object> constraints = PARAMETER_CONSTRAINTS.get(paramName);
        if (constraints != null && constraints.containsKey("defaultValue")) {
            return (String) constraints.get("defaultValue");
        }
        return null;
    }

    public Map<String, Object> validateConstraints(Map<String, Object> constraints) {
        Map<String, Object> validation = new HashMap<>();
        List<String> errors = new ArrayList<>();
        List<String> warnings = new ArrayList<>();
        
        // 验证API约束
        if (constraints.containsKey("excludeApis")) {
            List<String> excludeApis = (List<String>) constraints.get("excludeApis");
            for (String api : excludeApis) {
                if (!isValidApiPath(api)) {
                    warnings.add("未知的API路径: " + api);
                }
            }
        }
        
        if (constraints.containsKey("includeOnlyApis")) {
            List<String> includeApis = (List<String>) constraints.get("includeOnlyApis");
            for (String api : includeApis) {
                if (!isValidApiPath(api)) {
                    errors.add("无效的API路径: " + api);
                }
            }
        }
        
        // 验证参数约束
        for (Map.Entry<String, Object> entry : constraints.entrySet()) {
            String key = entry.getKey();
            Object value = entry.getValue();
            
            if (PARAMETER_CONSTRAINTS.containsKey(key)) {
                if (!isValidParameterValue(key, value.toString())) {
                    errors.add("无效的参数值: " + key + " = " + value);
                }
            }
        }
        
        validation.put("valid", errors.isEmpty());
        validation.put("errors", errors);
        validation.put("warnings", warnings);
        
        return validation;
    }

    private boolean isValidApiPath(String apiPath) {
        // 检查是否是有效的API路径
        return apiPath.startsWith("/api/solar/") && apiPath.length() > 10;
    }

    public Map<String, Object> getConstraintRules() {
        Map<String, Object> rules = new HashMap<>();
        rules.put("apiConstraints", API_CONSTRAINTS);
        rules.put("parameterConstraints", PARAMETER_CONSTRAINTS);
        return rules;
    }

    /**
     * 根据用户问题和历史上下文选择约束API
     */
    public com.solar.ai.model.ApiQuery selectConstrainedApi(String userQuestion, String historyContext, Intent intent) {
        // 创建约束条件
        Map<String, Object> constraints = new HashMap<>();
        
        // 根据意图类型设置约束
        if (intent != null && intent.getType() != null) {
            constraints.put("intentType", intent.getType());
        }
        
        // 根据历史上下文调整约束
        if (historyContext != null && !historyContext.isEmpty()) {
            constraints.put("context", historyContext);
        }
        
        // 调用现有的选择方法
        List<com.solar.ai.model.ApiQuery> queries = selectConstrainedApis(intent, userQuestion, constraints);
        
        // 返回最相关的API查询
        if (!queries.isEmpty()) {
            return queries.get(0);
        } else {
            // 返回默认API查询
            com.solar.ai.model.ApiQuery defaultQuery = new com.solar.ai.model.ApiQuery();
            defaultQuery.setApiPath("/api/solar/generation-data");
            defaultQuery.setMethod("GET");
            Map<String, Object> defaultParams = new HashMap<>();
            defaultParams.put("timeRange", "last30days");
            defaultParams.put("deviceType", "all");
            defaultParams.put("metric", "generation");
            defaultQuery.setParameters(defaultParams);
            return defaultQuery;
        }
    }
}
