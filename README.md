# 光伏数据AI分析助手

## 项目概述

这是一个基于Spring AI的光伏数据智能分析系统，能够根据用户的自然语言问题，自动查询系统API，提供数据分析和可视化图表。

## 功能特性

- 🤖 **智能意图识别**：使用RAG技术识别用户查询意图
- 🔍 **API知识库**：基于向量数据库的API语义检索
- 🎯 **智能API选择**：根据意图自动选择最合适的API
- 📊 **多维度分析**：支持聚合、统计、趋势、预测等分析
- 📈 **智能可视化**：自动生成ECharts/Plotly图表配置
- 🔍 **数据洞察**：提供专业的数据分析和洞察
- 💡 **智能建议**：基于分析结果提供改进建议
- 🌐 **微服务架构**：基于Spring Cloud的微服务架构
- 🔧 **易于集成**：可以轻松集成到现有的光伏监控系统

## 技术架构

### 核心技术栈
- **Spring Boot 3.2.0** - 应用框架
- **Spring AI 0.8.0** - AI集成框架
- **Spring Cloud 2023.0.0** - 微服务框架
- **OpenAI GPT-3.5-turbo** - 大语言模型
- **阿里Qwen Turbo** - 大语言模型
- **OpenAI text-embedding-ada-002** - 向量嵌入模型
- **阿里text-embedding-v1** - 向量嵌入模型
- **PgVector** - 向量数据库
- **ECharts/Plotly** - 图表库
- **H2 Database** - 内存数据库（用于开发测试）

### 系统架构
```
用户问题 → [意图识别/检索层 RAG]
          → [API 选择器：从 OpenAPI/知识库挑接口 + 生成参数]
          → [执行器：按 method/path/params 调用后端 API]
          → [分析器：pandas/SQL/Java 聚合、统计、预测]
          → [可视化：ECharts/Plotly 配置生成]
          → [答案 + 图表 + 追问上下文]

详细流程：
1. 意图识别服务：使用RAG检索相关API信息，识别用户意图
2. API选择器：根据意图从知识库选择最合适的API
3. 数据执行器：调用后端API获取原始数据
4. 数据分析器：进行聚合、统计、预测等分析
5. 可视化生成器：生成ECharts/Plotly图表配置
6. 结果整合：生成最终的分析报告和建议
```

## 快速开始

### 环境要求
- Java 17+
- Maven 3.6+
- OpenAI API Key（可选）
- 阿里云DashScope API Key（推荐）
- PostgreSQL 12+（生产环境，支持pgvector扩展）
- H2 Database（开发环境）

### 安装步骤

1. **克隆项目**
```bash
git clone <repository-url>
cd solar-ai-assistant
```

2. **配置API Key**
```bash
# 设置环境变量
export DASHSCOPE_API_KEY=your-dashscope-api-key
export OPENAI_API_KEY=your-openai-api-key

# 或者在application.yml中直接配置
spring:
  ai:
    dashscope:
      api-key: your-dashscope-api-key
    openai:
      api-key: your-openai-api-key
```

3. **启动应用**
```bash
mvn spring-boot:run
```

4. **访问应用**
- 主页面：http://localhost:8081
- API文档：http://localhost:8081/api/ai/health
- AI模型状态：http://localhost:8081/api/ai-model/status

## API接口

### 主要接口

#### POST /api/ai/analyze
分析用户问题并返回结果

**请求体：**
```json
{
  "question": "显示最近一周的发电量趋势",
  "userId": "user001",
  "plantId": "plant001",
  "timeRange": "week"
}
```

**响应体：**
```json
{
  "answer": "根据分析，最近一周的发电量呈现上升趋势...",
  "queries": [...],
  "data": {...},
  "chartData": "{...}",
  "chartType": "line",
  "insights": "关键发现...",
  "recommendations": ["建议1", "建议2"]
}
```

#### GET /api/ai-model/status
获取AI模型状态

**响应体：**
```json
{
  "openai": true,
  "qwen": true,
  "default": "qwen"
}
```

#### POST /api/ai-model/rag-test
测试RAG检索功能

**请求体：**
```json
{
  "query": "显示发电量数据",
  "taskType": "intent_recognition"
}
```

#### POST /api/management/init
初始化API知识库

