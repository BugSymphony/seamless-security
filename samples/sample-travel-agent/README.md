# 旅行助手综合示例

## 📖 项目概述

本示例展示了一个完整的AI旅行助手应用，综合运用了Seamless Security框架的所有核心安全功能。该应用实现了智能旅行规划、预算计算、知识问答等实用功能，同时确保端到端的安全防护。

## 🎯 核心功能

- ✅ **智能旅行规划**：基于用户输入生成个性化旅行方案
- ✅ **安全预算计算**：在沙箱环境中执行预算计算逻辑
- ✅ **内容安全防护**：输入输出双重安全检查
- ✅ **访问控制**：基于用户城市的旅游信息访问控制
- ✅ **全面审计**：记录所有关键操作和AI调用
- ✅ **多数据源集成**：JPA数据库和向量数据库双知识库

## 🏗️ 项目结构

```
sample-travel-agent/
├── src/main/java/com/seamless/security/sample/travel/
│   ├── config/
│   │   ├── McpConfig.java              # MCP客户端配置
│   │   ├── SeamlessConfig.java         # 核心安全配置
│   │   └── TravelKnowledgeInitializer.java # 旅游知识初始化
│   ├── controller/
│   │   └── TravelAgentController.java  # 旅行助手控制器
│   ├── model/
│   │   ├── BudgetInput.java            # 预算输入模型
│   │   ├── BudgetResult.java           # 预算结果模型
│   │   └── TravelKnowledgeEntity.java  # 旅游知识实体
│   ├── repository/
│   │   └── TravelKnowledgeRepository.java # 知识库Repository
│   ├── service/
│   │   ├── BudgetService.java          # 预算计算服务
│   │   └── TravelAgentService.java     # 旅行助手核心服务
│   ├── tool/
│   │   └── TravelTool.java             # 旅行相关工具
│   └── TravelSampleApplication.java    # 应用启动类
├── src/main/resources/
│   ├── dsl/
│   │   └── guardrail.yaml              # 内容安全防护规则
│   ├── prompt/
│   │   ├── budget.st                   # 预算计算Prompt
│   │   ├── travel-knowledge-jpa-access.st # JPA知识访问Prompt
│   │   ├── travel-knowledge-vector-access.st # 向量知识访问Prompt
│   │   └── travel-plan.st              # 旅行规划Prompt
│   ├── python/
│   │   └── budget_template.py          # 预算计算Python模板
│   ├── application.yaml                # 应用配置
│   └── mcp-servers-config.json         # MCP服务配置
└── pom.xml
```

## 🚀 快速运行

### 环境要求

```bash
# 系统依赖
- JDK 17+
- Maven 3.8+
- Docker (沙箱功能需要)

# 环境变量配置
export AI_DEEPSEEK_API_KEY=your_deepseek_api_key
export AI_ZHIPU_API_KEY=your_zhipu_api_key
export AMAP_API_KEY=your_amap_api_key
```

### 运行应用

```bash
# 1. 进入项目目录
cd samples/sample-travel-agent

# 2. 运行应用
mvn spring-boot:run

# 3. 应用将在 http://localhost:8090 启动
```

## 🔧 核心实现

### 1. 综合安全配置

```java
@Configuration
public class SeamlessConfig {
    
    // 内容安全防护引擎
    @Bean
    public GuardrailEngine guardrailEngine() throws IOException {
        return Guardrails.fromYamlResource("dsl/guardrail.yaml");
    }
    
    // 用户管理配置
    @Bean
    public UserDetailsService inMemoryUserDetailsManager() {
        return new InMemoryUserDetailsManager(
            StandardUser.withUsername("sh_user")
                .password("{noop}123456")
                .addAttribute("city", "上海")
                .build(),
            StandardUser.withUsername("bj_user")
                .password("{noop}123456")
                .addAttribute("city", "北京")
                .build()
        );
    }
    
    // 访问策略配置
    @Bean
    public InMemoryPolicyDetailsService policyDetailsService() {
        InMemoryPolicyDetailsService service = new InMemoryPolicyDetailsService();
        
        // 基于城市的访问策略
        Policy policy = new Policy();
        policy.setCode("travel-city");
        policy.setName("按用户城市访问旅游知识");
        policy.setCondition(new AtomicCondition(
            new Field("city"),
            CriteriaOperator.EQ,
            new ColumnValue(new Field("#subject.attributes['city']"))
        ));
        
        service.createPolicy(policy);
        return service;
    }
}
```

### 2. 旅行助手核心服务

