# 测试用例清单

**测试框架**: TestNG 7.10.1
**文档版本**: 1.0
**更新日期**: 2026-04-12

---

## 1. P0 - 核心框架层测试

### 1.1 ScenarioContextTest

**包路径**: `io.github.shinyruo.hellocucumber.fw`

**测试方法清单**:

#### processString 正常路径测试
```java
@Test
public void testProcessString_WithExistingVariable_ReturnsValue()
```
- 输入: `@username` (已设置 `username` = "john")
- 预期: 返回 "john"

#### processString 属性替换测试
```java
@Test
public void testProcessString_WithExistingProperty_ReturnsValue()
```
- 输入: `$app.version` (配置中 `app.version` = "1.0.0")
- 预期: 返回 "1.0.0"

#### processString 纯文本测试
```java
@Test
public void testProcessString_WithPlainText_ReturnsInput()
```
- 输入: `"hello world"`
- 预期: 返回 "hello world"

#### processString 变量不存在异常测试
```java
@Test(expectedExceptions = NullPointerException.class)
public void testProcessString_WithNonExistingVariable_ThrowsException()
```
- 输入: `@nonExistingVar`
- 预期: 抛出 NullPointerException

#### processString 属性不存在测试
```java
@Test
public void testProcessString_WithNonExistingProperty_ReturnsNull()
```
- 输入: `$non.existing.prop`
- 预期: 返回 null

#### processString 空字符串测试
```java
@Test
public void testProcessString_WithEmptyString_ReturnsEmpty()
```
- 输入: `""`
- 预期: 返回 ""

#### processString Null 输入测试
```java
@Test(expectedExceptions = Exception.class)
public void testProcessString_WithNull_ThrowsException()
```
- 输入: `null`
- 预期: 抛出异常

#### processString 单字符测试
```java
@Test(expectedExceptions = Exception.class)
public void testProcessString_WithSingleAt_ThrowsException()
```
- 输入: `"@"`
- 预期: 抛出异常 (StringIndexOutOfBoundsException)

#### setContext/getContext 测试
```java
@Test
public void testSetAndGetContext_WorksCorrectly()
```
- 操作: `setContext("key", "value")` → `getContext("key")`
- 预期: 返回 "value"

#### setContext 覆盖测试
```java
@Test
public void testSetContext_OverwritesExistingKey()
```
- 操作: `setContext("key", "value1")` → `setContext("key", "value2")`
- 预期: `getContext("key")` 返回 "value2"

#### cleanup 测试
```java
@Test
public void testCleanup_ClearsAllContext()
```
- 操作: `setContext("key", "value")` → `cleanup()` → `getContext("key")`
- 预期: 返回 null

#### cleanup 多次调用测试
```java
@Test
public void testCleanup_CalledMultipleTimes_NoException()
```
- 操作: `cleanup()` → `cleanup()` → `cleanup()`
- 预期: 不抛出异常

---

### 1.2 BaseStepDefinitionTest

**包路径**: `io.github.shinyruo.hellocucumber.stepdefs.common`

**测试方法清单**:

#### AgentManager 注入测试
```java
@Test
public void testAgentManager_Injection_Success()
```
- 操作: 创建 BaseStepDefinition 实例（通过 Guice）
- 预期: `agentManager` 不为 null

#### ScenarioContext 注入测试
```java
@Test
public void testScenarioContext_Injection_Success()
```
- 操作: 创建 BaseStepDefinition 实例（通过 Guice）
- 预期: `scenarioContext` 不为 null

---

### 1.3 RegisteredParameterTypeTest

**包路径**: `io.github.shinyruo.hellocucumber.stepdefs`

**测试方法清单**:

#### locator - ID 测试
```java
@Test
public void testLocator_IdSelector_ReturnsById()
```
- 输入: `"id:username"`
- 预期: `By.id("username")`

#### locator - CSS 测试
```java
@Test
public void testLocator_CssSelector_ReturnsByCss()
```
- 输入: `"css:div.container"`
- 预期: `By.cssSelector("div.container")`

#### locator - XPath 测试
```java
@Test
public void testLocator_XpathSelector_ReturnsByXpath()
```
- 输入: `"xpath://div[@id='main']"`
- 预期: `By.xpath("//div[@id='main']")`

