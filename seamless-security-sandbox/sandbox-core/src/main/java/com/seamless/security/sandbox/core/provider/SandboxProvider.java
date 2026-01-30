package com.seamless.security.sandbox.core.provider;

import com.seamless.security.sandbox.core.Sandbox;
import com.seamless.security.sandbox.core.spec.SandboxSpec;
import com.seamless.security.sandbox.core.SandboxType;

/**
 * 单个沙箱实例创建提供商，主要用于具体类型的沙箱创建。
 *
 * @author William Qin
 **/
public interface SandboxProvider<T extends Sandbox, S extends SandboxSpec> extends Provider<T, S> {

}