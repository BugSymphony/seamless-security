# Seamless Security (无界安枢)

[![许可证](https://img.shields.io/badge/License-Apache_2.0-blue.svg)](https://opensource.org/licenses/Apache-2.0)
[![文档](https://img.shields.io/badge/docs-开发者-blue)](./doc/developer-documentation-center.md)
[![案例](https://img.shields.io/badge/sample-project-blue)](./samples)
[![快速入门](https://img.shields.io/badge/getting-started-blue)](./doc/user-getting-started-guide.md)

Seamless Security (无界安枢) 是面向AI
Agent的全链路安全中枢，为企业级AI应用提供从身份认证到内容防护的一站式安全解决方案。作为AI原生的安全框架，它深度融合了Agent安全需求，确保智能代理在复杂环境中的可信执行。

## 🌟 AI Agent全链路安全能力

- **🔐 Agent 身份与信任体系（Identity）**  
  面向 AI Agent 的身份运行时框架，用于构建可解释、可审计的执行身份体系；且在不破坏现有安全体系的前提下，无缝融入企业现有的认证与授权架构。

- **🔍 数据访问与上下文安全（Access）**  
  面向多数据源的统一访问控制中枢，基于 Agent 身份与任务上下文，实现细粒度、可感知的数据访问与过滤。

- **🛡️ AI 内容安全与风险决策（Guardrail）**  
  对标 OpenAI Guardrails，采用 **红线机制 + 风险累积模型** 的混合决策体系，对模型输入与输出进行持续风险评估与安全约束。

- **🏖️ 受控执行与安全运行时（Sandbox）**  
  提供多类型、可池化的安全执行环境，并通过注解方式声明式注入 Sandbox 资源，保障 Agent 执行行为的隔离与可控。

- **📊 全链路行为审计与合规追踪（Audit）**  
  覆盖身份、数据、内容与执行的全流程审计能力，确保 Agent 的每一次决策与行动均可追溯、可解释。

> **目标：** 让 AI Agent 的智能能力，始终受控于企业可治理、可审计的安全体系之中。

## 🚀 快速开始

### Maven 依赖

```xml

<properties>
    <seamless-security.version>0.0.1-SNAPSHOT</seamless-security.version>
</properties>

<dependencyManagement>
<dependencies>
    <dependency>
        <groupId>com.seamless.security</groupId>
        <artifactId>seamless-security-dependencies</artifactId>
        <version>${seamless-security.version}</version>
        <type>pom</type>
        <scope>import</scope>
    </dependency>
</dependencies>
</dependencyManagement>
```

### 基础配置

```java

@SpringBootApplication
@EnableSeamlessSecurity
public class Application {
	public static void main(String[] args) {
		SpringApplication.run(Application.class, args);
	}
}
```

## 🏗️ AI Agent安全中枢架构

![架构图](./doc/assets/architecture.png)

## 📦 核心模块

Seamless Security 采用 **AI Agent 原生设计理念**，构建了一套可插拔、可扩展、可治理的安全模块体系。  
每个模块既可独立使用，又能在统一安全上下文中协同工作，形成真正的 **AI Agent 全链路安全中枢**。

### 🔐 seamless-security-identity

**AI Agent 身份体系与企业安全集成枢纽**

`seamless-security-identity` 是 Seamless Security 的**信任根**，用于在企业系统中建立可解释、可审计的 AI Agent 执行身份体系。

在 Agent 驱动系统中，系统行为往往不再由用户直接执行，而是通过 Agent、自动化服务或工具链完成。
传统以 User 为中心的身份模型难以表达：

- 谁承担责任（Principal）
- 谁在执行操作（Executor）
- 行为为什么被允许（Delegation）

seamless-security-identity 提供一套 Identity Runtime 机制，
将这些语义引入系统运行时，使 Agent 执行行为始终具备清晰的身份来源与责任归属。
其核心思想是：
> 所有系统执行行为，都必须绑定一个可计算、可审计的执行身份。

**核心能力：**

- ** Agent 执行身份模型 **

  一次执行行为被建模为 DelegatedIdentity：
  ```
  Principal -> Executor -> Resource
  ```
  其中包含：
    - Principal：责任主体（User / Service）
    - Executor：执行体（Agent / Robot / 自动化程序）
    - Effective Authorities：计算后的有效权限
    - Execution Constraints：执行约束

  权限不是简单继承，而是计算结果：
  ```text
  Effective Authorities =Principal 可授权范围 ∩ Executor 可执行能力
  ```
  所有 Agent 行为必须建立在 可验证的委托关系之上。

- ** 运行时身份上下文（InvocationContext）**

  在多 Agent 调用链中，InvocationContext 用于传播执行身份，
  强制采用结构化作用域：
    - 每一次进入执行作用域时创建新的 InvocationFrame
    - 作用域结束时自动退出该 Frame
    - 调用栈始终保持 LIFO（后进先出） 结构

  这意味着：
    - 身份上下文不会泄漏
    - 调用结束后上下文自动恢复
    - 委托关系天然形成 Delegation Chain
    - 审计链始终完整

  这种设计使执行身份成为运行时的一等公民。

- ** 无缝接入企业安全体系 **

  seamless-security-identity 不替代现有 IAM，而是建立在其之上。
  兼容：
    - Spring Security
    - OAuth 2.x
    - RBAC / ABAC
    - 企业 IAM

  使 Agent 执行行为能够自然融入企业统一安全体系。

**价值体现：**
> 让 AI Agent 以标准化、安全、可治理的方式接入企业身份体系，而不是成为体系外的“特权调用者”。

---

### 🔍 seamless-security-access

**多数据源统一的数据访问控制中枢**

`seamless-security-access` 提供面向 AI Agent 的 **统一数据访问控制层**，专注解决 Agent 在多数据源环境下的数据越权与上下文失控问题。

模块以 **无侵入、可组合** 为设计目标，能够无缝接入企业常见的数据基础设施，并基于统一策略模型执行访问控制与数据过滤。

**核心能力：**

- **多数据源无缝集成**
    - JPA / MYBATIS
    - Spring AI Vector Store
    - Elasticsearch
    - Neo4j / 图数据库
- **策略驱动的数据访问控制**
    - 基于 Agent 身份、代理关系、任务上下文
    - 支持行级、字段级、向量级数据过滤
- **上下文感知访问决策**
    - 同一 Agent 在不同任务下拥有不同数据视图
- **业务代码零侵入**
    - 自动注入访问控制逻辑
    - 不改变现有数据访问方式

**价值体现：**
> 在“AI 访问一切数据”的时代，为企业建立清晰、可控的数据安全边界。

---

### 🛡️ seamless-security-guardrail

**企业级 AI Guardrails（对标 OpenAI Guardrails）**

`seamless-security-guardrail` 提供面向大模型与 AI Agent 的 **企业级安全防护 Guardrails**，在能力边界与安全语义上对标
OpenAI Guardrails，用于系统性约束模型在输入理解与输出生成阶段的风险行为。

相较于以模型能力为中心的 Guardrails 设计，本模块更侧重 **工程化安全防护**，强调规则可控、策略可审计、风险可治理，适用于真实生产环境中的企业级
AI 系统。

模块覆盖 Prompt 输入与模型输出的完整生命周期，是 AI 应用防止内容越权、隐私泄露与安全失控的核心安全层。

**核心能力：**

- **输入 / 输出一体化风险评估**
    - 越狱、越权意图与指令颠覆检测
    - 恶意内容、非法行为指引识别
    - PII 与企业敏感信息防护
    - 输出内容的安全性、合规性与业务相关性校验

- **混合风险决策机制**
    - 红线机制：命中即阻断的强安全边界
    - 风险累积模型：多信号加权、跨轮与跨 Agent 累积
    - 统一风险裁决与策略驱动响应

- **可编排的 Guardrail 策略 DSL**
    - 红线规则与风险规则分层建模
    - 风险权重、阈值与响应策略可配置
    - 不同模型、Agent、业务场景差异化防护

- **策略化安全响应**
    - Block / Rewrite / Fallback
    - 风险信号与决策链路完整审计

**价值体现：**
> 为 AI 系统提供与 OpenAI Guardrails 等价的安全防护能力，并通过可配置、可审计的工程化机制，将模型生成风险严格限制在企业可接受的安全边界之内。

---

### 🏖️ seamless-security-sandbox

**AI Agent 安全执行环境与受控运行时**

`seamless-security-sandbox` 为 AI Agent 提供 **受控、隔离、可治理的安全执行环境体系**，用于运行代码、脚本及自动化任务，确保
Agent 在具备“执行能力”的同时，始终运行在明确、安全的边界之内。

该模块以 **执行环境抽象** 为核心，支持多种 Sandbox 类型，并通过 **池化机制** 提升资源复用与执行效率。同时，Sandbox 资源可通过
**注解方式声明式注入** 到 Agent 或业务组件中，实现安全能力与业务逻辑的自然融合。

**核心能力：**

- **统一的 Sandbox 执行环境抽象**
    - 将不同类型的执行环境统一建模为可治理的 Sandbox
    - 屏蔽底层实现差异，统一安全与资源约束语义

- **多种 Sandbox 类型支持**
    - Docker Sandbox：适用于强隔离、高安全需求场景
    - Local Sandbox：适用于受控本地执行与开发环境
    - WASM Sandbox：适用于轻量级、高性能、安全执行场景

- **池化的 Sandbox 资源管理**
    - Sandbox 实例池化复用，降低创建与销毁成本
    - 支持按类型、策略与负载进行资源调度
    - 面向高并发 Agent 场景的执行效率优化

- **注解驱动的 Sandbox 资源注入**
    - 通过注解声明所需 Sandbox 类型与执行约束
    - 在运行时自动注入受控的 Sandbox 实例
    - 实现业务代码与执行环境解耦，避免手动管理资源

- **严格的执行隔离与资源限制**
    - CPU / 内存 / IO / 执行时长限制
    - 文件系统与网络访问控制策略
    - 防止 Agent 执行行为对系统产生副作用

- **与身份与审计模块深度联动**
    - Sandbox 执行主体与 Agent 身份强绑定
    - 执行行为、资源使用与结果全量审计

**价值体现：**
> 为 AI Agent 提供可声明、可控制、可审计的执行能力，使“让 Agent 执行代码”成为一项安全、工程化、可治理的基础设施能力。


---

### 📊 seamless-security-audit

**全链路行为审计与合规追踪**

`seamless-security-audit` 提供覆盖 AI Agent 全生命周期的审计能力，确保所有关键行为 **可追溯、可回放、可解释**。

模块贯穿身份认证、数据访问、内容生成与代码执行，是企业合规、风控与责任追溯的重要保障。

**核心能力：**

- Agent 行为全链路审计
- 统一审计模型与事件规范
- 任务级、调用链级行为追踪
- 支持对接日志系统 / SIEM / 合规平台

**价值体现：**
> 让 AI 的每一个决策和行动，都经得起审计与追问。

## 📚 文档资源

### 📘 用户文档

- [AI Agent 身份体系白皮书](./doc/white-paper-identity.md) - AI Agent 身份体系白皮书
- [用户入门指南](./doc/user-getting-started-guide.md) - 面向用户的完整使用指南
- [示例项目文档](./doc/samples-guide.md) - 所有示例项目的详细说明

### 🛠️ 开发者文档

- [开发者文档中心](./doc/developer-documentation-center.md) - **开发者文档主入口**
- [Identity模块开发者指南](./doc/developer-guide-identity.md) - 身份认证模块
- [Access模块开发者指南](./doc/developer-guide-access.md) - 访问控制模块
- [Guardrail模块开发者指南](./doc/developer-guide-guardrail.md) - 安全防护模块
- [Sandbox模块开发者指南](./doc/developer-guide-sandbox.md) - 沙箱执行模块
- [Audit模块开发者指南](./doc/developer-guide-audit.md) - 审计跟踪模块

### 📚 技术参考

- [架构指南](./doc/architecture-guide.md) - 系统架构和设计模式

## 🛠️ 示例项目

探索我们全面的示例项目：

- [sample-access-jpa](./samples/sample-access-jpa/) - JPA 数据访问控制示例
- [sample-access-spring-ai-vectorstore](./samples/sample-access-spring-ai-vectorstore/) - Spring AI 向量数据库数据访问控制示例
- [sample-audit](./samples/sample-audit/) - 全链路审计示例
- [sample-guardrail](./samples/sample-guardrail/) - 模型防护示例
- [sample-sandbox](./samples/sample-sandbox/) - 沙箱执行示例
- [sample-travel-agent](./samples/sample-travel-agent/) - AI代理安全示例

## 🤝 贡献指南

欢迎贡献！请查看我们的[贡献指南](./doc/CONTRIBUTING.md)了解更多详情。

1. Fork 项目仓库
2. 创建功能分支 (`git checkout -b feature/amazing-feature`)
3. 提交更改 (`git commit -m 'Add some amazing feature'`)
4. 推送到分支 (`git push origin feature/amazing-feature`)
5. 发起 Pull Request

## 📄 许可证

本项目采用 Apache License 2.0 许可证 - 详见 [LICENSE](LICENSE) 文件。

## 🙏 致谢

- 感谢 Spring 生态系统提供的坚实基础
- 受现代安全最佳实践和AI安全指南启发
- 为开发者社区 ❤️ 构建

## 📬 作者与联系方式

- **作者**：William Qin
- **邮箱**：17278327036@163.com
- **GitHub**：https://github.com/BugSymphony
- **微信**：

  ![个人微信](./doc/assets/wechat.png)

> 欢迎围绕 **AI Agent 安全、企业级 AI 架构、Seamless Security** 进行技术交流、共建与合作。

## 📢 项目状态声明

> **重要说明**

由于作者当前将主要精力投入到 **seamless-metaforge（下一代 AI Agent 范式）** 项目中，  
**Seamless Security（无界安枢）将在一段时间内进入阶段性放缓演进状态**。

### 当前版本状态

- 📦 **当前版本**：`0.0.1-SNAPSHOT`
- 🧊 **阶段性稳定期**：
    - `0.0.1-SNAPSHOT` 作为 **架构验证与能力示范版本**
    - 短期内不进行大规模功能扩展或架构重构

### 版本规划说明

- ⏳ **后续规划**：
    - 预计在 **约 3 个月左右** 后，重新投入精力
    - 启动 **`0.1-SNAPSHOT`** 版本的开发工作
- 🚀 **0.1-SNAPSHOT 方向预期**：
    - 对现有模块进行结构收敛与工程化强化
    - 基于前期实践经验优化 Agent 安全模型
    - 引入部分来自 **seamless-metaforge** 的设计思想与能力沉淀

---
<div align="center">

**为您的AI Agent构建可信安全边界**  
[快速入门](./doc/user-getting-started-guide.md) |
[查看开发者文档](./doc/developer-documentation-center.md) |
[探索AI安全示例](./samples/)

</div>