# StepDefs 扩展计划

> 基于 QA 审查分析，为所有 Agent 提出的测试场景和步骤定义补充建议。

---

## 实施优先级

| Phase | Agent | 新增 StepDefs | 说明 |
|-------|-------|--------------|------|
| **P0** | 通用工具 | 25 | 变量、等待、JSON 断言、文件操作（全新） |
| **P0** | Redis | 14 | String/Hash/TTL 操作（全新） |
| **P0** | Kubernetes | 20 | Namespace/Pod/Service 管理（全新） |
| **P0** | Selenium | 11 | 表单填写、弹窗、iframe、下拉、窗口切换 |
| **P0** | WebRequest | 12 | Bearer 认证、JSON Path 断言、响应头、文件上传 |
| **P0** | gRPC | 12 | RPC 调用、错误处理、超时、流式调用 |
| **P1** | MongoDB | 12 | 更新、聚合、索引、排序 |
| **P1** | MySQL | 8 | 事务、参数化查询、批量操作 |
| **P1** | Appium | 15 | 点击输入、滑动、多元素、手势 |
| **P1** | Kafka | 10 | 消费者组、JSON 消息、批量消费 |

**合计：约 139 个新步骤定义，涵盖 10 个 Agent/工具类**

---

## 1. 通用工具步骤（CommonSteps — 全新）

### P0

**Scenario: 变量存储和引用**
```gherkin
When I store "user-123" as variable "userId"
And api send a GET request to "https://api.example.com/users/${userId}"
```

**Scenario: 等待和延时**
```gherkin
And I wait 3 seconds
And I wait up to 30 seconds for element located by id "loading" to be displayed
```

**Scenario: JSON 断言**
```gherkin
Given json string is:
  """
  {"name": "John", "age": 30}
  """
Then JSON path "$.name" should be "John"
And JSON path "$.age" should be greater than 25
```

### P1

**Scenario: 文件操作**
```gherkin
When I create file "test-output.json" with content:
  """
  {"status": "success"}
  """
Then file "test-output.json" should exist
And file "test-output.json" should contain text "success"
```

**Scenario: 随机数据生成**
```gherkin
When I generate random email and store as variable "userEmail"
When I generate random uuid and store as variable "requestId"
```

**Scenario: 时间操作**
```gherkin
When I get current timestamp and store as variable "now"
And I add 1 day to variable "now" and store as "tomorrow"
```

### 需要新增的步骤定义
- `When("I store {string} as variable {string}")`
- `When("I store response JSON path {string} as variable {string}")`
- `When("I wait {int} seconds")`
- `When("I wait up to {int} seconds for {string} to be {string}")`
- `Given("json string is:")`
- `Then("JSON path {string} should be {string}")`
- `Then("JSON path {string} should be greater than {int}")`
- `When("I create file {string} with content:")`
- `Then("file {string} should exist")`
- `When("I generate random email and store as variable {string}")`
- `When("I generate random uuid and store as variable {string}")`
- `When("I get current timestamp and store as variable {string}")`
- `When("I add {int} days to variable {string} and store as {string}")`

---

## 2. Selenium — 补充步骤

### P0

**Scenario: 表单填写与提交**
```gherkin
When browser enters "test@example.com" into input field located by id "email"
And browser clicks element located by id "submit-btn"
```

**Scenario: JavaScript 弹窗处理**
```gherkin
Then browser should see alert containing text "Are you sure?"
When browser accepts the alert
```

**Scenario: iframe 切换**
```gherkin
When browser switches to iframe located by id "content-frame"
And browser switches to default content
```

### P1

**Scenario: 下拉选择**
```gherkin
When browser selects "United States" from dropdown located by id "country"
```

**Scenario: 多窗口/标签页处理**
```gherkin
And browser switches to new window
And browser switches to original window
```

**Scenario: Cookie 操作**
```gherkin
Then browser should have cookie named "session_token"
```

