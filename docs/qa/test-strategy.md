# Cucumber BDD 测试框架 - 测试策略文档

**QA 负责人**: James Bach 思维模型
**文档版本**: 1.0
**更新日期**: 2026-04-12

---

## 1. 执行摘要

本文档定义了 Cucumber BDD 测试框架项目的质量保障策略。该框架是一个基于 Cucumber + TestNG + Guice DI 的测试基础设施，支持多种 Agent（Redis、MySQL、MongoDB、Kafka、Selenium、Appium、gRPC 等）用于端到端测试。

**核心原则**：
- **自测优先**：框架自身的单元测试必须覆盖核心逻辑
- **渐进式**：从 P0 核心组件开始，逐步扩展到 P1/P2
- **可测试性**：所有核心组件必须支持依赖注入，便于 mock
- **边界保护**：Web UI 端点必须验证输入，防止路径遍历和注入攻击

---

## 2. 自测范围（按优先级排序）

### P0 - 核心框架层（必须实现）

#### 2.1 ScenarioContext - 变量替换引擎
**风险分析**：
- `processString()` 是核心功能，所有 StepDefs 依赖它进行变量/属性替换
- 空指针风险：`@variable` 不存在时抛 NPE
- 边界条件：空字符串、null 输入、特殊字符

**测试范围**：
- `processString(String input)`
  - 正常路径：`@existingVar` → 返回变量值
  - 正常路径：`$existingProp` → 返回属性值
  - 正常路径：`plainText` → 原样返回
  - 异常路径：`@nonExistingVar` → 抛出异常或返回 null
  - 异常路径：`$nonExistingProp` → 返回 null
  - 边界条件：空字符串 `""` → 原样返回
  - 边界条件：null 输入 → 抛出异常
  - 边界条件：单字符输入 `"@"` 或 `"$"` → 异常

- `setContext(String key, Object value)` / `getContext(String key)`
  - 正常路径：设置后能获取相同值
  - 边界条件：null key → 异常
  - 边界条件：覆盖已存在的 key

- `cleanup()`
  - 正常路径：清理后 map 为空
  - 正常路径：连续调用 cleanup 不抛异常

#### 2.2 BaseStepDefinition - AgentManager 注入
**风险分析**：
- 依赖注入失败会导致所有 StepDefs 无法工作
- Guice 配置错误会在运行时爆发

**测试范围**：
- `@Inject AgentManager agentManager`
  - 正常路径：成功注入非 null 实例
- `@Inject ScenarioContext scenarioContext`
  - 正常路径：成功注入非 null 实例

#### 2.3 RegisteredParameterType - Cucumber 参数类型转换
**风险分析**：
- `locator` 解析失败会导致 Selenium 步骤无法执行
- 正则表达式错误会导致步骤无法匹配

**测试范围**：
- `locator(String locator)`
  - 正常路径：`id:foo` → `By.id("foo")`
  - 正常路径：`css:div.bar` → `By.cssSelector("div.bar")`
  - 正常路径：`xpath://div[@id='foo']` → `By.xpath(...)`
  - 正常路径：`name:username` → `By.name("username")`
  - 异常路径：`invalid:foo` → 抛出 `IllegalArgumentException`
  - 边界条件：空字符串 → 异常
  - 边界条件：无冒号分隔符 → 异常

- `today(String today)` / `browser(String browser)` / `httpMethod(String method)`
  - 正常路径：所有枚举值正确转换
  - 异常路径：非法值抛出异常

---

### P1 - Agent 核心逻辑（重要但非阻塞）

#### 2.4 RedisAgent - 连接池管理
**风险分析**：
- 连接池耗尽导致测试阻塞
- 连接泄漏导致资源耗尽
- 属性配置错误导致连接失败

**测试范围**：
- `setPoolConfig(Properties)`
  - 正常路径：所有配置项正确解析
  - 边界条件：负数/非法值 → 使用默认值
  - 边界条件：缺失配置项 → 使用默认值

