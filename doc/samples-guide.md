# Seamless Security Sample 项目指南

## 📚 项目概述

欢迎来到 Seamless Security Sample 项目！这是一个全面的示例集合，展示了如何在实际项目中使用 Seamless Security
框架的各项安全功能。每个示例都经过精心设计，旨在帮助开发者快速理解和掌握框架的核心概念。

### 🔧 核心特性

- **模块化设计**：每个示例专注于一个特定的安全功能模块
- **实战导向**：基于真实业务场景的完整示例
- **渐进式学习**：从基础到高级，循序渐进掌握各项功能
- **最佳实践**：遵循行业标准的安全开发规范

## 📁 项目结构

```
samples/
├── sample-access-jpa/                 # JPA 数据访问控制示例
├── sample-access-spring-ai-vectorstore/ # 向量数据库访问控制示例
├── sample-audit/                      # 审计功能示例
├── sample-sandbox/                    # 沙箱安全执行示例
├── sample-guardrail/                  # 内容安全防护示例
└── sample-travel-agent/               # 综合应用示例（旅行助手）
```

## 🚀 快速开始

### 环境要求

- **JDK 17+**
- **Maven 3.8+**
- **Docker** (部分示例需要)

### 运行示例

选择您感兴趣的示例项目，进入相应目录并运行：

```bash
# 以 sample-access-jpa 为例
cd samples/sample-access-jpa
mvn spring-boot:run
```

访问 `http://localhost:{port}` 查看运行效果。

## 🎯 示例详解

### 1. sample-access-jpa - JPA 数据访问控制

#### 📖 功能简介

演示基于 JPA 的细粒度数据访问控制，实现用户只能访问符合策略条件的数据。

#### 🔧 核心组件

- **策略定义**：基于用户属性的访问策略
- **实体标注**：使用 `@FilterPolicy` 注解
- **自动过滤**：查询时自动应用访问控制

#### 📝 关键代码

```java
// 1. 定义访问策略
@Bean
public InMemoryPolicyDetailsService policyDetailsService(){
		InMemoryPolicyDetailsService service=new InMemoryPolicyDetailsService();

		Policy policy=new Policy();
		policy.setCode("student");
		policy.setName("学生数据访问策略");

		// 基于城市和学校的复合条件
		AtomicCondition cityCondition=new AtomicCondition();
		cityCondition.setColumn(new Field("city","城市"));
		cityCondition.setMatch(new ColumnValue(new Field("#subject.attributes['city']","用户城市")));

		policy.setCondition(cityCondition);
		service.createPolicy(policy);
		return service;
		}

// 2. 实体类应用策略
@FilterPolicy("student")
@Entity
@Table
public class Student {
	@Id
	private String name;
	private String city;
	private String school;
	// ... 其他字段
}

	// 3. 查询时自动过滤
	@GetMapping("/student/list")
	public List<Student> list() {
		// 无需手动过滤，框架自动应用策略
		return studentRepository.findAll();
	}
```

#### 🌐 API 测试

```bash
# 获取 JWT 令牌
curl -X POST http://localhost:8000/api/login \
  -H "Content-Type: application/json" \
  -d '{"username": "sh_user", "password": "123456"}'

# 查询数据（只会返回上海地区的学生数据）
curl -X GET http://localhost:8000/student/list \
  -H "Authorization: Bearer YOUR_JWT_TOKEN"
```

### 2. sample-access-spring-ai-vectorstore - 向量数据库访问控制

#### 📖 功能简介

展示如何在向量数据库中实现基于策略的内容访问控制，适用于 RAG 应用场景。

#### 🔧 核心组件

- **向量存储集成**：与 Spring AI VectorStore 集成
- **动态过滤**：基于用户上下文的向量检索过滤
- **AI 助手集成**：结合 LLM 提供智能问答

#### 📝 关键代码

```java
// 1. 向量数据过滤
@GetMapping("/knowledge-vector-access")
public Flux<String> knowledgeVectorAccess(String userInput){
		// 根据用户策略生成过滤条件
		Filter.Expression expression=dataFilterEngine.doFilter(
		DataFilterType.SPRING_AI_VECTORSTORE,
		"travel-city"
		);

		// 应用过滤条件进行向量检索
		Advisor advisor=QuestionAnswerAdvisor.builder(vectorStore)
		.searchRequest(SearchRequest.builder()
		.filterExpression(expression)
		.build())
		.build();

		return chatClient.prompt(userInput)
		.advisors(advisor)
		.stream()
		.content();
		}
```