### 需要新增的步骤定义
- `enters {string} into input field located by {locator}`
- `clicks element located by {locator}`
- `clears input field located by {locator}`
- `should see alert containing text {string}` / `accepts the alert` / `dismisses the alert`
- `switches to iframe located by {locator}` / `switches to default content`
- `selects {string} from dropdown located by {locator}`
- `switches to new window` / `switches to original window`
- `hovers over element located by {locator}`
- `scrolls to element located by {locator}`
- `uploads file {string} to input located by {locator}`

---

## 3. WebRequest — 补充步骤

### P0

**Scenario: Bearer Token 认证**
```gherkin
Given api sets the authorization header to Bearer "eyJhbGci..."
```

**Scenario: JSON Path 断言**
```gherkin
Then api response JSON path "$.name" should be "John Doe"
And api response JSON path "$.address.city" should be "New York"
```

**Scenario: 响应头验证**
```gherkin
Then api response header "Content-Type" should contain "application/json"
```

### 需要新增的步骤定义
- `sets the authorization header to Bearer {string}`
- `sets the basic auth with username {string} and password {string}`
- `response JSON path {string} should be {string}` / `should be {int}`
- `response header {string} should be {string}` / `should contain {string}`
- `sets multipart file {string} with field name {string}`
- `response time should be less than {int} milliseconds`

---

## 4. Redis（全新 RedisSteps）

### P0

**Scenario: String 操作**
```gherkin
Given redis has connected to Redis
When redis sets key "user:1001" to value "John Doe"
Then redis key "user:1001" should have value "John Doe"
And redis key "user:1001" should exist
```

**Scenario: TTL 过期**
```gherkin
When redis sets key "temp:session" to value "abc" with TTL of 2 seconds
Then redis key "temp:session" should have TTL greater than 0
```

**Scenario: Hash 操作**
```gherkin
When redis sets hash "user:1001:profile" with field "name" to "John"
Then redis hash "user:1001:profile" field "name" should be "John"
And redis hash "user:1001:profile" should have 2 fields
```

**Scenario: Key 删除**
```gherkin
When redis deletes key "delete:me"
Then redis key "delete:me" should not exist
```

### 需要新增的步骤定义
- `has connected to Redis`
- `sets key {string} to value {string}`
- `key {string} should have value {string}`
- `key {string} should exist` / `should not exist`
- `sets key {string} to value {string} with TTL of {int} seconds`
- `key {string} should have TTL greater than {int}`
- `sets hash {string} with field {string} to {string}`
- `hash {string} field {string} should be {string}`
- `hash {string} should have {int} fields`
- `deletes key {string}` / `deletes hash {string} field {string}`

---

## 5. Kafka — 补充步骤

### P0

**Scenario: 消费者组验证**
```gherkin
Given kafka has subscribed to topic "test-topic"
When kafka sends message "hello" to topic "test-topic"
Then kafka should receive at least 1 messages
```

**Scenario: JSON 消息**
```gherkin
Then kafka received message should be valid JSON
And kafka received message JSON path "$.userId" should be "123"
```

### 需要新增的步骤定义
- `has subscribed to topic {string}`
- `sends message {string} to topic {string}`
- `waits for message`
- `should receive at least {int} messages`
- `received message should be valid JSON`
- `received message JSON path {string} should be {string}`

---

## 6. MySQL — 补充步骤

### P0

**Scenario: 事务操作**
```gherkin
When mysql begins transaction
And mysql rolls back transaction
Then mysql query should return 0 rows
```

**Scenario: 参数化查询**
```gherkin
When mysql executes query "SELECT * FROM users WHERE name = ?" with parameters "John"
```

### 需要新增的步骤定义
- `begins transaction` / `commits transaction` / `rolls back transaction`
- `executes query {string} with parameters {string}`
- `executes batch insert:` (DataTable)
- `query result column {string} should be null`

---

## 7. MongoDB — 补充步骤

### P0

**Scenario: 更新文档**
```gherkin
When mongo updates document in collection "users" in database "test" matching '{"name": "John"}' with '{"$set": {"age": 31}}'
```

**Scenario: 聚合查询**
```gherkin
When mongo performs aggregation on collection "orders" in database "test" with pipeline:
  """
  [{"$group": {"_id": "$status", "count": {"$sum": 1}}}]
  """
```

