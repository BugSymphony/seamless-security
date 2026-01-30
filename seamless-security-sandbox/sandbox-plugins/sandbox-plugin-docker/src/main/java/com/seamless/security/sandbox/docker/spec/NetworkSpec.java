package com.seamless.security.sandbox.docker.spec;

/**
 * 网络配置
 *
 * @param network 网络名称
 * @author William Qin
 */
public record NetworkSpec(String network) {

	public static NetworkSpec defaultNetwork() {
		return new NetworkSpec("bridge");
	}

	public static NetworkSpec hostNetwork() {
		return new NetworkSpec("host");
	}

	public static NetworkSpec overlayNetwork() {
		return new NetworkSpec("overlay");
	}

	public static NetworkSpec of(String network) {
		return new NetworkSpec(network);
	}
}