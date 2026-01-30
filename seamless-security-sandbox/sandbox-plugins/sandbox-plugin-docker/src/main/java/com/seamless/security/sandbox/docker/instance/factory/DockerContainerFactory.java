package com.seamless.security.sandbox.docker.instance.factory;

import com.seamless.security.sandbox.docker.instance.ContainerInstance;
import com.seamless.security.sandbox.docker.spec.DockerSandboxSpec;

/**
 * Docker 容器工厂。
 *
 * @author William Qin
 **/
public interface DockerContainerFactory {

	/**
	 * 创建容器实例。
	 * @param spec 沙箱规范
	 * @return 沙箱实例
	 */
	ContainerInstance createInstance(DockerSandboxSpec spec) throws Exception;

}