### 需要新增的步骤定义
- `updates document in collection {string} in database {string} matching {string} with {string}`
- `performs aggregation on collection {string} in database {string} with pipeline:`
- `pushes value {string} to array {string} in collection {string} in database {string} matching {string}`
- `replaces document in collection {string} in database {string} matching {string} with {string}`

---

## 8. gRPC — 补充步骤

### P0

**Scenario: RPC 调用**
```gherkin
When grpc calls method "SayHello" on service "helloworld.Greeter" with request '{"name": "World"}'
Then grpc response should have field "message" with value "Hello World"
```

**Scenario: 错误处理**
```gherkin
Then grpc should receive error with status NOT_FOUND
And grpc error message should contain "User not found"
```

**Scenario: 超时处理**
```gherkin
When grpc calls method "SlowMethod" on service "test.Service" with request '{}' and timeout of 2 seconds
Then grpc should receive error with status DEADLINE_EXCEEDED
```

### 需要新增的步骤定义
- `calls method {string} on service {string} with request {string}`
- `response should have field {string} with value {string}`
- `should receive error with status {string}`
- `error message should contain {string}`
- `calls method {string} on service {string} with request {string} and timeout of {int} seconds`

---

## 9. Appium — 补充步骤

### P0

**Scenario: 点击和输入**
```gherkin
When mobile taps element located by id "emailField"
And mobile enters text "user@example.com" into element located by id "emailField"
```

**Scenario: 滑动操作**
```gherkin
When mobile scrolls down to find element located by id "targetElement"
```

### 需要新增的步骤定义
- `taps element located by {locator}`
- `enters text {string} into element located by {locator}`
- `clears text in element located by {locator}`
- `scrolls down` / `scrolls up`
- `scrolls down to find element located by {locator}`
- `waits up to {int} seconds for element located by {locator} to be displayed`
- `taps element at index {int} from elements located by {locator}`
- `long presses element located by {locator} for {int} seconds`
- `hides keyboard`

---

## 10. Kubernetes（全新 K8sSteps）

### P0

**Scenario: Namespace 管理**
```gherkin
Given k8s has connected to cluster
When k8s creates namespace "test-namespace"
Then k8s namespace "test-namespace" should exist
And k8s namespace "test-namespace" should be in "active" status
```

**Scenario: Pod 部署**
```gherkin
When k8s creates pod "nginx-pod" in namespace "test-ns" from image "nginx:latest"
Then k8s pod "nginx-pod" in namespace "test-ns" should be in "running" status within 60 seconds
```

**Scenario: Pod 日志**
```gherkin
When k8s gets logs from pod "app-pod" in namespace "default"
Then k8s pod logs should contain "Application started"
```

### 需要新增的步骤定义
- `has connected to cluster`
- `creates namespace {string}` / `deletes namespace {string}`
- `namespace {string} should exist` / `should not exist`
- `namespace {string} should be in {string} status`
- `creates pod {string} in namespace {string} from image {string}`
- `pod {string} in namespace {string} should be in {string} status within {int} seconds`
- `gets logs from pod {string} in namespace {string}`
- `pod logs should contain {string}`
- `deletes pod {string} in namespace {string}`
- `creates service {string} of type {string} in namespace {string} exposing port {int}`
- `scales deployment {string} to {int} replicas`

---

## 实施建议

### Phase 1: P0（高优先级）
1. CommonSteps（变量、等待、JSON）— 所有场景的基础
2. RedisSteps（全新）— Agent 已有，补齐 StepDefs
3. K8sSteps（全新）— Agent 已有，补齐 StepDefs
4. SeleniumSteps 增强 — 表单/弹窗/iframe
5. WebRequestSteps 增强 — 认证/JSON Path/响应头
6. GrpcSteps 增强 — RPC 调用/错误/超时

### Phase 2: P1（中优先级）
7. MongoSteps 增强 — 更新/聚合/索引
8. MySqlSteps 增强 — 事务/参数化
9. AppiumSteps 增强 — 点击/滑动/手势
10. KafkaSteps 增强 — 消费者组/JSON 消息
