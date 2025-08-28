# API文档补充指南

## 概述

本文档详细说明如何将Swagger接口文档导入到API文档数据库中，以及需要补充哪些信息。

## 1. Swagger文档导入流程

### 1.1 基本导入步骤

1. **准备Swagger文档**：确保Swagger文档格式正确，包含完整的API信息
2. **调用导入接口**：使用`POST /api/document/import-swagger`接口导入
3. **验证导入结果**：检查导入的API文档是否完整
4. **补充缺失信息**：对不完整的API文档进行手动补充

### 1.2 导入接口调用示例

```bash
curl -X POST "http://localhost:8081/api/document/import-swagger" \
  -H "Content-Type: application/json" \
  -d @swagger-doc.json
```

## 2. 需要补充的信息

### 2.1 基本信息

| 字段 | 说明 | 格式要求 | 示例 |
|------|------|----------|------|
| `summary` | API摘要 | 简洁明了的功能描述 | "获取发电量数据" |
| `description` | API详细描述 | 包含功能、参数、返回值说明 | "获取指定电站的发电量数据，支持时间范围查询和聚合分析" |
| `businessTerms` | 业务术语 | 逗号分隔的关键词 | "发电量,功率,数据,趋势,时间范围" |

### 2.2 字段信息 (fieldsJson)

#### 2.2.1 路径参数 (pathParameters)

```json
{
  "pathParameters": {
    "plantId": {
      "name": "plantId",
      "description": "电站ID",
      "type": "string",
      "required": true,
      "example": "plant001"
    }
  }
}
```

#### 2.2.2 查询参数 (queryParameters)

```json
{
  "queryParameters": {
    "startTime": {
      "name": "startTime",
      "description": "开始时间",
      "type": "string",
      "required": false,
      "format": "yyyy-MM-dd HH:mm:ss",
      "example": "2024-01-01 00:00:00"
    },
    "endTime": {
      "name": "endTime",
      "description": "结束时间",
      "type": "string",
      "required": false,
      "format": "yyyy-MM-dd HH:mm:ss",
      "example": "2024-01-31 23:59:59"
    },
    "aggregation": {
      "name": "aggregation",
      "description": "聚合方式",
      "type": "string",
      "required": false,
      "enum": ["hour", "day", "month"],
      "default": "hour"
    }
  }
}
```

#### 2.2.3 请求体参数 (bodyParameters)

```json
{
  "bodyParameters": {
    "requestBody": {
      "name": "requestBody",
      "description": "请求体",
      "type": "object",
      "required": true,
      "schema": {
        "type": "object",
        "properties": {
          "plantId": {
            "type": "string",
            "description": "电站ID"
          },
          "timeRange": {
            "type": "object",
            "description": "时间范围",
            "properties": {
              "startTime": {"type": "string"},
              "endTime": {"type": "string"}
            }
          }
        }
      }
    }
  }
}
```

### 2.3 示例信息 (examplesJson)

#### 2.3.1 响应示例

```json
{
  "examplesJson": {
    "200": {
      "description": "成功",
      "schema": {
        "type": "object",
        "properties": {
          "code": {"type": "integer"},
          "message": {"type": "string"},
          "data": {"type": "array"}
        }
      },
      "examples": {
        "application/json": {
          "code": 200,
          "message": "success",
          "data": [
            {
              "timestamp": "2024-01-01 10:00:00",
              "power": 100.5,
              "energy": 100.5,
              "unit": "kW"
            }
          ]
        }
      }
    },
    "400": {
      "description": "参数错误",
      "examples": {
        "application/json": {
          "code": 400,
          "message": "参数错误",
          "error": "plantId不能为空"
        }
      }
    },
    "500": {
      "description": "服务器错误",
      "examples": {
        "application/json": {
          "code": 500,
          "message": "服务器内部错误"
        }
      }
    }
  }
}
```

## 3. 补充工具使用

### 3.1 获取需要补充的API文档

```bash
curl -X GET "http://localhost:8081/api/document/enhancement/needs-enhancement"
```

### 3.2 验证API文档完整性

```bash
curl -X GET "http://localhost:8081/api/document/enhancement/validate/{operationId}"
```

### 3.3 生成API文档模板

```bash
curl -X POST "http://localhost:8081/api/document/enhancement/generate-template" \
  -H "Content-Type: application/json" \
  -d '{
    "operationId": "getWeatherData",
    "path": "/api/solar/plants/{plantId}/weather",
    "method": "GET"
  }'
```

### 3.4 补充单个API文档

```bash
curl -X POST "http://localhost:8081/api/document/enhancement/enhance/{operationId}" \
  -H "Content-Type: application/json" \
  -d '{
    "summary": "获取天气数据",
    "description": "获取电站所在地的天气数据",
    "businessTerms": "天气,温度,湿度,风速",
    "fieldsJson": {...},
    "examplesJson": {...}
  }'
```

## 4. 光伏行业特定字段

