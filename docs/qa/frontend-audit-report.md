# Cucumber Agent Runner Web Frontend QA 审查报告

**审查人**: James Bach (QA 总监)
**审查日期**: 2026-04-11
**审查范围**: Web 前端功能完整性与前后端集成

---

## Blocker (阻塞发布)

### BLOCK-001: Scenario 索引与后端不匹配导致执行错误的 Scenario

**位置**: `app.js:95-110`

**描述**:
前端使用数组索引 (`selectedScenario`) 来标识选中的 scenario，但后端 `/api/run/stream` 接口使用 `line` 参数来定位 scenario。当用户点击选择 scenario 时，前端记录的是索引值（如 0, 1, 2...），然后直接使用 `scenario.line` 发送请求。这看起来没问题，但实际上存在一个严重的逻辑缺陷：

当用户切换 feature 后再切回原 feature，或者刷新页面后，`selectedScenario` 索引可能失效。更关键的是，如果同一个 feature 文件中有多个 scenario 位于同一行（虽然罕见但在复杂场景下可能发生），或者用户在 feature 内容被更新后使用旧的前端缓存，就会执行错误的测试。

**复现步骤**:
1. 加载一个包含 3 个 scenarios 的 feature
2. 选择第 2 个 scenario (index=1)
3. 切换到另一个 feature
4. 切回原 feature
5. 点击 Run
6. 实际执行的是第 2 个 scenario，但 UI 高亮的可能不是同一个（取决于重新渲染逻辑）

**预期行为**: 应该使用 scenario 的唯一标识（如 line + name 组合）来选择和执行 scenario

**实际行为**: 仅使用数组索引，在状态变化场景下可能执行错误的测试

---

## Critical (严重问题)

### CRIT-001: 网络错误后 Feature 列表永久空白

**位置**: `app.js:14-23`

**描述**:
当 `/api/features` 请求失败时，前端会在 `#feature-list` 中显示错误消息。但如果这是一个临时网络故障，用户没有任何方式重试加载 features。整个应用功能完全不可用。

**复现步骤**:
1. 在服务器未启动时打开页面
2. 看到 "Failed to load features"
3. 启动服务器
4. 刷新浏览器（用户需要知道手动刷新）
5. 问题解决

**预期行为**: 应该提供重试按钮或自动重连机制

**实际行为**: 用户必须手动刷新页面才能恢复

---

### CRIT-002: SSE 连接断开后 UI 状态不一致

**位置**: `app.js:141-146`

**描述**:
当 EventSource 触发 `onerror` 时，前端关闭连接并恢复按钮状态。但如果错误发生在测试执行过程中（比如服务器崩溃），此时部分步骤结果已经显示，用户无法区分是测试失败还是连接问题。更重要的是，后端的 `running` 标志可能仍然是 `true`，导致用户无法重新运行测试。

**复现步骤**:
1. 开始运行一个测试
2. 在测试进行中强制关闭服务器
3. 看到 "Connection lost" 错误
4. 服务器重启后尝试再次运行
5. 收到 "A test is already running" 错误

**预期行为**: 前端应该检测到连接断开，提供明确的"重试"或"重置"选项，并考虑调用清理 API（如果存在）

**实际行为**: 用户陷入无法继续测试的状态，可能需要刷新整个页面

---

### CRIT-003: 没有处理 409 Conflict (测试已在运行)

**位置**: `app.js:110-146`

**描述**:
后端在已经有测试运行时返回 409 状态码和错误消息，但前端的 EventSource 构造函数在收到非 200 响应时的行为取决于浏览器。大多数情况下 EventSource 会立即触发 `onerror`，显示 "Connection lost"，而不是显示实际的错误消息 "A test is already running"。用户无法得知真正的原因。

**复现步骤**:
1. 开始运行一个长时间测试
2. 在另一个浏览器标签页打开同一应用
3. 尝试运行另一个测试
4. 看到的是 "Connection lost" 而非 "A test is already running"

**预期行为**: 应该先检查是否有测试正在运行（通过轮询或专门的状态 API），或者正确解析 SSE 错误流

**实际行为**: 显示误导性的连接错误消息

---

## Major (重要问题)

### MAJ-001: HTML/JS 对 Scenario 属性的访问假设了 tags 总是数组

**位置**: `app.js:68`, `ScenarioDto.java:129`

**描述**:
前端 HTML 模板中直接调用 `s.tags.map(...)`，但在 `FeatureService.java:129` 中，tags 总是被设置为 `List.of()`（空列表）。虽然这不会导致错误，但如果后端修改为返回 `null`（当没有 tags 时），前端会崩溃。

**复现步骤**:
目前无法复现，但这是一个潜在的风险点

**预期行为**: 前端应该使用可选链 `s.tags?.map(...)` 或空数组合并 `s.tags || []`

**实际行为**: 假设 tags 总是数组，无防护

---

### MAJ-002: Run 按钮在 scenario detail 重新渲染时可能失去焦点

**位置**: `app.js:57-84`

**描述**:
每次点击 scenario 或 feature 都会完全重建 `#scenario-detail` 的 innerHTML。这意味着如果用户在按钮上使用键盘导航，焦点会丢失。对于无障碍访问（accessibility）这是不好的实践。

**复现步骤**:
1. 使用键盘 Tab 键导航到 Run 按钮
2. 按 Enter 键执行测试
3. 某些情况下焦点可能不可预测

**预期行为**: 应该使用差异更新或保持焦点管理

