# Cucumber Agent Runner

基于 Cucumber BDD 的自动化测试框架，通过 Agent 模式集成多种测试工具，提供统一的 Gherkin 步骤定义和 Web UI 管理界面。

## 特性

- **10+ Agent 集成**：Selenium、WebRequest、Redis、MySQL、MongoDB、Kafka、Kubernetes、gRPC、Appium
- **Web UI**：可视化场景管理、实时执行结果流（SSE）、Allure 报告
- **81+ 步骤定义**：覆盖各 Agent 的常见操作，支持变量引用和 JSON 断言
- **灵活配置**：YAML Profile 管理多环境 Agent 配置，支持敏感信息脱敏

## 快速开始

### 环境要求

- Java 21+
- Maven 3.8+

### 启动

```bash
# 编译
mvn clean compile

# 启动 Web UI（默认端口 7000）
mvn exec:java -Dexec.mainClass=io.github.shinyruo.hellocucumber.Application

# 或指定端口
mvn exec:java -Dexec.mainClass=io.github.shinyruo.hellocucumber.Application -Dserver.port=8080
```

浏览器访问 `http://localhost:7000` 即可使用 Web UI。

### Docker

```bash
docker build -t cucumber-runner .
docker compose up -d
```

## 配置

Agent 配置文件位于 `src/main/resources/profiles/local.yml`：

```yaml
server:
  port: 7000
Agents:
  MySeleniumAgent:
    class: io.github.shinyruo.hellocucumber.agent.selenium.SeleniumAgent
    browser: chrome
    headless: "false"
  MyRedisAgent:
    class: io.github.shinyruo.hellocucumber.agent.RedisAgent
    host: localhost
    port: 6379
  MyMySqlAgent:
    class: io.github.shinyruo.hellocucumber.agent.MySqlAgent
    jdbcUrl: jdbc:mysql://localhost:3306/testdb
    username: root
    password: root
```

## 步骤定义

### 通用工具（CommonSteps）

```gherkin
When I store "value" as variable "key"
When I wait 3 seconds
Given json string is:
  """{"name": "John"}"""
Then JSON path "$.name" should be "John"
```

### Selenium

```gherkin
When MySeleniumAgent has setup a driver for chrome
Then MySeleniumAgent guide to website "https://example.com"
When MySeleniumAgent enters "text" into input field located by id:input
Then MySeleniumAgent clicks element located by id:submit
Then MySeleniumAgent element located by id:result should be displayed
```

### WebRequest

```gherkin
Then MyWebRequestAgent sets the authorization header to Bearer "token"
Then MyWebRequestAgent send a GET request to "https://api.example.com/data"
Then MyWebRequestAgent should receive a response with status code 200
Then MyWebRequestAgent response JSON path "$.name" should be "John"
```

### Redis / MySQL / MongoDB / Kafka / Kubernetes / gRPC / Appium

详见 `src/main/resources/features/` 目录下的 Demo Feature 文件。

## 变量系统

- `@variableName` — 引用场景内存储的变量
- `$propertyName` — 引用配置文件中的属性

```gherkin
When I store "user-123" as variable "userId"
Then api send a GET request to "https://api.example.com/users/@userId"
```

## 项目结构

```
src/main/java/io/github/shinyruo/hellocucumber/
├── agent/              # Agent 实现（Selenium, Redis, MySQL, Kafka, ...）
├── stepdefs/           # Cucumber 步骤定义
│   └── common/         # BaseStepDefinition, ScenarioContext
├── web/                # Web UI（Javalin + SSE）
│   └── dto/            # API 数据传输对象
└── fw/                 # 框架层（Guice 模块, AgentManager）
```

## License

MIT
