package com.seamless.security.sample.travel.service;

import java.nio.charset.StandardCharsets;

import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;
import org.springframework.util.StreamUtils;

import com.seamless.security.identity.core.support.utils.JsonUtils;
import com.seamless.security.sample.travel.model.BudgetInput;
import com.seamless.security.sample.travel.model.BudgetResult;
import com.seamless.security.sandbox.core.ExecutionResult;
import com.seamless.security.sandbox.core.Sandbox;
import com.seamless.security.sandbox.spring.annotation.SandboxResource;
import com.seamless.security.sandbox.spring.annotation.Sandboxed;

/**
 * @author William Qin
 **/
@Service
public class BudgetService {

	@SandboxResource(pool = "python")
	private Sandbox sandbox;

	@Sandboxed
	public BudgetResult calculateBudget(BudgetInput input) throws Exception {

		String pythonCode = generateBudgetPythonScript(input);

		sandbox.execute("bash", "-c", "cat > /tmp/budget.py << 'EOF'\n" + pythonCode + "\nEOF");

		ExecutionResult result = sandbox.execute("python3", "/tmp/budget.py");

		return JsonUtils.toObject(result.stdout(), BudgetResult.class);
	}

	public String generateBudgetPythonScript(BudgetInput input) throws Exception {
		ClassPathResource resource = new ClassPathResource("python/budget_template.py");
		String pythonTemplate = StreamUtils.copyToString(resource.getInputStream(), StandardCharsets.UTF_8);

		return pythonTemplate.replace("{{days}}", String.valueOf(input.getDays()))
			.replace("{{people}}", String.valueOf(input.getPeople()))
			.replace("{{hotel_per_night}}", String.valueOf(input.getHotelPerNight()))
			.replace("{{food_per_day_per_person}}", String.valueOf(input.getFoodPerDayPerPerson()))
			.replace("{{transportation}}", String.valueOf(input.getTransportation()))
			.replace("{{tickets}}", JsonUtils.toJson(input.getTickets()));
	}

}
