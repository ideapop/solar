package com.solar.ai.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * API文档实体类
 * 使用MyBatis-Plus注解
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName(value = "api_docs", autoResultMap = true)
public class ApiDocument {
    
    /**
     * 主键ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;
    
    /**
     * 操作ID，唯一标识
     */
    @TableField(value = "operation_id")
    private String operationId;
    
    /**
     * HTTP方法
     */
    @TableField(value = "method")
    private String method;
    
    /**
     * API路径
     */
    @TableField(value = "path")
    private String path;
    
    /**
     * 标签分类
     */
    @TableField(value = "tag")
    private String tag;
    
    /**
     * API摘要
     */
    @TableField(value = "summary")
    private String summary;
    
    /**
     * API详细描述
     */
    @TableField(value = "description")
    private String description;
    
    /**
     * 字段信息，存储为JSON
     */
    @TableField(value = "fields_json", typeHandler = JacksonTypeHandler.class)
    private Map<String, Object> fieldsJson;
    
    /**
     * 示例信息，存储为JSON
     */
    @TableField(value = "examples_json", typeHandler = JacksonTypeHandler.class)
    private Map<String, Object> examplesJson;
    
    /**
     * 业务术语
     */
    @TableField(value = "business_terms")
    private String businessTerms;
    
    /**
     * 向量嵌入数据（JSON格式存储）
     */
    @TableField(value = "embedding")
    private String embedding;
    
    /**
     * 版本号
     */
    @TableField(value = "version")
    private String version;
    
    /**
     * 是否激活
     */
    @TableField(value = "is_active")
    @TableLogic(value = "true", delval = "false")
    private Boolean isActive = true;
    
    /**
     * 创建时间
     */
    @TableField(value = "created_at", fill = FieldFill.INSERT)
    private LocalDateTime createdAt;
    
    /**
     * 更新时间
     */
    @TableField(value = "updated_at", fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;
    
    /**
     * 生成用于向量化的文本
     */
    public String generateEmbeddingText() {
        StringBuilder text = new StringBuilder();
        
        if (summary != null) {
            text.append(summary).append(" ");
        }
        
        if (description != null) {
            text.append(description).append(" ");
        }
        
        if (fieldsJson != null) {
            text.append("字段信息: ").append(fieldsJson.toString()).append(" ");
        }
        
        if (examplesJson != null) {
            text.append("示例: ").append(examplesJson.toString()).append(" ");
        }
        
        if (businessTerms != null) {
            text.append("业务术语: ").append(businessTerms).append(" ");
        }
        
        return text.toString().trim();
    }
}