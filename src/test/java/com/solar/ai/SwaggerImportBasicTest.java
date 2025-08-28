package com.solar.ai;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.solar.ai.entity.ApiDocument;
import com.solar.ai.service.SwaggerImportService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 基本的Swagger导入测试
 * 不依赖Spring Boot，直接测试核心功能
 */
public class SwaggerImportBasicTest {

    private SwaggerImportService swaggerImportService;
    private ObjectMapper objectMapper;
    private Map<String, Object> swaggerDoc;

    @BeforeEach
    void setUp() throws IOException {
        // 创建服务实例
        swaggerImportService = new SwaggerImportService();
        objectMapper = new ObjectMapper();
        
        // 手动设置ObjectMapper（因为测试中不使用Spring容器）
        try {
            java.lang.reflect.Field objectMapperField = SwaggerImportService.class.getDeclaredField("objectMapper");
            objectMapperField.setAccessible(true);
            objectMapperField.set(swaggerImportService, objectMapper);
        } catch (Exception e) {
            throw new RuntimeException("无法设置ObjectMapper", e);
        }
        
        // 加载测试用的Swagger文档
        File swaggerFile = new File("src/test/monitor-api-docs.json");
        assertTrue(swaggerFile.exists(), "Swagger测试文件不存在");
        
        swaggerDoc = objectMapper.readValue(swaggerFile, Map.class);
        System.out.println("✅ 成功加载Swagger文档: " + swaggerFile.getName());
        System.out.println("📁 文件大小: " + formatFileSize(swaggerFile.length()));
    }

    @Test
    void testValidateSwaggerFormat() {
        System.out.println("\n🔍 验证Swagger文档格式...");
        
        // 测试Swagger文档格式验证
        boolean isValid = swaggerImportService.validateSwaggerFormat(swaggerDoc);
        assertTrue(isValid, "Swagger文档格式验证失败");
        
        System.out.println("✅ Swagger文档格式验证通过");
        
        // 验证基本结构
        assertTrue(swaggerDoc.containsKey("swagger") || swaggerDoc.containsKey("openapi"));
        assertTrue(swaggerDoc.containsKey("paths"));
        assertTrue(swaggerDoc.containsKey("info"));
        
        Map<String, Object> paths = (Map<String, Object>) swaggerDoc.get("paths");
        assertFalse(paths.isEmpty(), "paths不应该为空");
        
        System.out.println("📊 API路径数量: " + paths.size());
    }

    @Test
    void testImportFromSwagger() {
        System.out.println("\n📥 开始导入Swagger文档...");
        
        // 执行导入
        List<ApiDocument> importedDocs = swaggerImportService.importFromSwagger(swaggerDoc);
        
        // 验证导入结果
        assertNotNull(importedDocs);
        assertTrue(importedDocs.size() > 0, "应该导入了一些API文档");
        
        System.out.println("✅ 成功解析 " + importedDocs.size() + " 个API文档");
        
        // 验证第一个API文档的基本信息
        ApiDocument firstDoc = importedDocs.get(0);
        assertNotNull(firstDoc.getOperationId(), "operationId不能为空");
        assertNotNull(firstDoc.getMethod(), "method不能为空");
        assertNotNull(firstDoc.getPath(), "path不能为空");
        
        // 打印一些示例
        System.out.println("\n📋 导入的API示例 (前5个):");
        importedDocs.stream().limit(5).forEach(doc -> {
            System.out.println(String.format("  %s %s - %s", 
                doc.getMethod(), doc.getPath(), doc.getSummary()));
        });
    }

    @Test
    void testImportStatistics() {
        System.out.println("\n📈 获取导入统计信息...");
        
        // 执行导入
        List<ApiDocument> importedDocs = swaggerImportService.importFromSwagger(swaggerDoc);
        
        // 获取统计信息
        Map<String, Object> stats = swaggerImportService.getImportStats(importedDocs);
        
        assertNotNull(stats);
        assertTrue((Integer) stats.get("totalImported") > 0);
        
        Map<String, Long> methodStats = (Map<String, Long>) stats.get("methodStats");
        assertNotNull(methodStats);
        
        Map<String, Long> tagStats = (Map<String, Long>) stats.get("tagStats");
        assertNotNull(tagStats);
        
        System.out.println("📊 导入统计信息:");
        System.out.println("  总计: " + stats.get("totalImported"));
        System.out.println("  按方法统计: " + methodStats);
        System.out.println("  按标签统计: " + tagStats);
    }

    @Test
    void testFullImportProcess() {
        System.out.println("\n🚀 执行完整导入流程...");
        
        long startTime = System.currentTimeMillis();
        
        // 1. 验证文档格式
        boolean isValid = swaggerImportService.validateSwaggerFormat(swaggerDoc);
        assertTrue(isValid, "Swagger文档格式验证失败");
        
        // 2. 解析文档
        List<ApiDocument> importedDocs = swaggerImportService.importFromSwagger(swaggerDoc);
        assertNotNull(importedDocs);
        assertTrue(importedDocs.size() > 0);
        
        long endTime = System.currentTimeMillis();
        long duration = endTime - startTime;
        
        System.out.println("✅ 完整导入流程完成!");
        System.out.println("⏱️  总耗时: " + duration + "ms");
        System.out.println("📊 导入API数量: " + importedDocs.size());
        System.out.println("⚡ 平均每个API耗时: " + (duration / importedDocs.size()) + "ms");
        
        // 3. 验证导入结果
        Map<String, Object> stats = swaggerImportService.getImportStats(importedDocs);
        System.out.println("📈 导入统计:");
        System.out.println("  总计: " + stats.get("totalImported"));
        System.out.println("  按方法统计: " + stats.get("methodStats"));
        System.out.println("  按标签统计: " + stats.get("tagStats"));
        
        // 验证性能要求（每个API导入时间不超过200ms）
        assertTrue(duration / importedDocs.size() < 200, "API导入速度过慢");
    }

    private String formatFileSize(long bytes) {
        if (bytes < 1024) return bytes + " B";
        if (bytes < 1024 * 1024) return String.format("%.1f KB", bytes / 1024.0);
        return String.format("%.1f MB", bytes / (1024.0 * 1024.0));
    }
}
