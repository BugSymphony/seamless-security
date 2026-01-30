package com.seamless.security.sandbox.core.provider;

import com.seamless.security.sandbox.core.SandboxPool;
import com.seamless.security.sandbox.core.spec.SandboxSpec;

/**
 * 池化沙箱提供商
 *
 * @author William Qin
 **/
public interface SandboxPoolProvider<T extends SandboxPool, S extends SandboxSpec> extends Provider<T, S> {

}