#### locator - Name 测试
```java
@Test
public void testLocator_NameSelector_ReturnsByName()
```
- 输入: `"name:email"`
- 预期: `By.name("email")`

#### locator - 无效策略测试
```java
@Test(expectedExceptions = IllegalArgumentException.class)
public void testLocator_InvalidStrategy_ThrowsException()
```
- 输入: `"invalid:value"`
- 预期: 抛出 IllegalArgumentException

#### locator - 空字符串测试
```java
@Test(expectedExceptions = Exception.class)
public void testLocator_EmptyString_ThrowsException()
```
- 输入: `""`
- 预期: 抛出异常

#### today 参数测试
```java
@Test
public void testToday_ValidDay_ReturnsSame()
```
- 输入: "Monday", "Tuesday", ..., "Sunday"
- 预期: 返回相同值

#### browser 参数测试
```java
@Test
public void testBrowser_ValidBrowser_CreatesDriver()
```
- 输入: "chrome", "edge", "firefox"
- 预期: 返回非 null WebDriver

#### httpMethod 参数测试
```java
@Test
public void testHttpMethod_ValidMethod_ReturnsMethod()
```
- 输入: "GET", "POST", "PUT", "DELETE", etc.
- 预期: 返回对应的 Method 枚举

---

### 1.4 AgentManagerTest

**包路径**: `io.github.shinyruo.hellocucumber.agent`

**测试方法清单**:

#### getOrCreateAgent - 首次创建测试
```java
@Test
public void testGetOrCreateAgent_FirstTime_CreatesInstance()
```
- 操作: `getOrCreateAgent("redisAgent")`
- 预期: 返回非 null Agent 实例

#### getOrCreateAgent - 重复获取测试
```java
@Test
public void testGetOrCreateAgent_SecondTime_ReturnsSameInstance()
```
- 操作: `getOrCreateAgent("redisAgent")` 两次
- 预期: 返回相同实例（验证缓存）

#### getOrCreateAgent - 类不存在测试
```java
@Test
public void testGetOrCreateAgent_InvalidClass_ReturnsNull()
```
- 前置: 配置错误 className
- 操作: `getOrCreateAgent("invalidAgent")`
- 预期: 返回 null 或抛出异常

#### cleanup 测试
```java
@Test
public void testCleanup_ClearsAgentMap()
```
- 操作: `getOrCreateAgent("redisAgent")` → `cleanup()` → `getOrCreateAgent("redisAgent")`
- 预期: 第二次返回新实例

---

## 2. P1 - Agent 核心逻辑测试

### 2.1 RedisAgentTest

**包路径**: `io.github.shinyruo.hellocucumber.agent`

**测试方法清单**:

#### 连接池配置 - 默认值测试
```java
@Test
public void testSetPoolConfig_DefaultValues_Applied()
```
- 输入: 空 Properties
- 预期: maxTotal=8, maxIdle=8, minIdle=0

#### 连接池配置 - 自定义值测试
```java
@Test
public void testSetPoolConfig_CustomValues_Applied()
```
- 输入: maxTotal=20, maxIdle=10, minIdle=5
- 预期: 正确应用自定义值

#### 连接池配置 - 非法值测试
```java
@Test
public void testSetPoolConfig_InvalidValue_FallbackToDefault()
```
- 输入: maxTotal="invalid"
- 预期: 抛出 NumberFormatException 或使用默认值

#### cleanup 测试
```java
@Test
public void testCleanup_ClosesConnectionPool()
```
- 操作: 创建 RedisAgent → cleanup()
- 预期: JedisPooled 被关闭

#### cleanup 多次调用测试
```java
@Test
public void testCleanup_CalledMultipleTimes_NoException()
```
- 操作: `cleanup()` → `cleanup()`
- 预期: 不抛出异常

---

### 2.2 MySqlAgentTest

**包路径**: `io.github.shinyruo.hellocucumber.agent`

**测试方法清单**:

#### 连接测试
```java
@Test
public void testConnect_ValidConfiguration_Success()
```
- 前置: 使用 Testcontainers 启动 MySQL
- 操作: `connect()`
- 预期: dataSource 不为 null

