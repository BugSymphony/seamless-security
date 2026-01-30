package com.seamless.security.guardrail.dsl.spec.engine;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

/**
 * 检测执行配置
 *
 * @author William Qin
 **/
@Getter
@Setter
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class ExecutionSpec {

	/**
	 * 是否并行执行检测
	 */
	private boolean parallel = false;

	/**
	 * 检测超时时间 单位毫秒
	 */
	private long timeout = 3000;

	/**
	 * 检测线程池大小
	 */
	private int max = 5;

	/**
	 * 检测线程池最小空闲线程数
	 */
	private int minSpare = 2;

}