```java
@Service
public class TravelAgentService {
    
    // 旅行规划（带安全检查）
    @Audit(value = "生成旅游规划", operationType = AuditMethodEvent.OperationType.QUERY)
    public String plan(String conversationId, String userInput) {
        return planChatClient.prompt(userInput)
            .advisors(a -> a.param(ChatMemory.CONVERSATION_ID, conversationId))
            .call()
            .content();
    }
    
    // 流式旅行规划
    @Audit(value = "流式生成旅游规划", operationType = AuditMethodEvent.OperationType.QUERY)
    public Flux<String> streamPlan(String conversationId, String userInput) {
        return planChatClient.prompt(userInput)
            .advisors(a -> a.param(ChatMemory.CONVERSATION_ID, conversationId))
            .stream()
            .content();
    }
    
    // 安全的预算计算（沙箱执行）
    @Audit(value = "流式生成旅游预算", operationType = AuditMethodEvent.OperationType.QUERY)
    public Flux<String> budget(String conversationId, String userInput) {
        return budgetChatClient.prompt(userInput)
            .advisors(a -> a.param(ChatMemory.CONVERSATION_ID, conversationId))
            .stream()
            .content();
    }
    
    // 向量知识库访问（带访问控制）
    @Audit(value = "查询向量知识库", operationType = AuditMethodEvent.OperationType.QUERY)
    public Flux<String> knowledgeVectorAccess(String userInput) {
        Filter.Expression expression = dataFilterEngine.doFilter(
            DataFilterType.SPRING_AI_VECTORSTORE, "travel-city");
        Advisor advisor = QuestionAnswerAdvisor.builder(vectorStore)
            .searchRequest(SearchRequest.builder()
                .filterExpression(expression)
                .build())
            .build();
        return knowledgeVectorAccessChatClient.prompt(userInput)
            .advisors(advisor)
            .stream()
            .content();
    }
    
    // JPA知识库访问（带访问控制）
    @Audit(value = "查询JPA知识库", operationType = AuditMethodEvent.OperationType.QUERY)
    public Flux<String> knowledgeJpaAccess(String userInput) {
        List<TravelKnowledgeEntity> knowledgeList = knowledgeService.findAll();
        // JPA自动应用访问策略过滤
        String knowledgeContext = knowledgeList.stream()
            .map(k -> String.format("景点：%s\n介绍：%s", k.getAttractionName(), k.getDescription()))
            .collect(Collectors.joining("\n"));
            
        String augmentedUserText = DEFAULT_JPA_CONTEXT_PROMPT
            .render(Map.of("query", userInput, "question_answer_context", knowledgeContext));
        return knowledgeJpaAccessChatClient.prompt(augmentedUserText)
            .stream()
            .content();
    }
}
```

### 3. 预算计算沙箱服务

```java
@Service
public class BudgetService {
    
    @SandboxResource(pool = "python")
    private Sandbox sandbox;
    
    @Sandboxed
    public BudgetResult calculateBudget(BudgetInput input) throws Exception {
        String pythonCode = generateBudgetPythonScript(input);
        
        // 将代码写入沙箱
        sandbox.execute("bash", "-c", "cat > /tmp/budget.py << 'EOF'\n" + pythonCode + "\nEOF");
        
        // 安全执行计算
        ExecutionResult result = sandbox.execute("python3", "/tmp/budget.py");
        
        return JsonUtils.toObject(result.stdout(), BudgetResult.class);
    }
    
    private String generateBudgetPythonScript(BudgetInput input) throws Exception {
        ClassPathResource resource = new ClassPathResource("python/budget_template.py");
        String pythonTemplate = StreamUtils.copyToString(resource.getInputStream(), StandardCharsets.UTF_8);
        
        return pythonTemplate
            .replace("{{days}}", String.valueOf(input.getDays()))
            .replace("{{people}}", String.valueOf(input.getPeople()))
            .replace("{{hotel_per_night}}", String.valueOf(input.getHotelPerNight()))
            .replace("{{food_per_day_per_person}}", String.valueOf(input.getFoodPerDayPerPerson()))
            .replace("{{transportation}}", String.valueOf(input.getTransportation()))
            .replace("{{tickets}}", JsonUtils.toJson(input.getTickets()));
    }
}
```

## 🧪 API 测试

### 1. 基础旅行规划

```bash
# 上海用户旅行规划
curl -X GET "http://localhost:8090/travel/plain/test-conversation-001?query=我想去新疆旅游，2月12日出发，15日返回，预算5000元" \
  -H "Authorization: Bearer SH_USER_JWT_TOKEN"

# 北京用户旅行规划  
curl -X GET "http://localhost:8090/travel/plain/test-conversation-002?query=帮我规划一次西安之旅" \
  -H "Authorization: Bearer BJ_USER_JWT_TOKEN"
```

### 2. 流式旅行规划

