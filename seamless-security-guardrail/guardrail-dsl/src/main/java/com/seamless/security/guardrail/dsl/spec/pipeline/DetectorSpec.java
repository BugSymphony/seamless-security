package com.seamless.security.guardrail.dsl.spec.pipeline;

import java.util.Map;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import com.seamless.security.guardrail.dsl.spec.ConfigSpec;

/**
 * 检测器规范对象
 *
 * @author William Qin
 **/
@Getter
@Setter
@ToString(callSuper = true)
public class DetectorSpec extends ConfigSpec {

	/**
	 * 检测器类型
	 */
	private String type;

	/**
	 * 检测器库
	 */
	private String library;

	public DetectorSpec(String name, String type, String library, Map<String, Object> config) {
		super(name, config);
		this.type = type;
		this.library = library;
	}

	public DetectorSpec() {
	}

}