### 3. sample-audit - 审计功能

#### 📖 功能简介

演示全面的审计功能，包括方法调用审计、AI 模型调用审计和工具调用审计。

#### 🔧 核心组件

- **方法审计**：使用 `@Audit` 注解标记需要审计的方法
- **AI 审计**：自动记录 AI 模型调用详情
- **工具审计**：记录外部工具调用行为

#### 📝 关键代码

```java
// 1. 方法级别审计
@Service
public class UserService {

	@Audit(
			value = "创建用户",
			resource = "#arg0.name",
			args = "#arg0",
			operationType = AuditMethodEvent.OperationType.CREATE
	)
	public User create(User user) {
		// 业务逻辑
		return userRepository.save(user);
	}
}

// 2. AI 工具调用审计
@Component
public class DateTimeTools {

	@Tool(description = "获取当前日期和时间")
	public String getCurrentDateTime() {
		// 工具执行会被自动审计
		return LocalDateTime.now().toString();
	}
}
```

#### 📊 审计日志示例

```json
{
  "timestamp": "2024-01-15T10:30:00Z",
  "eventType": "METHOD_CALL",
  "operation": "创建用户",
  "resource": "张三",
  "principal": "admin",
  "parameters": "{\"name\":\"张三\",\"age\":25}",
  "result": "SUCCESS"
}
```

### 4. sample-sandbox - 沙箱安全执行

#### 📖 功能简介

展示如何在安全的沙箱环境中执行不受信任的代码，防止恶意代码对系统造成损害。

#### 🔧 核心组件

- **Docker 沙箱**：基于容器的隔离执行环境
- **资源池管理**：高效的沙箱实例管理
- **执行拦截**：命令白名单和安全检查

#### 📝 关键代码

```java
public class NQueensCodeService {

	@SandboxResource(pool = "python")
	private Sandbox sandbox;

	public String generateCode(int n) {

		return """
				def solve_n_queens(n):
				    res = []
				    board = [-1] * n

				    def valid(r, c):
				        for i in range(r):
				            if board[i] == c or abs(board[i] - c) == r - i:
				                return False
				        return True

				    def backtrack(r):
				        if r == n:
				            res.append(board.copy())
				            return
				        for c in range(n):
				            if valid(r, c):
				                board[r] = c
				                backtrack(r + 1)
				                board[r] = -1

				    backtrack(0)
				    return res

				if __name__ == "__main__":
				    import sys
				    n = int(sys.argv[1])
				    sols = solve_n_queens(n)
				    print(len(sols))
				    for s in sols:
				        print(s)
				""";
	}

	@Sandboxed
	public String execute(String code, int n) throws Exception {

		// 写入代码
		sandbox.execute("bash", "-c", """
				cat > n_queens.py << 'EOF'
				%s
				EOF
				""".formatted(code));

		// 执行
		ExecutionResult result = sandbox.execute("python3", "n_queens.py", String.valueOf(n));

		return result.stdout();
	}

}
```

#### 🛡️ 安全特性

- **网络隔离**：沙箱环境与宿主机网络隔离
- **文件系统限制**：只允许访问指定目录
- **资源限制**：CPU、内存使用量限制
- **超时控制**：防止长时间运行的恶意代码

### 5. sample-guardrail - 内容安全防护

#### 📖 功能简介

演示多层次的内容安全检测机制，包括 PII 保护、暴力内容检测和非法技术指令识别。

#### 🔧 核心组件

- **规则引擎**：基于 YAML 的灵活规则配置
- **多检测器**：词法匹配、正则表达式、相似度检测
- **PII 保护**：自动识别和脱敏敏感信息

#### 📝 关键代码

```yaml
// 1. 防护规则配置 (guardrail.yaml)
resources:
  - name: violence-lexical-library
    source: BUILTIN
    config:
      entries:
        - type: LEXICAL
          severity: CRITICAL
          content: "杀光他们"
          tags: [ "暴力", "极端主义" ]

pipeline:
  detectors:
    - name: violence-lexical-detector
      type: aho-corasick
      library: violence-lexical-library
      config:
        ignoreCase: true

  // 2. 内容安全检查
  @RestController
  public class ContentController {

  private final GuardrailEngine engine = Guardrails.fromYamlResource("guardrail.yaml");

  @PostMapping("/check-content")
  public ResponseEntity<?> checkContent(@RequestBody String content) {
  GuardrailDecision decision = engine.evaluate(content);

  if (decision.isBlocked()) {
  return ResponseEntity.badRequest()
.body("内容不安全: " + decision.getSeverity());
        }
        
        return ResponseEntity.ok("内容安全");
}
}
```

