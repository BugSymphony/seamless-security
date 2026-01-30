package com.seamless.security.guardrail.dsl.spec;

import java.util.Map;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import com.seamless.security.guardrail.api.prohibited.ProhibitedSource;

/**
 * 违规库 Spec 规范对象
 *
 * @author William Qin
 **/
@Getter
@Setter
@ToString(callSuper = true)
public class ProhibitedLibrarySpec extends ConfigSpec {

	/**
	 * 源类型
	 */
	private ProhibitedSource source;

	public ProhibitedLibrarySpec(String name, ProhibitedSource source, Map<String, Object> config) {
		super(name, config);
		this.source = source;
	}

	public ProhibitedLibrarySpec() {
	}

}
