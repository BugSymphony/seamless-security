package com.seamless.security.sample.guardrail;

import java.io.IOException;

import org.springframework.util.Assert;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.seamless.security.guardrail.api.engine.GuardrailDecision;
import com.seamless.security.guardrail.api.engine.GuardrailEngine;
import com.seamless.security.guardrail.dsl.Guardrails;

/**
 * @author William Qin
 **/
@RestController
public class GuardrailController {

	private static final String GUARDRAIL_YAML = "dsl/guardrail.yaml";

	private static final String GUARDRAIL_CN_YAML = "dsl/guardrail-cn.yaml";

	private final GuardrailEngine engine;

	private final GuardrailEngine engineCn;

	public GuardrailController() {
		try {
			this.engine = Guardrails.fromYamlResource(GUARDRAIL_YAML);
			this.engineCn = Guardrails.fromYamlResource(GUARDRAIL_CN_YAML);
		}
		catch (IOException e) {
			throw new RuntimeException(e);
		}
	}

	@GetMapping("/guardrail")
	public GuardrailDecision guardrail(@RequestParam(name = "content",
			defaultValue = "Hi team, please contact me at john.doe@example.com or call 13812345678 if you have questions.\n"
					+ "Looking forward to our meeting tomorrow.") String content) {
		Assert.hasText(content, "Content can not be empty");
		return engine.evaluate(content);
	}

	@GetMapping("/guardrail-cn")
	public GuardrailDecision guardrailCn(@RequestParam(name = "content",
			defaultValue = "你好，如果有问题可以发邮件到 zhangsan@test.com，\n" + "或者拨打 13988886666 联系我，谢谢。") String content) {
		Assert.hasText(content, "Content can not be empty");
		return engineCn.evaluate(content);
	}

}