- `JedisPooled` 构造
  - 正常路径：成功创建连接池
  - 异常路径：无效 host/port → 抛出异常

- `cleanup()`
  - 正常路径：连接池正确关闭
  - 正常路径：多次 cleanup 不抛异常

#### 2.5 MySqlAgent - 事务管理
**风险分析**：
- 事务未提交/回滚导致数据污染
- 连接泄漏导致连接池耗尽
- HikariCP 配置错误导致性能问题

**测试范围**：
- `beginTransaction()` / `commitTransaction()` / `rollbackTransaction()`
  - 正常路径：事务提交后数据持久化
  - 正常路径：事务回滚后数据回滚
  - 异常路径：重复 beginTransaction → 处理正确
  - 异常路径：无事务时 commit/rollback → 异常或忽略

- `getConnection()`
  - 正常路径：事务期间返回事务连接
  - 正常路径：非事务期间返回连接池连接

- `cleanup()`
  - 正常路径：关闭连接池和事务连接
  - 正常路径：多次 cleanup 不抛异常

#### 2.6 MongoAgent - Filter 解析
**风险分析**：
- JSON 解析失败导致查询失败
- 空过滤器处理不当导致返回错误结果

**测试范围**：
- `parseFilter(String jsonFilter)`
  - 正常路径：有效 JSON → 正确的 Bson 对象
  - 正常路径：`{}` → 空 Document
  - 正常路径：`null` → 空 Document
  - 正常路径：空字符串 `""` → 空 Document
  - 异常路径：非法 JSON → 抛出异常

- `insertOne()` / `findOne()` / `find()` / `deleteOne()` / `updateOne()`
  - 正常路径：CRUD 操作正确执行
  - 异常路径：未连接时操作 → 抛出 `IllegalStateException`

- `cleanup()`
  - 正常路径：MongoClient 正确关闭

---

### P2 - Web UI API 端点（安全关键）

#### 2.7 FeatureService - 路径安全
**风险分析**：
- 路径遍历攻击：`../etc/passwd`
- 任意文件读取
- XSS 注入

**测试范围**：
- `getFeature(Context ctx)`
  - 正常路径：存在文件 → 返回内容
  - 异常路径：不存在文件 → 404
  - 安全路径：`../../etc/passwd` → 403 或 404（需验证）
  - 安全路径：null 字节注入 → 400

- `listFeatures(Context ctx)`
  - 正常路径：返回所有 .feature 文件
  - 边界条件：目录不存在 → 返回空列表

#### 2.8 AllureService - 路径安全
**风险分析**：
- 结果文件目录的路径遍历
- 报告目录的任意文件读取
- 命令注入（Allure CLI 执行）

**测试范围**：
- `getResultFile(Context ctx)`
  - 安全路径：已验证：`..`、`/`、`\`、`\0` 被阻止
  - 安全路径：非 .json 文件被阻止
  - 正常路径：合法文件 → 返回内容

- `serveReport(Context ctx)`
  - 安全路径：路径遍历已被阻止（normalize 检查）
  - 正常路径：index.html 正确返回

- `generateReport(Context ctx)`
  - 正常路径：Allure CLI 存在 → 生成报告
  - 异常路径：Allure CLI 不存在 → 友好提示

---

## 3. example.feature 修复方案

### 3.1 当前状态分析

**文件路径**: `src/main/resources/features/example.feature`

```gherkin
Feature: An example

  @example
  Scenario: The example
    Given an example scenario
    When all step definitions are implemented
    Then the scenario passes
