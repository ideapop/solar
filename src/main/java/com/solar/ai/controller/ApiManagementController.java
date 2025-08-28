package com.solar.ai.controller;

import com.solar.ai.model.ApiMetadata;
import com.solar.ai.service.ApiKnowledgeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/management")
@CrossOrigin(origins = "*")
public class ApiManagementController {

    @Autowired
    private ApiKnowledgeService apiKnowledgeService;

    @PostMapping("/init")
    public ResponseEntity<String> initializeApiKnowledge() {
        try {
            apiKnowledgeService.initializeApiKnowledge();
            return ResponseEntity.ok("API知识库初始化成功");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("初始化失败: " + e.getMessage());
        }
    }

    @GetMapping("/search")
    public ResponseEntity<List<ApiMetadata>> searchApis(@RequestParam String query) {
        try {
            List<ApiMetadata> results = apiKnowledgeService.searchRelevantApis(query);
            return ResponseEntity.ok(results);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @PostMapping("/metadata")
    public ResponseEntity<String> addApiMetadata(@RequestBody ApiMetadata metadata) {
        try {
            // 这里可以添加保存API元数据的逻辑
            return ResponseEntity.ok("API元数据添加成功");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("添加失败: " + e.getMessage());
        }
    }

    @GetMapping("/health")
    public ResponseEntity<Map<String, Object>> health() {
        Map<String, Object> health = Map.of(
            "status", "UP",
            "service", "API Management Service",
            "version", "1.0.0"
        );
        return ResponseEntity.ok(health);
    }
}