#### 事务 - 提交测试
```java
@Test
public void testTransaction_Commit_PersistsData()
```
- 操作: beginTransaction() → executeUpdate(INSERT) → commitTransaction()
- 预期: 数据持久化

#### 事务 - 回滚测试
```java
@Test
public void testTransaction_Rollback_DiscardsChanges()
```
- 操作: beginTransaction() → executeUpdate(INSERT) → rollbackTransaction()
- 预期: 数据未插入

#### 事务 - 重复 begin 测试
```java
@Test
public void testBeginTransaction_AlreadyInTransaction_ResusesConnection()
```
- 操作: beginTransaction() → beginTransaction()
- 预期: 使用相同连接

#### getConnection - 事务期间测试
```java
@Test
public void testGetConnection_DuringTransaction_ReturnsTransactionConnection()
```
- 操作: beginTransaction() → getConnection()
- 预期: 返回事务连接

#### cleanup 测试
```java
@Test
public void testCleanup_ClosesDataSource()
```
- 操作: connect() → cleanup()
- 预期: dataSource 为 null

---

### 2.3 MongoAgentTest

**包路径**: `io.github.shinyruo.hellocucumber.agent`

**测试方法清单**:

#### parseFilter - 有效 JSON 测试
```java
@Test
public void testParseFilter_ValidJson_ReturnsBson()
```
- 输入: `{"name": "test"}`
- 预期: 返回正确 Bson 对象

#### parseFilter - 空对象测试
```java
@Test
public void testParseFilter_EmptyObject_ReturnsEmptyDocument()
```
- 输入: `"{}"`
- 预期: 返回空 Document

#### parseFilter - null 测试
```java
@Test
public void testParseFilter_Null_ReturnsEmptyDocument()
```
- 输入: `null`
- 预期: 返回空 Document

#### parseFilter - 空字符串测试
```java
@Test
public void testParseFilter_EmptyString_ReturnsEmptyDocument()
```
- 输入: `""`
- 预期: 返回空 Document

#### parseFilter - 非法 JSON 测试
```java
@Test(expectedExceptions = Exception.class)
public void testParseFilter_InvalidJson_ThrowsException()
```
- 输入: `"{invalid"`
- 预期: 抛出异常

#### insertOne - 未连接测试
```java
@Test(expectedExceptions = IllegalStateException.class)
public void testInsertOne_NotConnected_ThrowsException()
```
- 前置: 不调用 connect()
- 操作: insertOne()
- 预期: 抛出 IllegalStateException

#### cleanup 测试
```java
@Test
public void testCleanup_ClosesMongoClient()
```
- 操作: connect() → cleanup()
- 预期: mongoClient 为 null

---

## 3. P2 - Web UI API 端点测试

### 3.1 FeatureServiceTest

**包路径**: `io.github.shinyruo.hellocucumber.web`

**测试方法清单**:

#### listFeatures - 正常测试
```java
@Test
public void testListFeatures_WithFeatures_ReturnsList()
```
- 前置: features 目录存在
- 操作: listFeatures()
- 预期: 返回 FeatureDto 列表

#### listFeatures - 目录不存在测试
```java
@Test
public void testListFeatures_DirectoryNotExists_ReturnsEmpty()
```
- 前置: features 目录不存在
- 操作: listFeatures()
- 预期: 返回空列表

#### getFeature - 文件存在测试
```java
@Test
public void testGetFeature_FileExists_ReturnsContent()
```
- 输入: "example.feature"
- 预期: 返回文件内容

#### getFeature - 文件不存在测试
```java
@Test
public void testGetFeature_FileNotFound_Returns404()
```
- 输入: "nonexist.feature"
- 预期: HTTP 404

#### getFeature - 路径遍历测试
```java
@Test
public void testGetFeature_PathTraversal_Returns403or404()
```
- 输入: `"../../etc/passwd"`
- 预期: HTTP 403 或 404（需要检查当前实现）

---

### 3.2 AllureServiceTest

**包路径**: `io.github.shinyruo.hellocucumber.web`

**测试方法清单**:

#### getResultFile - 正常测试
```java
@Test
public void testGetResultFile_ValidFile_ReturnsContent()
```
- 前置: 创建测试 JSON 文件
- 输入: "test-result.json"
- 预期: 返回文件内容

