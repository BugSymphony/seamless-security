package com.seamless.security.guardrail.core.detector;

import com.seamless.security.guardrail.api.detector.Detector;
import com.seamless.security.guardrail.core.util.StringUtils;

/**
 * 抽象检测器
 *
 * @author William Qin
 **/
public abstract class AbstractDetector implements Detector {

	protected String id;

	public AbstractDetector(String id) {
		this.id = id;
	}

	@Override
	public void setId(String id) {
		this.id = id;
	}

	@Override
	public String getId() {
		return StringUtils.hasLength(id) ? id : getClass().getName() + "@" + Integer.toHexString(hashCode());
	}

}
