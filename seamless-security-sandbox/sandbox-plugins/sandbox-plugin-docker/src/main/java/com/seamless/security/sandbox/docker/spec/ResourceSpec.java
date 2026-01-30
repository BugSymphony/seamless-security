package com.seamless.security.sandbox.docker.spec;

/**
 * 资源限制
 *
 * @param cpu cpu核数限制
 * @param memory 内存限制，单位字节
 * @author William Qin
 */
public record ResourceSpec(long cpu, long memory) {

	public static ResourceSpec none() {
		return new ResourceSpec(0, 0);
	}

	public static ResourceSpec of(int cpu, long memory) {
		return new ResourceSpec(cpu, memory);
	}

}