#### GET /api/document/list
获取所有API文档

#### POST /api/document/import-swagger
从Swagger文档导入API

#### POST /api/document/search-hybrid
混合搜索API文档

#### POST /api/document/test-constrained-selection
测试强约束API选择

## 使用示例

### 示例问题
1. "显示最近一周的发电量趋势"
2. "分析哪个电站效率最高"
3. "比较不同月份的发电量"
4. "查看今天的告警信息"
5. "分析天气对发电效率的影响"

### 系统会自动：
1. 解析用户问题
2. 生成相应的API查询
3. 获取数据
4. 生成合适的图表
5. 提供专业分析
6. 给出改进建议

## 数据库维护方案

### API文档数据库设计

系统采用PostgreSQL数据库维护API文档，支持向量检索和全文搜索：

```sql
CREATE TABLE api_docs(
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
  embedding vector(1536)   -- 向量
);
```

### 检索流程

1. **检索文本构建**：用户问题 + 历史追问
2. **向量检索**：top-k（k=3~5）候选API
3. **强约束选择**：从候选operationId中选择一个
4. **参数生成**：根据意图生成调用参数

### 优势

- **动态更新**：支持API文档的实时更新
- **版本管理**：支持API版本控制
- **向量检索**：基于语义的智能检索
- **全文搜索**：基于关键词的精确检索
- **强约束**：确保AI只能选择有效的API

## 配置说明

### 主要配置项

```yaml
spring:
  ai:
    # 阿里Qwen配置（推荐）
    dashscope:
      api-key: ${DASHSCOPE_API_KEY}
      chat:
        options:
          model: qwen-turbo
          temperature: 0.7
          max-tokens: 2000
      embedding:
        options:
          model: text-embedding-v1
          dimensions: 1536
    
    # OpenAI配置（备用）
    openai:
      api-key: ${OPENAI_API_KEY}
      chat:
        options:
          model: gpt-3.5-turbo
          temperature: 0.7
          max-tokens: 2000
      embedding:
        options:
          model: text-embedding-ada-002
          dimensions: 1536

# 外部API配置
solar:
  api:
    base-url: http://your-solar-api-server
    timeout: 5000
```

### 自定义API端点

在`AiQueryService`中修改`SYSTEM_PROMPT`来添加或修改可用的API端点：

```java
private static final String SYSTEM_PROMPT = """
    可用的API端点：
    1. /api/solar/plants - 获取电站列表
    2. /api/solar/plants/{plantId}/power - 获取发电量数据
    3. /api/solar/plants/{plantId}/efficiency - 获取效率数据
    4. /api/solar/plants/{plantId}/weather - 获取天气数据
    5. /api/solar/plants/{plantId}/alerts - 获取告警数据
    // 添加更多端点...
    """;
```

## 部署指南

### 开发环境
```bash
mvn spring-boot:run
```

### 生产环境
```bash
# 打包
mvn clean package

# 运行
java -jar target/solar-ai-assistant-1.0.0.jar
```

### Docker部署
```dockerfile
FROM openjdk:17-jdk-slim
COPY target/solar-ai-assistant-1.0.0.jar app.jar
EXPOSE 8081
ENTRYPOINT ["java", "-jar", "/app.jar"]
```

## 扩展开发

### 添加新的图表类型
1. 在`ChartGenerationService`中添加新的图表类型
2. 在前端HTML中添加对应的渲染逻辑

### 集成新的数据源
1. 在`DataQueryService`中添加新的API调用方法
2. 更新`AiQueryService`中的系统提示词

### 自定义分析逻辑
1. 修改`AnalysisService`中的分析提示词
2. 添加领域特定的分析规则

## 故障排除

### 常见问题

1. **OpenAI API调用失败**
   - 检查API Key是否正确
   - 确认网络连接正常
   - 检查API配额是否充足

2. **外部API调用失败**
   - 检查API服务是否正常运行
   - 确认URL和参数配置正确
   - 检查网络连接

3. **图表生成失败**
   - 检查数据格式是否正确
   - 确认Chart.js库已正确加载

## 贡献指南

1. Fork项目
2. 创建功能分支
3. 提交更改
4. 推送到分支
5. 创建Pull Request

## 许可证

MIT License

## 联系方式

如有问题或建议，请联系开发团队。
