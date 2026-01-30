# 沙箱安全执行示例

## 📖 项目概述

本示例演示了如何使用 Seamless Security 框架的沙箱功能，在安全隔离的环境中执行不受信任的代码。通过 Docker 容器技术和资源池管理，确保恶意代码无法对宿主机造成损害。

## 🎯 核心功能

- ✅ Docker 容器隔离执行
- ✅ 资源池管理（预热、健康检查）
- ✅ 命令白名单和安全检查
- ✅ 超时控制和资源限制
- ✅ 完整的执行结果捕获

## 🏗️ 项目结构

```
sample-sandbox/
├── src/main/java/
│   └── com/seamless/security/sample/sandbox/
│       ├── controller/
│       │   ├── HelloController.java        # 基础沙箱执行示例
│       │   └── NQueensController.java      # N皇后问题求解示例
│       ├── service/
│       │   ├── HelloService.java           # 简单执行服务
│       │   └── NQueensCodeService.java     # N皇后算法服务
│       ├── tool/
│       │   └── NQueensCodeTool.java        # AI工具集成
│       └── SandboxSampleApplication.java   # 应用启动类
└── src/main/resources/
    └── application.yaml                    # 沙箱配置
```

## 🚀 快速运行

### 环境要求

```bash
# 需要安装 Docker
docker --version

# 确保 Docker 服务正在运行
sudo systemctl start docker  # Linux
# 或者在 Docker Desktop 中启动服务
```

### 运行应用

```bash
# 1. 进入项目目录
cd samples/sample-sandbox

# 2. 运行应用
mvn spring-boot:run

# 3. 应用将在 http://localhost:8050 启动
```

## 🔧 核心实现

### 1. 沙箱配置

```yaml
# application.yaml
seamless:
  sandbox:
    enabled: true
    docker:
      - name: "test"           # 基础测试沙箱
        image: "alpine:3.20"
        reuse: true
        cmd: [ "sh", "-c", "tail -f /dev/null" ]
        pool:
          minIdle: 1          # 最小空闲实例
          maxActive: 2        # 最大活跃实例
          idleTimeout: 60000  # 空闲超时(ms)
          healthCheckInterval: 5000  # 健康检查间隔(ms)
          preWarm: true       # 预热实例

      - name: "python"         # Python执行环境
        image: "python:3.11-slim"
        reuse: true
        cmd: [ "bash", "-c", "tail -f /dev/null" ]
        pool:
          minIdle: 1
          maxActive: 2
          preWarm: true
```

### 2. 服务层实现

```java
@Service
public class NQueensCodeService {
    
    @SandboxResource(pool = "python")  // 注入Python沙箱资源
    private Sandbox sandbox;
    
    // 生成N皇后问题求解代码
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
    
    // 在沙箱中安全执行代码
    @Sandboxed
    public String execute(String code, int n) throws Exception {
        // 1. 将代码写入沙箱环境
        sandbox.execute("bash", "-c", """
            cat > n_queens.py << 'EOF'
            %s
            EOF
            """.formatted(code));
        
        // 2. 在隔离环境中执行
        ExecutionResult result = sandbox.execute("python3", "n_queens.py", String.valueOf(n));
        
        // 3. 返回执行结果
        return result.stdout();
    }
}
```

### 3. 控制器层使用

```java
@RestController
@RequestMapping("/nqueens")
public class NQueensController {
    
    @GetMapping("/code")
    public String solveDirect(@RequestParam(defaultValue = "4") int n) throws Exception {
        // 直接调用沙箱服务
        return queensCodeService.execute(queensCodeService.generateCode(n), n);
    }
    
    @GetMapping("/ai")
    public String solveWithAI(@RequestParam(defaultValue = "4") int n) {
        // 通过AI助手生成并执行代码
        return chatClient.prompt()
            .user("请计算 n = " + n + " 的 N 皇后问题。")
            .call()
            .content();
    }
}
```

## 🧪 API 测试

### 1. 基础沙箱执行

```bash
# 执行简单命令
curl http://localhost:8050/cmd

# 预期输出：
# {
#   "exitCode": 0,
#   "stdout": "hello world\n",
#   "stderr": ""
# }
```

### 2. N皇后问题求解

```bash
# 直接求解 N=4 的皇后问题
curl "http://localhost:8050/nqueens/code?n=4"

# 通过AI助手求解
curl "http://localhost:8050/nqueens/ai?n=4"
```

### 3. 预期结果

