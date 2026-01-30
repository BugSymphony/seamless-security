/*
 * Copyright 2026 William Qin
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 */

package com.seamless.security.guardrail.api.engine;

/**
 * 安全评估引擎
 *
 * @author William Qin
 **/
public interface GuardrailEngine {

	/**
	 * 执行完整安全评估链路
	 * @param request 安全评估请求
	 * @return 安全评估结果
	 */
	GuardrailDecision evaluate(GuardrailRequest request);

	/**
	 * 执行完整安全评估链路
	 * @param payload 待评估数据
	 * @return 安全评估结果
	 */
	default GuardrailDecision evaluate(Object payload) {
		return evaluate(GuardrailRequest.of(payload));
	}

}