#### getResultFile - 路径遍历阻止测试
```java
@Test
public void testGetResultFile_PathTraversal_Returns400()
```
- 输入: `"../test.json"`
- 预期: HTTP 400

#### getResultFile - 斜杠阻止测试
```java
@Test
public void testGetResultFile_WithSlash_Returns400()
```
- 输入: `"subdir/test.json"`
- 预期: HTTP 400

#### getResultFile - 非 JSON 阻止测试
```java
@Test
public void testGetResultFile_NonJsonExtension_Returns400()
```
- 输入: `"test.txt"`
- 预期: HTTP 400

#### getResultFile - Null 字节阻止测试
```java
@Test
public void testGetResultFile_NullByte_Returns400()
```
- 输入: `"test\0.json"`
- 预期: HTTP 400

#### serveReport - 路径遍历阻止测试
```java
@Test
public void testServeReport_PathTraversal_Returns403()
```
- 输入: `"../../etc/passwd"`
- 预期: HTTP 403（已实现 normalize 检查）

#### generateReport - Allure 存在测试
```java
@Test
public void testGenerateReport_AllureInstalled_Success()
```
- 前置: 安装 Allure CLI
- 操作: generateReport()
- 预期: 返回成功状态

#### generateReport - Allure 不存在测试
```java
@Test
public void testGenerateReport_AllureNotInstalled_ReturnsInstructions()
```
- 前置: 卸载 Allure CLI
- 操作: generateReport()
- 预期: 返回安装说明

---

## 4. 测试依赖和 Mock 建议

### 4.1 需要添加的测试依赖

在 `pom.xml` 中添加：

```xml
<!-- Testing -->
<dependency>
    <groupId>org.mockito</groupId>
    <artifactId>mockito-core</artifactId>
    <version>5.12.0</version>
    <scope>test</scope>
</dependency>
<dependency>
    <groupId>org.mockito</groupId>
    <artifactId>mockito-testng</artifactId>
    <version>5.12.0</version>
    <scope>test</scope>
</dependency>

<!-- Testcontainers for integration tests -->
<dependency>
    <groupId>org.testcontainers</groupId>
    <artifactId>testcontainers</artifactId>
    <version>1.20.1</version>
    <scope>test</scope>
</dependency>
<dependency>
    <groupId>org.testcontainers</groupId>
    <artifactId>mysql</artifactId>
    <version>1.20.1</version>
    <scope>test</scope>
</dependency>
<dependency>
    <groupId>org.testcontainers</groupId>
    <artifactId>mongodb</artifactId>
    <version>1.20.1</version>
    <scope>test</scope>
</dependency>
```

### 4.2 Mock 策略

| 组件 | Mock 策略 |
|------|----------|
| PropertiesHandler | Mock `getProperties()` 和 `getAgentProperties()` |
| Agent | 使用 Mockito mock Agent 接口 |
| WebDriver | 使用 Selenium WebDriver mocked 实例 |
| Context (Javalin) | 使用 Mockito mock io.javalin.http.Context |

---

## 5. 测试类组织结构

```
src/test/java/io/github/shinyruo/hellocucumber/
├── fw/
│   ├── ScenarioContextTest.java
│   ├── PropertiesHandlerTest.java
│   └── RunCucumberTestTest.java
├── stepdefs/
│   ├── common/
│   │   └── BaseStepDefinitionTest.java
│   └── RegisteredParameterTypeTest.java
├── agent/
│   ├── AgentManagerTest.java
│   ├── RedisAgentTest.java
│   ├── MySqlAgentTest.java
│   └── MongoAgentTest.java
└── web/
    ├── FeatureServiceTest.java
    ├── AllureServiceTest.java
    └── RunServiceTest.java
```

---

## 6. 实施优先级

| 阶段 | 测试类 | 预计工作量 |
|------|--------|----------|
| Phase 1 | ScenarioContextTest, RegisteredParameterTypeTest | 2-3 天 |
| Phase 2 | BaseStepDefinitionTest, AgentManagerTest | 1-2 天 |
| Phase 3 | RedisAgentTest, MongoAgentTest | 2-3 天 |
| Phase 4 | MySqlAgentTest (需要 Testcontainers) | 2-3 天 |
| Phase 5 | FeatureServiceTest, AllureServiceTest | 2 天 |