**实际行为**: 完全重建 DOM，焦点管理不当

---

### MAJ-003: Scenario 详情显示缺少 steps 信息

**位置**: `index.html:70-73`, `ScenarioDto.java`

**描述**:
HTML 中有 `.steps` 和 `.step` 相关的 CSS 样式定义（index.html:32-35），但在 `renderScenarioDetail` 函数中完全没有使用。`ScenarioDto` 只包含 name, line, keyword, tags，不包含步骤列表。这意味着用户在选择 scenario 时看不到具体的步骤内容，只能看到 scenario 名称。

**复现步骤**:
1. 选择任意 feature
2. 查看 scenario detail 面板
3. 只能看到 scenario 名称和行号，看不到具体的 Given/When/Then 步骤

**预期行为**: 应该显示 scenario 的详细步骤列表

**实际行为**: 步骤信息完全不可见

---

### MAJ-004: 没有 Loading 状态指示

**位置**: `app.js:14-35`

**描述**:
加载 features 和 agents 时没有 loading 状态。用户看到空白列表直到数据加载完成，在网络慢的情况下体验很差。

**复现步骤**:
1. 在网络较慢的环境下打开应用
2. 左侧面板显示空白
3. 用户不知道应用是在加载还是出错了

**预期行为**: 应该显示 skeleton 或 loading spinner

**实际行为**: 无任何加载指示

---

### MAJ-005: Run 按钮状态与实际可运行性不同步

**位置**: `app.js:77-78`

**描述**:
Run 按钮的 disabled 状态只在 `renderScenarioDetail` 时更新。如果用户通过其他方式（如直接代码操作）改变了 `selectedScenario`，按钮状态不会同步更新。

**复现步骤**:
这个问题在正常使用中不易复现，但代码结构上存在状态不同步的风险

**预期行为**: 按钮状态应该由响应式数据驱动，而非手动管理

**实际行为**: 手动管理状态，容易出错

---

## Minor (次要问题)

### MIN-001: Agent 列表加载失败静默忽略

**位置**: `app.js:32-34`

**描述**:
Agent 列表加载失败时被静默忽略（注释说 "ignore"），用户不知道 agents 功能可能不可用。

**预期行为**: 至少应该在控制台记录错误或显示占位符

**实际行为**: 完全静默失败

---

### MIN-002: 硬编码的 API 前缀

**位置**: `app.js:1`

**描述**:
API 前缀被硬编码为空字符串 `const API = ''`。如果后端部署在不同路径或端口，需要修改代码。

**预期行为**: 应该从配置或环境变量读取

**实际行为**: 硬编码空值

---

### MIN-003: 缺少 Feature 内容详情显示

**位置**: `app.js`, `index.html`

**描述**:
后端提供了 `/api/features/{name}` 接口返回 Feature 的 Gherkin 内容，但前端完全没有调用它。用户无法查看完整的 Feature 文件内容。

**复现步骤**:
1. 选择任意 feature
2. 无法查看该 feature 的完整 Gherkin 源代码

**预期行为**: 应该有一个查看 Feature 详情的按钮或面板

**实际行为**: API 未被使用

---

### MIN-004: 没有 Scenario 执行历史或结果持久化

**位置**: 整体架构

**描述**:
每次运行结果都会覆盖上一次的结果，无法查看历史执行记录或进行结果对比。

**预期行为**: 应该保留执行历史，支持查看之前的运行结果

**实际行为**: 结果完全临时，无历史

---

### MIN-005: 结果面板中的 duration 单位不一致

**位置**: `app.js:124`, `app.js:157`

**描述**:
SCENARIO_END 事件显示 `${data.duration}ms`，但 STEP 结果也显示 `${data.duration}ms`。如果 scenario 级别的 duration 是所有步骤的总和，应该明确区分。

**预期行为**: 考虑使用更友好的时间格式（如 "1.2s"）或明确标注单位

**实际行为**: 所有时间都显示毫秒，可能不够直观

---

### MIN-006: 错误消息的 HTML 转义不完整

**位置**: `app.js:130`

**描述**:
虽然使用了 `escapeHtml()`，但错误消息可能包含多行文本或特殊格式，当前的 `white-space: pre-wrap` 处理可能不够理想。

**预期行为**: 考虑更丰富的错误消息格式化（如堆栈跟踪的可折叠显示）

**实际行为**: 简单的 pre-wrap 显示

---

### MIN-007: 没有空状态提示的细节

**位置**: `index.html:78`

**描述**:
空状态消息 "Click Run to execute the selected scenario" 假设用户已经选择了 scenario，但如果用户没有选择任何 scenario，消息仍然显示同样内容。

**预期行为**: 应该有不同的空状态消息（未选择 vs 已选择未运行）

**实际行为**: 单一空状态消息

---

## 总结

**问题统计**:
- Blocker: 1
- Critical: 3
- Major: 5
- Minor: 7

**优先修复建议**:
1. **立即修复**: BLOCK-001（scenario 选择逻辑）、CRIT-001（网络错误恢复）
2. **高优先级**: CRIT-002/003（SSE 错误处理）
3. **中优先级**: MAJ-003（显示 scenario 步骤）、MAJ-004（loading 状态）
4. **低优先级**: Minor 类问题可以在后续迭代中改进

**整体评估**:
当前实现基本功能可用，但缺乏健壮的错误处理和边界情况处理。建议在正式发布前至少解决所有 Blocker 和 Critical 问题，并考虑添加更全面的用户反馈机制。
