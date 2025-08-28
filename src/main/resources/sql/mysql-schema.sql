-- MySQL数据库初始化脚本
-- 创建api_docs表

-- 选择数据库
USE ai;

-- 删除表（如果存在）
DROP TABLE IF EXISTS api_docs;

-- 创建api_docs表
CREATE TABLE api_docs (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    operation_id VARCHAR(255) NOT NULL UNIQUE COMMENT 'API操作ID',
    method VARCHAR(10) NOT NULL COMMENT 'HTTP方法',
    path VARCHAR(500) NOT NULL COMMENT 'API路径',
    tag VARCHAR(255) COMMENT '标签分类',
    summary TEXT COMMENT 'API摘要',
    description TEXT COMMENT 'API详细描述',
    fields_json JSON COMMENT '字段信息JSON',
    examples_json JSON COMMENT '示例信息JSON',
    business_terms TEXT COMMENT '业务术语',
    embedding TEXT COMMENT '向量嵌入数据（JSON格式）',
    version VARCHAR(50) COMMENT '版本号',
    is_active BOOLEAN DEFAULT true COMMENT '是否激活',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    
    INDEX idx_operation_id (operation_id),
    INDEX idx_method (method),
    INDEX idx_tag (tag),
    INDEX idx_is_active (is_active),
    INDEX idx_created_at (created_at),
    
    -- 全文搜索索引
    FULLTEXT idx_text_search (summary, description, business_terms)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='API文档表';

-- 插入一些测试数据
INSERT INTO api_docs (operation_id, method, path, tag, summary, description, business_terms, version, is_active) VALUES
('testGetApiDocs', 'GET', '/api/test/docs', '测试接口', '获取API文档测试', '这是一个用于测试的API接口，用于验证数据库连接和基本功能', '测试,API,文档', '1.0', true),
('testPostData', 'POST', '/api/test/data', '测试接口', '提交测试数据', '用于提交测试数据的接口，支持JSON格式的数据提交', '测试,数据,提交', '1.0', true),
('solarPowerData', 'GET', '/api/solar/power', '光伏数据', '获取光伏发电数据', '获取指定电站的实时发电功率数据，支持时间范围查询', '光伏,发电,功率,数据', '1.0', true),
('solarEnergyStats', 'GET', '/api/solar/energy/stats', '光伏统计', '获取发电量统计', '获取电站的发电量统计数据，支持按小时、日、月聚合', '光伏,发电量,统计,聚合', '1.0', true),
('deviceAlarms', 'GET', '/api/device/alarms', '设备告警', '查询设备告警信息', '查询设备的告警信息，支持按告警级别和状态筛选', '设备,告警,监控,状态', '1.0', true);

-- 查看表结构
DESCRIBE api_docs;

-- 查看插入的数据
SELECT operation_id, method, path, tag, summary FROM api_docs WHERE is_active = true;
