package com.solar.ai.service;

import com.solar.ai.entity.ApiDocument;
import com.solar.ai.mapper.ApiDocumentMapper;
import com.solar.ai.model.ApiMetadata;
import com.solar.ai.model.Intent;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;

import java.util.*;

@Service
public class ApiDocumentService {

    @Autowired
    private ApiDocumentMapper apiDocumentMapper;
    
    @Autowired
    private ObjectMapper objectMapper;

    // 模拟API文档数据
    private static final Map<String, ApiMetadata> API_DOCS = new HashMap<>();
    
    static {
        // 发电量数据API
        ApiMetadata generationApi = new ApiMetadata();
        generationApi.setPath("/api/solar/generation-data");
        generationApi.setMethod("GET");
        generationApi.setDescription("获取光伏发电量数据");
        generationApi.setParameters(Arrays.asList("timeRange", "deviceType", "metric"));
        generationApi.setResponseFormat("JSON");
        generationApi.setExample("{\"totalGeneration\": 1250.5, \"dailyAverage\": 41.68}");
        API_DOCS.put("/api/solar/generation-data", generationApi);
        
        // 设备状态API
        ApiMetadata deviceApi = new ApiMetadata();
        deviceApi.setPath("/api/solar/device-status");
        deviceApi.setMethod("GET");
        deviceApi.setDescription("获取设备运行状态");
        deviceApi.setParameters(Arrays.asList("deviceType", "status"));
        deviceApi.setResponseFormat("JSON");
        deviceApi.setExample("{\"totalDevices\": 50, \"onlineDevices\": 48}");
        API_DOCS.put("/api/solar/device-status", deviceApi);
        
        // 天气数据API
        ApiMetadata weatherApi = new ApiMetadata();
        weatherApi.setPath("/api/solar/weather-data");
        weatherApi.setMethod("GET");
        weatherApi.setDescription("获取天气相关数据");
        weatherApi.setParameters(Arrays.asList("location", "date"));
        weatherApi.setResponseFormat("JSON");
        weatherApi.setExample("{\"temperature\": 25.5, \"solarIrradiance\": 850.0}");
        API_DOCS.put("/api/solar/weather-data", weatherApi);
    }

    // 数据库操作方法
    public List<ApiDocument> getAllActive() {
        return apiDocumentMapper.findAllActive();
    }

    public ApiDocument getById(Long id) {
        return apiDocumentMapper.selectById(id);
    }

    public ApiDocument getByOperationId(String operationId) {
        return apiDocumentMapper.findByOperationId(operationId);
    }

    public ApiDocument saveApiDocument(ApiDocument apiDocument) {
        if (apiDocument.getId() == null) {
            apiDocumentMapper.insert(apiDocument);
        } else {
            apiDocumentMapper.updateById(apiDocument);
        }
        return apiDocument;
    }

    public List<ApiDocument> saveApiDocuments(List<ApiDocument> apiDocuments) {
        List<ApiDocument> savedDocuments = new ArrayList<>();
        for (ApiDocument doc : apiDocuments) {
            savedDocuments.add(saveApiDocument(doc));
        }
        return savedDocuments;
    }

    public void deleteApiDocument(String operationId) {
        ApiDocument doc = getByOperationId(operationId);
        if (doc != null) {
            doc.setIsActive(false);
            apiDocumentMapper.updateById(doc);
        }
    }

    public List<ApiDocument> getByTag(String tag) {
        return apiDocumentMapper.findByTag(tag);
    }

    public List<ApiDocument> getByMethod(String method) {
        return apiDocumentMapper.findByMethod(method);
    }

    // 搜索方法
    public List<ApiDocument> searchSimilar(String query, int limit) {
        return apiDocumentMapper.fullTextSearch(query, limit);
    }

    public List<ApiDocument> fullTextSearch(String query, int limit) {
        return apiDocumentMapper.fullTextSearch(query, limit);
    }

    public List<ApiDocument> hybridSearch(String query, int limit) {
        // 混合搜索：结合全文搜索和向量搜索
        List<ApiDocument> textResults = fullTextSearch(query, limit / 2);
        List<ApiDocument> vectorResults = apiDocumentMapper.findSimilarByEmbedding(query, limit / 2);
        
        // 合并结果并去重
        Set<Long> seenIds = new HashSet<>();
        List<ApiDocument> combinedResults = new ArrayList<>();
        
        for (ApiDocument doc : textResults) {
            if (!seenIds.contains(doc.getId())) {
                combinedResults.add(doc);
                seenIds.add(doc.getId());
            }
        }
        
        for (ApiDocument doc : vectorResults) {
            if (!seenIds.contains(doc.getId()) && combinedResults.size() < limit) {
                combinedResults.add(doc);
                seenIds.add(doc.getId());
            }
        }
        
        return combinedResults;
    }

    // 数据库连接检查
    public boolean checkDatabaseConnection() {
        try {
            apiDocumentMapper.countActive();
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    // 统计方法
    public Map<String, Object> getStatistics() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("totalCount", apiDocumentMapper.countActive());
        stats.put("byTag", apiDocumentMapper.countByTag());
        stats.put("byMethod", apiDocumentMapper.countByMethod());
        return stats;
    }

    // 简单搜索
    public List<ApiDocument> simpleSearch(String query, int limit) {
        return fullTextSearch(query, limit);
    }

    // 获取API文档（兼容方法）
    public ApiDocument getApiDocumentByOperationId(String operationId) {
        return getByOperationId(operationId);
    }

    // 原有的API文档方法（保持兼容性）
    public List<ApiMetadata> getAllApis() {
        return new ArrayList<>(API_DOCS.values());
    }

    public ApiMetadata getApiByPath(String path) {
        return API_DOCS.get(path);
    }

    public List<ApiMetadata> searchApis(String keyword) {
        List<ApiMetadata> results = new ArrayList<>();
        
        for (ApiMetadata api : API_DOCS.values()) {
            if (api.getDescription().toLowerCase().contains(keyword.toLowerCase()) ||
                api.getPath().toLowerCase().contains(keyword.toLowerCase())) {
                results.add(api);
            }
        }
        
        return results;
    }

    public Map<String, Object> getApiDocumentation() {
        Map<String, Object> documentation = new HashMap<>();
        documentation.put("apis", getAllApis());
        documentation.put("totalCount", API_DOCS.size());
        documentation.put("lastUpdated", new Date());
        return documentation;
    }

    public boolean addApi(ApiMetadata api) {
        if (api.getPath() != null && !API_DOCS.containsKey(api.getPath())) {
            API_DOCS.put(api.getPath(), api);
            return true;
        }
        return false;
    }

    public boolean updateApi(String path, ApiMetadata api) {
        if (API_DOCS.containsKey(path)) {
            API_DOCS.put(path, api);
            return true;
        }
        return false;
    }

    public boolean deleteApi(String path) {
        return API_DOCS.remove(path) != null;
    }
}