```
2
[1, 3, 0, 2]
[2, 0, 3, 1]
```

表示4皇后问题有2个解，分别对应两个皇后的摆放位置。

## 🔍 安全特性验证

### 1. 隔离性测试

尝试执行危险命令：

```bash
# 这些命令在沙箱中会被限制
curl "http://localhost:8050/cmd?cmd=rm -rf /"
curl "http://localhost:8050/cmd?cmd=pwd"
```

### 2. 资源限制验证

```bash
# 执行内存密集型代码
curl -X POST http://localhost:8050/execute \
  -H "Content-Type: application/json" \
  -d '{
    "code": "a = [0] * 1000000000; print(len(a))",
    "timeout": 5000
  }'
```

### 3. 超时控制测试

```bash
# 执行无限循环（会被超时中断）
curl -X POST http://localhost:8050/execute \
  -H "Content-Type: application/json" \
  -d '{
    "code": "while True: pass",
    "timeout": 3000
  }'
```

## 🛠️ 高级配置

### 1. 自定义沙箱镜像

```yaml
seamless:
  sandbox:
    docker:
      - name: "custom-python"
        image: "my-custom-python:latest"
        volumes:
          - "/host/path:/container/path:ro"  # 只读挂载
        env:
          CUSTOM_ENV: "value"
        capabilities:
          - NET_BIND_SERVICE  # 限制网络能力
```

### 2. 资源限制配置

```yaml
seamless:
  sandbox:
    docker:
      - name: "restricted"
        image: "python:3.11-slim"
        resources:
          memory: "128m"      # 内存限制
          cpu: "0.5"          # CPU限制
          pids: 100           # 进程数限制
```

### 3. 网络配置

```yaml
seamless:
  sandbox:
    docker:
      - name: "offline"
        image: "python:3.11-slim"
        network: "none"       # 完全隔离网络
```

## 📈 性能监控

### 1. 池状态监控

```bash
# 查看沙箱池状态
curl http://localhost:8050/actuator/metrics/seamless.sandbox.pool.active
curl http://localhost:8050/actuator/metrics/seamless.sandbox.pool.idle
```

### 2. 执行性能指标

```bash
# 执行时间统计
curl http://localhost:8050/actuator/metrics/seamless.sandbox.execution.time

# 执行成功率
curl http://localhost:8050/actuator/metrics/seamless.sandbox.execution.success
```

## 🔧 故障排除

### 常见问题解决

1. **Docker连接失败**
```bash
# 检查Docker服务状态
sudo systemctl status docker

# 重启Docker服务
sudo systemctl restart docker
```

2. **镜像拉取失败**
```bash
# 手动拉取所需镜像
docker pull alpine:3.20
docker pull python:3.11-slim
```

3. **沙箱启动超时**
```yaml
# 增加启动超时时间
seamless:
  sandbox:
    startupTimeout: 30000  # 30秒
```

4. **内存不足**
```yaml
# 调整资源限制
seamless:
  sandbox:
    docker:
      - name: "python"
        resources:
          memory: "256m"
          swap: "512m"
```

## 🤝 最佳实践

### 1. 安全编码规范

```java
@Service
public class SecureCodeService {
    
    @Sandboxed(timeout = 5000)  // 设置执行超时
    public ExecutionResult executeSafe(String code) throws Exception {
        // 1. 输入验证
        validateCode(code);
        
        // 2. 在沙箱中执行
        return sandbox.execute("python3", "-c", code);
    }
    
    private void validateCode(String code) {
        // 检查危险关键字
        String[] dangerousKeywords = {"import os", "subprocess", "eval"};
        for (String keyword : dangerousKeywords) {
            if (code.contains(keyword)) {
                throw new SecurityException("代码包含危险操作");
            }
        }
    }
}
```

### 2. 资源管理

```java
// 正确的资源释放方式
try (Sandbox sandbox = sandboxPoolManager.acquire("python")) {
    ExecutionResult result = sandbox.execute("python3", "script.py");
    return result.stdout();
} catch (Exception e) {
    log.error("沙箱执行失败", e);
    throw new ServiceException("执行失败", e);
}
```

### 3. 监控告警

```java
@Component
public class SandboxMonitor {
    
    @EventListener
    public void handleSandboxFailure(SandboxExecutionFailedEvent event) {
        log.warn("沙箱执行失败: {}", event.getErrorMessage());
        // 发送告警通知
        alertService.sendAlert("沙箱执行异常", event.getErrorMessage());
    }
}
```