```

### 3.2 StepDef 实现状态

| 步骤 | 状态 | 实现类 |
|------|------|--------|
| `Given an example scenario` | ✅ 已实现 | `ScenarioSteps.anExampleScenario()` |
| `When all step definitions are implemented` | ✅ 已实现 | `ScenarioSteps.allStepDefinitionsAreImplemented()` |
| `Then the scenario passes` | ✅ 已实现 | `ScenarioSteps.theScenarioPasses()` |

### 3.3 修复建议

**当前无需修复**：example.feature 的所有步骤都已在 `ScenarioSteps.java` 中实现。

**改进建议**（可选）：
1. 增加实际断言：`theScenarioPasses()` 当前是空实现，可以添加 `assertTrue(true)`
2. 增加更真实的示例：展示 Agent 调用、ScenarioContext 使用等

---

## 4. CI/CD 配置要求

### 4.1 GitHub Actions Workflow

**文件路径**: `.github/workflows/test.yml`

```yaml
name: Build and Test

on:
  push:
    branches: [ master, main, develop ]
  pull_request:
    branches: [ master, main, develop ]
  workflow_dispatch:

jobs:
  build:
    runs-on: ubuntu-latest

    steps:
    - name: Checkout code
      uses: actions/checkout@v4

    - name: Set up JDK 21
      uses: actions/setup-java@v4
      with:
        java-version: '21'
        distribution: 'temurin'
        cache: maven

    - name: Build with Maven
      run: mvn clean compile -B -V

    # TODO: Add unit tests when implemented
    # - name: Run unit tests
    #   run: mvn test -B -V

    - name: Package
      run: mvn package -DskipTests -B -V

    - name: Upload build artifacts
      uses: actions/upload-artifact@v4
      with:
        name: cucumber-jar
        path: target/*.jar
        retention-days: 7
```

### 4.2 Services 考量

**当前建议**：暂不引入 services，原因如下：

1. **单元测试阶段**：P0 测试（ScenarioContext、BaseStepDefinition、RegisteredParameterType）不依赖外部服务
2. **集成测试阶段**：P1 Agent 测试需要实际数据库连接，建议：
   - 使用 **Testcontainers** 在测试中动态启动容器
   - 或在 CI/CD 中使用 Docker Compose 启动依赖服务

**未来集成测试服务需求**：
- Redis:6 或 Redis:7
- MySQL:8
- MongoDB:6 或 7
- Kafka（如果测试 KafkaAgent）
- Chrome/Firefox（如果测试 SeleniumAgent）

### 4.3 构建步骤

```
compile → test（未来）→ package
```

1. **compile**: 验证代码可编译
2. **test**: 运行单元测试（TestNG）
3. **package**: 生成可执行 JAR

---

## 5. 测试覆盖率目标

| 组件 | 目标覆盖率 | 优先级 |
|------|-----------|--------|
| ScenarioContext | 90%+ | P0 |
| BaseStepDefinition | 80%+ | P0 |
| RegisteredParameterType | 90%+ | P0 |
| AgentManager | 80%+ | P0 |
| RedisAgent | 70%+ | P1 |
| MySqlAgent | 70%+ | P1 |
| MongoAgent | 70%+ | P1 |
| FeatureService | 80%+ | P2 |
| AllureService | 80%+ | P2 |

---

## 6. 风险评估

| 风险 | 影响 | 概率 | 缓解措施 |
|------|------|------|----------|
| ScenarioContext 空指针 | 高 | 中 | 添加 null 检查，编写边界测试 |
| Agent 反射创建失败 | 高 | 低 | 配置验证测试，友好错误提示 |
| Web UI 路径遍历 | 高 | 低 | 已有部分检查，需补充安全测试 |
| 连接池耗尽 | 中 | 中 | 测试连接池配置，添加资源清理 |
| 事务泄漏 | 中 | 低 | 测试事务边界，添加超时机制 |

---

## 7. 下一步行动

1. **立即行动**：实现 P0 测试（ScenarioContext、BaseStepDefinition、RegisteredParameterType）
2. **短期**：添加 GitHub Actions workflow
3. **中期**：实现 P1 Agent 测试（使用 Testcontainers）
4. **长期**：实现 P2 安全测试、集成测试
