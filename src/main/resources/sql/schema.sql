-- PostgreSQL数据库初始化脚本
-- 创建api_docs表

-- 启用向量扩展（如果还没有启用）
CREATE EXTENSION IF NOT EXISTS vector;

-- 删除表（如果存在）
DROP TABLE IF EXISTS api_docs;

-- 创建api_docs表
CREATE TABLE api_docs (
    id BIGSERIAL PRIMARY KEY,
    operation_id VARCHAR(255) NOT NULL UNIQUE,
    method VARCHAR(10) NOT NULL,
    path VARCHAR(500) NOT NULL,
    tag VARCHAR(255),
    summary TEXT,
    description TEXT,
    fields_json JSONB,
    examples_json JSONB,
    business_terms TEXT,
    embedding vector(1536),
    version VARCHAR(50),
    is_active BOOLEAN DEFAULT true,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 创建索引
CREATE INDEX idx_api_docs_operation_id ON api_docs(operation_id);
CREATE INDEX idx_api_docs_method ON api_docs(method);
CREATE INDEX idx_api_docs_tag ON api_docs(tag);
CREATE INDEX idx_api_docs_is_active ON api_docs(is_active);
CREATE INDEX idx_api_docs_created_at ON api_docs(created_at);

-- 向量索引（用于相似度搜索）
CREATE INDEX idx_api_docs_embedding ON api_docs USING ivfflat (embedding vector_cosine_ops);

-- 全文搜索索引
CREATE INDEX idx_api_docs_text_search ON api_docs USING gin(to_tsvector('chinese', COALESCE(summary, '') || ' ' || COALESCE(description, '') || ' ' || COALESCE(business_terms, '')));

-- 创建更新时间触发器
CREATE OR REPLACE FUNCTION update_updated_at_column()
RETURNS TRIGGER AS $$
BEGIN
    NEW.updated_at = CURRENT_TIMESTAMP;
    RETURN NEW;
END;
$$ language 'plpgsql';

CREATE TRIGGER update_api_docs_updated_at 
    BEFORE UPDATE ON api_docs 
    FOR EACH ROW 
    EXECUTE FUNCTION update_updated_at_column();

-- 插入一些测试数据
INSERT INTO api_docs (operation_id, method, path, tag, summary, description, business_terms, version, is_active) VALUES
('testGetApiDocs', 'GET', '/api/test/docs', '测试接口', '获取API文档测试', '这是一个用于测试的API接口', '测试,API,文档', '1.0', true),
('testPostData', 'POST', '/api/test/data', '测试接口', '提交测试数据', '用于提交测试数据的接口', '测试,数据,提交', '1.0', true);

-- 查看表结构
\d api_docs;
