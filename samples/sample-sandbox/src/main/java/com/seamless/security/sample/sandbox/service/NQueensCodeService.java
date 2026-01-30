package com.seamless.security.sample.sandbox.service;

import org.springframework.stereotype.Service;

import com.seamless.security.sandbox.core.ExecutionResult;
import com.seamless.security.sandbox.core.Sandbox;
import com.seamless.security.sandbox.spring.annotation.SandboxResource;
import com.seamless.security.sandbox.spring.annotation.Sandboxed;

/**
 * @author William Qin
 **/
@Service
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
