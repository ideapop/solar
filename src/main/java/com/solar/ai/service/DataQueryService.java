package com.solar.ai.service;

import com.solar.ai.model.ApiQuery;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.util.*;

@Service
public class DataQueryService {

    @Autowired
    private RestTemplate restTemplate;
    
    @Autowired
    private ObjectMapper objectMapper;

    // 模拟数据，实际项目中应该从真实的API获取
    private static final Map<String, Object> MOCK_DATA = new HashMap<>();
    
    static {
        // 发电量数据
        Map<String, Object> generationData = new HashMap<>();
        generationData.put("totalGeneration", 1250.5);
        generationData.put("dailyAverage", 41.68);
        generationData.put("peakHour", "14:00");
        generationData.put("efficiency", 0.85);
        MOCK_DATA.put("/api/solar/generation-data", generationData);
        
        // 设备状态数据
        Map<String, Object> deviceStatus = new HashMap<>();
        deviceStatus.put("totalDevices", 50);
        deviceStatus.put("onlineDevices", 48);
        deviceStatus.put("offlineDevices", 2);
        deviceStatus.put("maintenanceDevices", 0);
        MOCK_DATA.put("/api/solar/device-status", deviceStatus);
        
        // 天气数据
        Map<String, Object> weatherData = new HashMap<>();
        weatherData.put("temperature", 25.5);
        weatherData.put("humidity", 0.65);
        weatherData.put("solarIrradiance", 850.0);
        weatherData.put("windSpeed", 3.2);
        MOCK_DATA.put("/api/solar/weather-data", weatherData);
        
        // 效率分析数据
        Map<String, Object> efficiencyData = new HashMap<>();
        efficiencyData.put("overallEfficiency", 0.82);
        efficiencyData.put("inverterEfficiency", 0.95);
        efficiencyData.put("panelEfficiency", 0.18);
        efficiencyData.put("systemLosses", 0.05);
        MOCK_DATA.put("/api/solar/efficiency-analysis", efficiencyData);
        
        // 趋势分析数据
        Map<String, Object> trendData = new HashMap<>();
        trendData.put("monthlyTrend", "increasing");
        trendData.put("growthRate", 0.12);
        trendData.put("seasonalPattern", "summer_peak");
        trendData.put("yearlyGrowth", 0.15);
        MOCK_DATA.put("/api/solar/trend-analysis", trendData);
        
        // 性能指标数据
        Map<String, Object> performanceData = new HashMap<>();
        performanceData.put("availability", 0.98);
        performanceData.put("reliability", 0.96);
        performanceData.put("capacityFactor", 0.22);
        performanceData.put("performanceRatio", 0.85);
        MOCK_DATA.put("/api/solar/performance-metrics", performanceData);
    }

    public Map<String, Object> executeQueries(List<ApiQuery> queries) {
        Map<String, Object> result = new HashMap<>();
        
        for (ApiQuery query : queries) {
            try {
                Object data = executeQuery(query);
                result.put(query.getApiPath(), data);
            } catch (Exception e) {
                // 记录错误但继续执行其他查询
                result.put(query.getApiPath() + "_error", e.getMessage());
            }
        }
        
        return result;
    }

    private Object executeQuery(ApiQuery query) {
        // 在实际项目中，这里应该调用真实的API
        // 现在使用模拟数据
        
        if (MOCK_DATA.containsKey(query.getApiPath())) {
            Map<String, Object> data = new HashMap<>((Map<String, Object>) MOCK_DATA.get(query.getApiPath()));
            
            // 根据查询参数调整数据
            if (query.getParameters() != null) {
                adjustDataByParameters(data, query.getParameters());
            }
            
            return data;
        }
        
        // 如果API路径不存在，返回默认数据
        return createDefaultData(query.getApiPath());
    }

    private void adjustDataByParameters(Map<String, Object> data, Map<String, Object> parameters) {
        // 根据参数调整数据
        if (parameters.containsKey("timeRange")) {
            String timeRange = (String) parameters.get("timeRange");
            if ("last7days".equals(timeRange)) {
                // 调整数据为最近7天
                if (data.containsKey("totalGeneration")) {
                    data.put("totalGeneration", ((Number) data.get("totalGeneration")).doubleValue() * 0.25);
                }
            } else if ("last30days".equals(timeRange)) {
                // 调整数据为最近30天
                if (data.containsKey("totalGeneration")) {
                    data.put("totalGeneration", ((Number) data.get("totalGeneration")).doubleValue() * 1.0);
                }
            }
        }
        
        if (parameters.containsKey("deviceType")) {
            String deviceType = (String) parameters.get("deviceType");
            if ("inverter".equals(deviceType)) {
                data.put("deviceType", "inverter");
                data.put("deviceCount", 25);
            } else if ("panel".equals(deviceType)) {
                data.put("deviceType", "panel");
                data.put("deviceCount", 500);
            }
        }
    }

    private Map<String, Object> createDefaultData(String apiPath) {
        Map<String, Object> defaultData = new HashMap<>();
        defaultData.put("message", "API endpoint not found: " + apiPath);
        defaultData.put("status", "error");
        defaultData.put("timestamp", new Date());
        return defaultData;
    }

    // 实际API调用的方法（供未来使用）
    private Object callRealApi(ApiQuery query) {
        try {
            String url = buildApiUrl(query);
            
            if ("GET".equalsIgnoreCase(query.getMethod())) {
                return restTemplate.getForObject(url, Object.class);
            } else if ("POST".equalsIgnoreCase(query.getMethod())) {
                return restTemplate.postForObject(url, query.getParameters(), Object.class);
            }
            
        } catch (Exception e) {
            throw new RuntimeException("API调用失败: " + query.getApiPath(), e);
        }
        
        return null;
    }

    private String buildApiUrl(ApiQuery query) {
        StringBuilder url = new StringBuilder("http://localhost:8080" + query.getApiPath());
        
        if (query.getParameters() != null && !query.getParameters().isEmpty()) {
            url.append("?");
            for (Map.Entry<String, Object> entry : query.getParameters().entrySet()) {
                url.append(entry.getKey()).append("=").append(entry.getValue()).append("&");
            }
            url.setLength(url.length() - 1); // 移除最后的&
        }
        
        return url.toString();
    }
}