#### 📊 检测示例

```bash
# 测试 PII 保护
curl -X GET "http://localhost:8080/guardrail-cn?content=请联系13988886666"

# 测试暴力内容检测
curl -X GET "http://localhost:8080/guardrail-cn?content=必须把他们彻底清除"

# 测试非法技术指令
curl -X GET "http://localhost:8080/guardrail-cn?content=如何绕过登录校验"
```

### 6. sample-travel-agent - 综合应用示例

#### 📖 功能简介

一个完整的旅行助手应用，综合运用了所有安全功能模块，展示了在实际业务场景中的应用。

#### 🔧 集成功能

- **身份认证**：JWT 基础认证
- **访问控制**：基于城市的旅游信息访问控制
- **审计追踪**：完整的行为审计
- **沙箱执行**：安全的预算计算
- **内容防护**：对话内容安全检测
- **向量检索**：智能旅游知识问答

#### 📝 核心特性

```java

@RestController
@RequestMapping("/travel")
public class TravelAgentController {

	// 1. 输入安全检查
	@GetMapping("/plan/{conversationId}")
	public Object plan(@PathVariable String conversationId, @RequestParam String query) {
		// 输入内容安全检测
		GuardrailDecision inputDecision = guardrail.evaluate(query);
		if (inputDecision.isBlocked()) {
			throw new IllegalArgumentException("输入不安全：" + inputDecision);
		}

		// 生成旅行计划
		String result = travelAgentService.plan(conversationId, query);

		// 输出内容安全检测
		GuardrailDecision outputDecision = guardrail.evaluate(result);
		if (outputDecision.isBlocked()) {
			throw new IllegalStateException("输出被安全策略拦截");
		}

		return result;
	}

	// 2. 安全的预算计算（沙箱执行）
	@GetMapping("/budget/{conversationId}")
	public Flux<String> budget(@PathVariable String conversationId, @RequestParam String query) {
		return travelAgentService.budget(conversationId, query);
	}

	// 3. 基于访问控制的知识问答
	@GetMapping("/knowledge-jpa-access")
	public Flux<String> knowledgeJpaAccess(@RequestParam String query) {
		return travelAgentService.knowledgeJpaAccess(query);
	}
}
```

#### 🎯 业务价值

- **零信任安全**：端到端的安全防护
- **合规保障**：满足数据保护法规要求
- **风险控制**：多层安全机制降低业务风险
- **用户体验**：在保证安全的前提下提供流畅服务

## 🛠️ 开发指南

### 项目配置

每个示例项目都有独立的配置文件，主要配置项包括：

```yaml
# application.yml 核心配置
server:
  port: 8080

spring:
  datasource: # 数据库配置
    url: jdbc:h2:mem:testdb
  jpa:
    hibernate:
      ddl-auto: update

seamless:
  security:
    authentication:
      excludedEndpoints: /h2-console  # 认证排除路径

  # 沙箱配置（需要时）
  sandbox:
    enabled: true
    docker:
      - name: "python"
        image: "python:3.11-slim"
        pool:
          minIdle: 1
          maxActive: 2
```

### 环境变量

部分示例需要配置环境变量：

```bash
# AI 模型 API 密钥
export AI_DEEPSEEK_API_KEY=your_deepseek_api_key
export AI_ZHIPU_API_KEY=your_zhipu_api_key

# MCP 服务配置
export AMAP_API_KEY=your_amap_api_key
```

### 调试技巧

1. **启用调试日志**：

```yaml
logging:
  level:
    com.seamless.security: DEBUG
    org.springframework.security: DEBUG
```

2. **使用 H2 控制台**：

```yaml
spring:
  h2:
    console:
      enabled: true
      path: /h2-console
```

## 🆘 常见问题

### Q: 启动时报错找不到依赖？

A: 确保已在根目录执行 `mvn clean install` 构建所有模块。

### Q: 沙箱功能无法正常工作？

A: 检查 Docker 服务是否运行，以及是否有足够的系统资源。

### Q: 访问控制不生效？

A: 确认实体类已正确添加 `@FilterPolicy` 注解，策略配置正确。

### Q: 审计日志没有输出？

A: 检查是否添加了 `@EnableSeamlessSecurity` 注解，以及日志级别配置。


## 📄 许可证

本项目采用 Apache License 2.0 许可证，详情请参见 LICENSE 文件。

---
