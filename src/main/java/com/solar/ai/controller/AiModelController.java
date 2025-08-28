package com.solar.ai.controller;

import com.solar.ai.service.AiModelSelectorService;
import com.solar.ai.service.EnhancedRagService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.HashMap;

@RestController
@RequestMapping("/api/ai-model")
@CrossOrigin(origins = "*")
public class AiModelController {

    @Autowired
    private AiModelSelectorService aiModelSelector;

    @Autowired
    private EnhancedRagService enhancedRagService;

    @GetMapping("/status")
    public ResponseEntity<Map<String, Object>> getModelStatus() {
        Map<String, Object> status = new HashMap<>();
        
        status.put("openai", aiModelSelector.isModelAvailable(AiModelSelectorService.AiModel.OPENAI));
        status.put("qwen", aiModelSelector.isModelAvailable(AiModelSelectorService.AiModel.QWEN));
        status.put("default", "qwen");
        
        return ResponseEntity.ok(status);
    }

    @PostMapping("/rag-test")
    public ResponseEntity<Map<String, Object>> testRag(@RequestBody Map<String, String> request) {
        try {
            String query = request.get("query");
            String taskType = request.getOrDefault("taskType", "intent_recognition");
            
            String result = enhancedRagService.hybridSearch(query, taskType);
            
            Map<String, Object> response = new HashMap<>();
            response.put("query", query);
            response.put("taskType", taskType);
            response.put("result", result);
            response.put("success", true);
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("error", e.getMessage());
            
            return ResponseEntity.badRequest().body(response);
        }
    }

    @PostMapping("/model-test")
    public ResponseEntity<Map<String, Object>> testModel(@RequestBody Map<String, String> request) {
        try {
            String model = request.get("model");
            String taskType = request.get("taskType");
            
            AiModelSelectorService.AiModel aiModel = AiModelSelectorService.AiModel.valueOf(model.toUpperCase());
            AiModelSelectorService.AiModel recommended = aiModelSelector.recommendModel(taskType);
            
            Map<String, Object> response = new HashMap<>();
            response.put("requestedModel", model);
            response.put("recommendedModel", recommended.getValue());
            response.put("isAvailable", aiModelSelector.isModelAvailable(aiModel));
            response.put("success", true);
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("error", e.getMessage());
            
            return ResponseEntity.badRequest().body(response);
        }
    }

    @GetMapping("/recommend")
    public ResponseEntity<Map<String, Object>> getRecommendation(@RequestParam String taskType) {
        try {
            AiModelSelectorService.AiModel recommended = aiModelSelector.recommendModel(taskType);
            
            Map<String, Object> response = new HashMap<>();
            response.put("taskType", taskType);
            response.put("recommendedModel", recommended.getValue());
            response.put("isAvailable", aiModelSelector.isModelAvailable(recommended));
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("error", e.getMessage());
            
            return ResponseEntity.badRequest().body(response);
        }
    }
}
