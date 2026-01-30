package com.seamless.security.sandbox.spring;

import java.util.List;

import org.springframework.boot.context.properties.ConfigurationProperties;

import com.seamless.security.sandbox.docker.spec.DockerSandboxSpec;
import com.seamless.security.sandbox.local.LocalSandboxSpec;

/**
 * 沙箱属性配置
 *
 * @author William Qin
 **/

@ConfigurationProperties(prefix = "seamless.sandbox")
public class SandboxProperties {

	private boolean enabled = true;

	private List<DockerSandboxSpec> docker;

	private List<LocalSandboxSpec> local;

	public boolean isEnabled() {
		return enabled;
	}

	public void setEnabled(boolean enabled) {
		this.enabled = enabled;
	}

	public List<DockerSandboxSpec> getDocker() {
		return docker;
	}

	public void setDocker(List<DockerSandboxSpec> docker) {
		this.docker = docker;
	}

	public List<LocalSandboxSpec> getLocal() {
		return local;
	}

	public void setLocal(List<LocalSandboxSpec> local) {
		this.local = local;
	}

}
