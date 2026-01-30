package com.seamless.security.guardrail.dsl.spec;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

import com.seamless.security.guardrail.api.model.Severity;
import com.seamless.security.guardrail.dsl.spec.engine.AdjudicatorSpec;
import com.seamless.security.guardrail.dsl.spec.engine.DetectorScorerSpec;
import com.seamless.security.guardrail.dsl.spec.engine.ExecutionSpec;
import com.seamless.security.guardrail.dsl.spec.engine.ScoreAggregatorSpec;
import com.seamless.security.guardrail.dsl.spec.engine.SeverityScoreSpec;

/**
 * 引擎配置
 *
 * @author William Qin
 **/
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@ToString
public class EngineSpec {

	/**
	 * 执行配置
	 */
	private ExecutionSpec execution = new ExecutionSpec();

	/**
	 * 严重度配置
	 */
	private SeverityScoreSpec severityConfig = new SeverityScoreSpec();

	/**
	 * 评分聚合器配置
	 */
	private ScoreAggregatorSpec scoreAggregator = new ScoreAggregatorSpec();

	/**
	 * 仲裁器配置
	 */
	private AdjudicatorSpec adjudicator = new AdjudicatorSpec();

	/**
	 * 检测器评分配置
	 */
	private DetectorScorerSpec detectorScorer = new DetectorScorerSpec();

	/**
	 * 短路等级阈值
	 */
	private Severity rejectSeverityThreshold = Severity.CRITICAL;

	/**
	 * 最终结果中评分证据是否擦除
	 */
	private boolean eraseEvidence;

}