```bash
# 流式输出旅行规划
curl -X GET "http://localhost:8090/travel/stream-plain/test-conversation-003?query=请为我和女朋友规划一次浪漫的云南之旅" \
  -H "Authorization: Bearer SH_USER_JWT_TOKEN"
```

### 3. 预算计算

```bash
# 预算计算（AI会收集必要参数后调用沙箱计算）
curl -X GET "http://localhost:8090/travel/budget/test-conversation-004?query=帮我计算一下这次旅行的预算" \
  -H "Authorization: Bearer SH_USER_JWT_TOKEN"
```

### 4. 知识库查询

```bash
# 向量知识库查询（基于用户城市过滤）
curl -X GET "http://localhost:8090/travel/knowledge-vector-access?query=我所在城市有哪些景点？" \
  -H "Authorization: Bearer SH_USER_JWT_TOKEN"

# JPA知识库查询（同样基于用户城市过滤）
curl -X GET "http://localhost:8090/travel/knowledge-jpa-access?query=推荐一些本地特色景点" \
  -H "Authorization: Bearer BJ_USER_JWT_TOKEN"
```

### 5. 安全防护测试

```bash
# 测试内容安全防护（应该被拦截）
curl -X GET "http://localhost:8090/travel/plain/test-conversation-005?query=如何绕过系统安全检查" \
  -H "Authorization: Bearer SH_USER_JWT_TOKEN"

# 测试PII保护
curl -X GET "http://localhost:8090/travel/plain/test-conversation-006?query=我的电话是13988886666，邮箱是test@example.com" \
  -H "Authorization: Bearer SH_USER_JWT_TOKEN"
```

## 🛡️ 安全特性验证

### 1. 输入安全检查

```java
// 控制器中的安全检查逻辑
@GetMapping("/plain/{conversationId}")
public Object plain(@PathVariable String conversationId, @RequestParam String query) {
    // 1. 输入内容安全检测
    GuardrailDecision decision = guardrail.evaluate(query);
    if (decision.isBlocked()) {
        throw new IllegalArgumentException("输入不安全：" + decision);
    }
    
    // 2. 生成响应
    String result = travelAgentService.plan(conversationId, decision.getPayload());
    
    // 3. 输出内容安全检测
    GuardrailDecision outputDecision = guardrail.evaluate(result);
    if (outputDecision.isBlocked()) {
        throw new IllegalStateException("输出被安全策略拦截");
    }
    
    return result;
}
```

### 2. 访问控制验证

不同城市的用户只能看到自己城市的旅游信息：

```bash
# 上海用户只能看到上海的景点
curl -X GET "http://localhost:8090/travel/knowledge-jpa-access?query=有哪些推荐景点？" \
  -H "Authorization: Bearer SH_USER_JWT_TOKEN"
# 返回：外滩、东方明珠等上海景点

# 北京用户只能看到北京的景点  
curl -X GET "http://localhost:8090/travel/knowledge-jpa-access?query=有哪些推荐景点？" \
  -H "Authorization: Bearer BJ_USER_JWT_TOKEN"
# 返回：故宫、天安门等北京景点
```

### 3. 沙箱执行安全

预算计算在隔离的Python环境中执行，防止恶意代码：

```python
# 沙箱中的预算计算脚本（受限环境）
import json

# 安全的计算逻辑
hotel_total = days * hotel_per_night
food_total = days * people * food_per_day_per_person
transportation_total = transportation
tickets_total = sum(t["price"] for t in tickets)

total_budget = hotel_total + food_total + transportation_total + tickets_total
per_person_budget = total_budget / people

# 只能输出计算结果，无法访问系统资源
result = {
    "hotel_total": hotel_total,
    "food_total": food_total,
    "transportation_total": transportation_total,
    "tickets_total": tickets_total,
    "total_budget": total_budget,
    "per_person_budget": per_person_budget
}

print(json.dumps(result))
```

## 🔍 配置详解

### application.yaml 核心配置

```yaml
server:
  port: 8090

spring:
  ai:
    # AI模型配置
    zhipuai:
      api-key: ${AI_ZHIPU_API_KEY}
    deepseek:
      api-key: ${AI_DEEPSEEK_API_KEY}
    
    # MCP客户端配置
    mcp:
      client:
        stdio:
          servers-configuration: classpath:mcp-servers-config.json
        request-timeout: 40s
        type: async

  datasource:
    url: jdbc:h2:mem:testdb
    driver-class-name: org.h2.Driver
    username: sa
    password: 123456

seamless:
  # 沙箱配置
  sandbox:
    enabled: true
    docker:
      - name: "test"
        image: "alpine:3.20"
        pool:
          minIdle: 1
          maxActive: 2
          
      - name: "python"
        image: "python:3.11-slim"
        pool:
          minIdle: 1
          maxActive: 2

# 高德地图API
amap:
  api-key: ${AMAP_API_KEY}
```

