package com.solar.ai.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.solar.ai.entity.ApiDocument;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * API文档Mapper接口
 * 继承MyBatis-Plus的BaseMapper，提供基础CRUD操作
 */
@Mapper
public interface ApiDocumentMapper extends BaseMapper<ApiDocument> {
    
    /**
     * 根据操作ID查找API文档
     */
    @Select("SELECT * FROM api_docs WHERE operation_id = #{operationId} AND is_active = true")
    ApiDocument findByOperationId(@Param("operationId") String operationId);
    
    /**
     * 查找所有活跃的API文档
     */
    @Select("SELECT * FROM api_docs WHERE is_active = true ORDER BY created_at DESC")
    List<ApiDocument> findAllActive();
    
    /**
     * 根据标签查找API文档
     */
    @Select("SELECT * FROM api_docs WHERE tag = #{tag} AND is_active = true ORDER BY created_at DESC")
    List<ApiDocument> findByTag(@Param("tag") String tag);
    
    /**
     * 根据HTTP方法查找API文档
     */
    @Select("SELECT * FROM api_docs WHERE method = #{method} AND is_active = true ORDER BY created_at DESC")
    List<ApiDocument> findByMethod(@Param("method") String method);
    
    /**
     * 根据操作ID列表查找API文档
     */
    @Select("<script>" +
            "SELECT * FROM api_docs WHERE operation_id IN " +
            "<foreach collection='operationIds' item='operationId' open='(' separator=',' close=')'>" +
            "#{operationId}" +
            "</foreach>" +
            " AND is_active = true" +
            "</script>")
    List<ApiDocument> findByOperationIds(@Param("operationIds") List<String> operationIds);
    
    /**
     * 向量相似度搜索（MySQL兼容版本）
     * 简单返回所有记录，由应用层计算相似度
     */
    @Select("SELECT * FROM api_docs " +
            "WHERE is_active = true " +
            "AND embedding IS NOT NULL " +
            "ORDER BY created_at DESC " +
            "LIMIT #{limit}")
    List<ApiDocument> findSimilarByEmbedding(@Param("queryEmbedding") String queryEmbedding, 
                                           @Param("limit") int limit);
    
    /**
     * 全文搜索（MySQL兼容版本）
     * 使用LIKE和MATCH AGAINST进行文本匹配
     */
    @Select("SELECT * FROM api_docs " +
            "WHERE is_active = true " +
            "AND (summary LIKE CONCAT('%', #{query}, '%') " +
            "     OR description LIKE CONCAT('%', #{query}, '%') " +
            "     OR business_terms LIKE CONCAT('%', #{query}, '%') " +
            "     OR path LIKE CONCAT('%', #{query}, '%')) " +
            "ORDER BY " +
            "CASE " +
            "   WHEN summary LIKE CONCAT('%', #{query}, '%') THEN 1 " +
            "   WHEN description LIKE CONCAT('%', #{query}, '%') THEN 2 " +
            "   WHEN business_terms LIKE CONCAT('%', #{query}, '%') THEN 3 " +
            "   ELSE 4 " +
            "END, created_at DESC " +
            "LIMIT #{limit}")
    List<ApiDocument> fullTextSearch(@Param("query") String query, @Param("limit") int limit);
    
    /**
     * 统计API数量
     */
    @Select("SELECT COUNT(*) FROM api_docs WHERE is_active = true")
    long countActive();
    
    /**
     * 按标签统计API数量
     */
    @Select("SELECT tag, COUNT(*) as count FROM api_docs WHERE is_active = true GROUP BY tag ORDER BY count DESC")
    List<Object> countByTag();
    
    /**
     * 按HTTP方法统计API数量
     */
    @Select("SELECT method, COUNT(*) as count FROM api_docs WHERE is_active = true GROUP BY method ORDER BY count DESC")
    List<Object> countByMethod();
}
