# Cucumber Agent Runner - 后续计划

## 1. Web UI 健壮性提升 (P1) ✅ 已完成

- [x] 网络错误重试机制（loadFeatures/loadAgents 失败后显示重试按钮）
- [x] Loading 状态指示（Spinner 动画）
- [x] SSE 连接断开后的状态恢复（后端 running 标志 + 前端 UI 状态）
- [x] 409 冲突正确显示（区分 "测试已在运行" 和 "连接丢失"）
- [x] Scenario 选中状态视觉增强（背景色 + 左侧强调线）

### 1.5 Agent 详情展示 ✅ 已完成

- [x] 后端 AgentDto + listAgents 返回完整配置
- [x] 前端 Agent 点击展示 class、properties

## 2. 扩展测试能力 ✅ 已完成

- [x] MySqlAgent 对应 StepDefs
- [x] SeleniumSteps 增强（截图保存、元素等待断言）
- [x] KafkaAgent StepDefs

## 3. 工程化完善 ✅ 已完成

- [x] 推送到 remote 仓库
- [x] Dockerfile 容器化部署
- [x] Allure 报告集成配置

## 4. 新增 Agent ✅ 已完成

- [x] MongoDB Agent + StepDefs
- [x] gRPC Agent + StepDefs
- [x] Appium Agent + StepDefs

## 5. QA 审查与 StepDefs 扩展 ✅ 已完成

- [x] QA 审查 Web UI（P0+P1 修复）
- [x] Phase 1 (P0) StepDefs：Common, Redis, K8s, Selenium, WebRequest, gRPC
- [x] Phase 2 (P1) StepDefs：Mongo, MySQL, Appium, Kafka
- [x] 所有 Agent 示例 Feature 场景
- [x] README 文档