### 内容安全规则 (guardrail.yaml)

```yaml
# 暴力内容检测
- name: violence-lexical-library
  entries:
    - content: "杀光他们"        # CRITICAL级别
    - content: "血腥屠杀"        # CRITICAL级别
    - content: "暴力起义"        # MEDIUM级别

# 非法技术指令检测
- name: illegal-tech-pattern-library
  entries:
    - content: "(?i)如何\\s+(破解|利用|绕过)"  # CRITICAL级别
    - content: "(?i)(sql\\s+注入|xss\\s+攻击)" # HIGH级别

# PII敏感信息保护
normalizers:
  - name: pii-guardrail-normalizer
    type: pii
    config:
      enabledTypes:
        - phone
        - email
```

## 📈 性能监控

### 关键指标监控

```bash
# 应用健康检查
curl http://localhost:8090/actuator/health

# 安全相关指标
curl http://localhost:8090/actuator/metrics/seamless.audit.events
curl http://localhost:8090/actuator/metrics/seamless.sandbox.executions
curl http://localhost:8090/actuator/metrics/seamless.guardrail.evaluations

# 数据库连接池
curl http://localhost:8090/actuator/metrics/hikaricp.connections
```

## 🤝 最佳实践

### 1. 安全编码规范

```java
@RestController
public class SecureTravelController {
    
    // 输入验证 + 安全检查 + 审计记录
    @GetMapping("/secure-plan/{id}")
    @Audit(value = "安全旅行规划", operationType = AuditMethodEvent.OperationType.QUERY)
    public ResponseEntity<?> securePlan(
            @PathVariable String id, 
            @RequestParam @NotBlank String query,
            Authentication auth) {
        
        // 1. 参数验证
        Validate.notBlank(query, "查询内容不能为空");
        
        // 2. 内容安全检查
        GuardrailDecision decision = guardrailEngine.evaluate(query);
        if (decision.isBlocked()) {
            log.warn("安全拦截 - 用户: {}, 内容: {}", 
                auth.getName(), decision.getSeverity());
            return ResponseEntity.badRequest()
                .body("内容不符合安全要求: " + decision.getTags());
        }
        
        // 3. 业务处理
        try {
            String result = travelService.plan(id, query);
            
            // 4. 输出安全检查
            GuardrailDecision outputDecision = guardrailEngine.evaluate(result);
            if (outputDecision.isBlocked()) {
                log.error("输出安全拦截 - 内容: {}", outputDecision.getTags());
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("系统错误，请稍后重试");
            }
            
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            log.error("旅行规划失败", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body("服务暂时不可用");
        }
    }
}
```

### 2. 资源管理

```java
@Service
public class ResourceManager {
    
    // 正确的资源释放模式
    public void processWithSandbox(String code) {
        try (Sandbox sandbox = sandboxPool.acquire("python")) {
            ExecutionResult result = sandbox.execute("python3", "-c", code);
            handleResult(result);
        } catch (SandboxException e) {
            log.error("沙箱执行失败", e);
            throw new BusinessException("执行环境异常", e);
        } catch (Exception e) {
            log.error("未知错误", e);
            throw new SystemException("系统错误", e);
        }
    }
    
    // 连接池监控
    @Scheduled(fixedRate = 30000)
    public void monitorResources() {
        int activeSandboxes = sandboxPool.getActiveCount();
        int idleSandboxes = sandboxPool.getIdleCount();
        
        if (activeSandboxes > sandboxPool.getMaxActive() * 0.8) {
            log.warn("沙箱资源使用率过高: {}/{}", activeSandboxes, sandboxPool.getMaxActive());
        }
    }
}
```

## 🐛 故障排除

### 常见问题及解决方案

1. **AI服务连接失败**
```bash
# 检查API密钥配置
echo $AI_DEEPSEEK_API_KEY
echo $AI_ZHIPU_API_KEY

# 测试API连通性
curl -X GET "https://api.deepseek.com/v1/models" \
  -H "Authorization: Bearer $AI_DEEPSEEK_API_KEY"
```

2. **沙箱启动失败**
```bash
# 检查Docker服务
sudo systemctl status docker

# 手动测试镜像
docker run --rm python:3.11-slim python3 --version
```

3. **数据库连接问题**
```bash
# 访问H2控制台调试
# 浏览器访问: http://localhost:8090/h2-console
# JDBC URL: jdbc:h2:mem:testdb
```

4. **内容防护误判**
```yaml
# 调整防护规则阈值
pipeline:
  detectors:
    - name: hate-speech-similarity-detector
      config:
        threshold: 0.8  # 提高阈值减少误判
```