### 4.1 常用参数

| 参数名 | 类型 | 说明 | 示例值 |
|--------|------|------|--------|
| plantId | string | 电站ID | "plant001" |
| startTime | string | 开始时间 | "2024-01-01 00:00:00" |
| endTime | string | 结束时间 | "2024-01-31 23:59:59" |
| aggregation | string | 聚合方式 | "hour", "day", "month" |
| efficiencyType | string | 效率类型 | "PR", "CUF" |
| alertLevel | string | 告警级别 | "info", "warning", "error" |
| alertStatus | string | 告警状态 | "active", "resolved" |

### 4.2 常用业务术语

#### 4.2.1 数据相关
- 发电量,功率,能量,效率,PR值,CUF值
- 实时数据,历史数据,统计数据,汇总数据
- 时间序列,趋势分析,对比分析

#### 4.2.2 设备相关
- 电站,设备,逆变器,组件,传感器
- 设备状态,设备参数,设备配置
- 故障,告警,异常,监控

#### 4.2.3 环境相关
- 天气,温度,湿度,风速,辐照度
- 环境数据,气象数据,影响分析

## 5. 最佳实践

### 5.1 摘要编写

- **简洁明了**：用一句话概括API功能
- **包含关键信息**：体现API的主要用途
- **避免技术术语**：使用业务语言描述

**好的示例**：
- "获取发电量数据"
- "查询设备告警信息"
- "分析电站效率趋势"

**不好的示例**：
- "API接口"
- "数据查询"
- "获取信息"

### 5.2 描述编写

- **功能说明**：详细描述API的功能
- **参数说明**：说明主要参数的作用
- **返回值说明**：说明返回数据的格式
- **使用场景**：说明适用的业务场景

**示例**：
```
获取指定电站的发电量数据，支持时间范围查询和聚合分析。
支持按小时、日、月进行数据聚合，返回时间序列数据。
适用于发电量监控、趋势分析和报表生成等场景。
```

### 5.3 业务术语提取

- **从摘要和描述中提取**：自动识别关键词
- **从路径中提取**：分析URL路径中的业务概念
- **从标签中提取**：使用Swagger标签作为业务分类
- **手动补充**：根据业务理解添加相关术语

### 5.4 字段信息补充

- **参数说明**：详细描述每个参数的作用
- **数据类型**：明确参数的数据类型
- **是否必填**：标注参数是否必须
- **示例值**：提供典型的参数值
- **取值范围**：对于枚举类型，列出所有可能的值

### 5.5 示例信息补充

- **成功响应**：提供完整的成功响应示例
- **错误响应**：提供常见的错误响应示例
- **数据格式**：确保示例数据格式正确
- **业务场景**：示例数据要符合实际业务场景

## 6. 验证和测试

### 6.1 完整性检查

使用验证接口检查API文档的完整性：

```bash
curl -X GET "http://localhost:8081/api/document/enhancement/validate/getPowerData"
```

### 6.2 搜索测试

测试API文档是否能被正确检索：

```bash
curl -X POST "http://localhost:8081/api/document/search-hybrid" \
  -H "Content-Type: application/json" \
  -d '{
    "query": "获取发电量数据",
    "limit": 5
  }'
```

### 6.3 强约束选择测试

测试AI是否能正确选择API：

```bash
curl -X POST "http://localhost:8081/api/document/test-constrained-selection" \
  -H "Content-Type: application/json" \
  -d '{
    "userQuestion": "显示最近一周的发电量趋势",
    "historyContext": "用户之前询问了电站信息",
    "intent": {
      "primaryIntent": "趋势分析",
      "entities": {
        "plantId": "plant001",
        "timeRange": "week"
      }
    }
  }'
```

## 7. 常见问题

### 7.1 导入失败

**问题**：Swagger文档导入失败
**解决**：
1. 检查Swagger文档格式是否正确
2. 确保包含必要的字段（paths, info等）
3. 检查operationId是否唯一

### 7.2 向量化失败

**问题**：API文档无法生成向量
**解决**：
1. 确保有足够的文本内容（摘要、描述等）
2. 检查业务术语是否包含关键词
3. 验证AI模型是否正常工作

### 7.3 检索不准确

**问题**：API检索结果不准确
**解决**：
1. 补充更详细的描述信息
2. 添加更多相关的业务术语
3. 优化字段信息和示例信息

### 7.4 强约束选择失败

**问题**：AI无法正确选择API
**解决**：
1. 确保API文档信息完整
2. 检查候选API列表是否包含目标API
3. 优化API描述和业务术语

## 8. 总结

通过以上步骤，您可以：

1. **自动导入**：从Swagger文档自动导入API基本信息
2. **智能补充**：使用工具生成API文档模板
3. **手动完善**：根据业务需求补充详细信息
4. **验证测试**：确保API文档的完整性和准确性

完善的API文档将大大提高AI的检索准确性和选择精度，为用户提供更好的智能分析体验。
