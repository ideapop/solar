-- 创建API文档表
CREATE TABLE IF NOT EXISTS api_docs (
    id BIGSERIAL PRIMARY KEY,
    operation_id TEXT NOT NULL UNIQUE,
    method TEXT NOT NULL,
    path TEXT NOT NULL,
    tag TEXT,
    summary TEXT,
    description TEXT,
    fields_json JSONB,       -- 字段及解释
    examples_json JSONB,     -- 请求/响应示例
    business_terms TEXT,     -- 业务口径关键词
    embedding vector(1536),  -- 向量
    version TEXT,
    is_active BOOLEAN DEFAULT true,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 创建索引
CREATE INDEX IF NOT EXISTS idx_api_docs_operation_id ON api_docs(operation_id);
CREATE INDEX IF NOT EXISTS idx_api_docs_method ON api_docs(method);
CREATE INDEX IF NOT EXISTS idx_api_docs_tag ON api_docs(tag);
CREATE INDEX IF NOT EXISTS idx_api_docs_is_active ON api_docs(is_active);
CREATE INDEX IF NOT EXISTS idx_api_docs_embedding ON api_docs USING ivfflat (embedding vector_cosine_ops);

-- 创建全文搜索索引
CREATE INDEX IF NOT EXISTS idx_api_docs_fulltext ON api_docs USING gin(
    to_tsvector('chinese', summary || ' ' || description || ' ' || business_terms)
);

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

-- 插入示例数据
INSERT INTO api_docs (operation_id, method, path, tag, summary, description, business_terms, version) VALUES
('getPlantList', 'GET', '/api/solar/plants', '电站管理', '获取电站列表', '获取用户有权限访问的所有电站信息，支持分页和筛选', '电站,列表,权限,管理', '1.0'),
('getPlantDetail', 'GET', '/api/solar/plants/{plantId}', '电站管理', '获取电站详情', '获取指定电站的详细信息，包括基本信息、配置参数等', '电站,详情,配置,状态', '1.0'),
('getPowerData', 'GET', '/api/solar/plants/{plantId}/power', '数据查询', '获取发电量数据', '获取指定电站的发电量数据，支持时间范围查询', '发电量,功率,数据,趋势', '1.0'),
('getDailyPower', 'GET', '/api/solar/plants/{plantId}/power/daily', '数据查询', '获取日发电量数据', '获取指定电站的日发电量汇总数据', '日发电量,汇总,统计,日报', '1.0'),
('getMonthlyPower', 'GET', '/api/solar/plants/{plantId}/power/monthly', '数据查询', '获取月发电量数据', '获取指定电站的月发电量汇总数据', '月发电量,月度,报表,统计', '1.0'),
('getEfficiencyData', 'GET', '/api/solar/plants/{plantId}/efficiency', '数据分析', '获取效率数据', '获取指定电站的发电效率数据，包括PR值、效率曲线等', '效率,PR值,性能,评估', '1.0'),
('getWeatherData', 'GET', '/api/solar/plants/{plantId}/weather', '数据分析', '获取天气数据', '获取电站所在地的天气数据，包括温度、湿度、风速等', '天气,温度,湿度,风速,影响', '1.0'),
('getAlerts', 'GET', '/api/solar/plants/{plantId}/alerts', '告警管理', '获取告警数据', '获取指定电站的告警信息，包括设备故障、异常状态等', '告警,故障,异常,监控', '1.0'),
('getActiveAlerts', 'GET', '/api/solar/plants/{plantId}/alerts/active', '告警管理', '获取活跃告警', '获取指定电站当前活跃的告警信息', '活跃告警,实时,故障,状态', '1.0'),
('getDevices', 'GET', '/api/solar/plants/{plantId}/devices', '设备管理', '获取设备列表', '获取指定电站的设备列表，包括逆变器、组件等', '设备,逆变器,组件,状态', '1.0'),
('getDeviceStatus', 'GET', '/api/solar/plants/{plantId}/devices/{deviceId}/status', '设备管理', '获取设备状态', '获取指定设备的实时状态信息', '设备状态,监控,性能,参数', '1.0'),
('getStatistics', 'GET', '/api/solar/plants/{plantId}/statistics', '统计分析', '获取统计数据', '获取指定电站的统计汇总数据', '统计,汇总,报表,分析', '1.0'),
('getComparison', 'GET', '/api/solar/plants/{plantId}/statistics/comparison', '统计分析', '获取对比数据', '获取指定电站与历史同期或其他电站的对比数据', '对比,比较,分析,评估', '1.0')
ON CONFLICT (operation_id) DO NOTHING;
