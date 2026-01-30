package com.seamless.security.guardrail.dsl.assembler;

import java.time.Duration;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

import com.seamless.security.guardrail.api.detector.Detector;
import com.seamless.security.guardrail.api.engine.GuardrailEngine;
import com.seamless.security.guardrail.api.pipeline.DecisionTransformer;
import com.seamless.security.guardrail.api.pipeline.InputNormalizer;
import com.seamless.security.guardrail.api.prohibited.ProhibitedLibrary;
import com.seamless.security.guardrail.core.engine.DefaultGuardrailEngine;
import com.seamless.security.guardrail.core.risk.adjudicator.AdjudicationPolicy;
import com.seamless.security.guardrail.core.risk.adjudicator.Adjudicator;
import com.seamless.security.guardrail.core.risk.adjudicator.PolicyAdjudicator;
import com.seamless.security.guardrail.core.risk.aggregator.DefaultScoreAggregator;
import com.seamless.security.guardrail.core.risk.aggregator.ScoreAggregator;
import com.seamless.security.guardrail.core.risk.model.RiskModel;
import com.seamless.security.guardrail.core.risk.model.impl.DecreasingCumulativeRiskModel;
import com.seamless.security.guardrail.core.risk.model.impl.WeightedSigmoidRiskModel;
import com.seamless.security.guardrail.core.risk.scorer.DefaultDetectorScorer;
import com.seamless.security.guardrail.core.risk.scorer.DetectorScorer;
import com.seamless.security.guardrail.core.risk.severity.DefaultSeverityScoreProvider;
import com.seamless.security.guardrail.core.risk.severity.SeverityScoreProvider;
import com.seamless.security.guardrail.core.util.Assert;
import com.seamless.security.guardrail.core.util.CollectionUtils;
import com.seamless.security.guardrail.core.util.StringUtils;
import com.seamless.security.guardrail.dsl.resolver.impl.DecisionTransformerResolver;
import com.seamless.security.guardrail.dsl.resolver.impl.DetectorResolver;
import com.seamless.security.guardrail.dsl.resolver.impl.InputNormalizerResolver;
import com.seamless.security.guardrail.dsl.resolver.impl.ProhibitedLibraryResolver;
import com.seamless.security.guardrail.dsl.spec.*;
import com.seamless.security.guardrail.dsl.spec.engine.AdjudicatorSpec;
import com.seamless.security.guardrail.dsl.spec.engine.DetectorScorerSpec;
import com.seamless.security.guardrail.dsl.spec.engine.ExecutionSpec;
import com.seamless.security.guardrail.dsl.spec.engine.RiskModelSpec;
import com.seamless.security.guardrail.dsl.spec.engine.ScoreAggregatorSpec;
import com.seamless.security.guardrail.dsl.spec.engine.SeverityScoreSpec;
import com.seamless.security.guardrail.dsl.spec.pipeline.DecisionTransformerSpec;
import com.seamless.security.guardrail.dsl.spec.pipeline.DetectorSpec;
import com.seamless.security.guardrail.dsl.spec.pipeline.InputNormalizerSpec;

/**
 * GuardrailEngine 装配器
 * <p>
 * 职责：
 * <ul>
 * <li>将 Guardrail DSL（Spec）转换为可运行的 GuardrailEngine</li>
 * <li>通过 Resolver + SPI 机制解析各类组件</li>
 * <li>对业务使用者屏蔽底层构造与实现细节</li>
 * </ul>
 * </p>
 *
 * @author William Qin
 **/
public class GuardrailEngineAssembler {

	private final InputNormalizerResolver normalizerResolver;

	private final DetectorResolver detectorResolver;

	private final DecisionTransformerResolver transformerResolver;

	private final ProhibitedLibraryResolver prohibitedLibraryResolver;

	public GuardrailEngineAssembler(InputNormalizerResolver normalizerResolver, DetectorResolver detectorResolver,
			DecisionTransformerResolver transformerResolver, ProhibitedLibraryResolver prohibitedLibraryResolver) {
		this.normalizerResolver = normalizerResolver;
		this.detectorResolver = detectorResolver;
		this.transformerResolver = transformerResolver;
		this.prohibitedLibraryResolver = prohibitedLibraryResolver;
	}

	/**
	 * 根据 DSL Spec 装配 GuardrailEngine
	 * @param spec DSL Spec
	 * @return GuardrailEngine 对象
	 */
	public GuardrailEngine assemble(GuardrailSpec spec) {
		Assert.notNull(spec, "GuardrailSpec must not be null");
		Assert.notNull(spec.getPipeline(), "Pipeline must not be null");

		DefaultGuardrailEngine.Builder builder = DefaultGuardrailEngine.builder();
		AssemblyContext context = new AssemblyContext();

		configureEngine(builder, context, spec.getEngine());

		configureResource(builder, context, spec.getResources());

		configurePipeline(builder, context, spec.getPipeline());

		return builder.build();
	}

	/**
	 * 引擎平台配置
	 * @param builder 构造器
	 * @param context 构建上下文
	 * @param engineSpec 引擎配置
	 */
	protected void configureEngine(DefaultGuardrailEngine.Builder builder, AssemblyContext context,
			EngineSpec engineSpec) {
		if (engineSpec == null) {
			engineSpec = new EngineSpec();
		}

		applyExecution(builder, context, engineSpec.getExecution());

		applyDetectorScorer(builder, context, engineSpec.getDetectorScorer(), engineSpec.getSeverityConfig());

		applyAggregator(builder, context, engineSpec.getScoreAggregator());

		applyAdjudicator(builder, context, engineSpec.getAdjudicator());
	}

	/**
	 * 资源组件配置
	 * @param builder 引擎构建器
	 * @param context 检测器装配上下文
	 * @param resources 资源组件配置
	 */
	protected void configureResource(DefaultGuardrailEngine.Builder builder, AssemblyContext context,
			List<ProhibitedLibrarySpec> resources) {

		List<ProhibitedLibrary> libraries = resolveLibraries(resources, context);
		if (CollectionUtils.isNotEmpty(libraries)) {
			context.putLibraries(libraries);
		}
	}

	/**
	 * 业务组件配置
	 * @param builder 构造器
	 * @param context 构建上下文
	 * @param pipeline 业务组件配置
	 */
	protected void configurePipeline(DefaultGuardrailEngine.Builder builder, AssemblyContext context,
			PipelineSpec pipeline) {

		List<InputNormalizer> normalizers = resolveNormalizers(pipeline.getNormalizers(), context);
		if (CollectionUtils.isNotEmpty(normalizers)) {
			builder.normalizers(normalizers);
		}

		List<Detector> detectors = resolveDetectors(pipeline.getDetectors(), context);
		if (CollectionUtils.isNotEmpty(detectors)) {
			builder.detectors(detectors);
		}

		List<DecisionTransformer> transformers = resolveTransformers(pipeline.getTransformers(), context);
		if (CollectionUtils.isNotEmpty(transformers)) {
			builder.transformers(transformers);
		}
	}

	// =====================================================
	// apply engine
	// =====================================================

	protected void applyExecution(DefaultGuardrailEngine.Builder builder, AssemblyContext context,
			ExecutionSpec execution) {
		if (execution == null) {
			execution = new ExecutionSpec();
		}

		boolean parallel = execution.isParallel();
		ExecutorService executor = parallel
				? new ThreadPoolExecutor(execution.getMinSpare(), execution.getMax(), 0L, TimeUnit.MILLISECONDS,
						new LinkedBlockingQueue<>(), r -> new Thread(r, "Guardrail-Thread-" + r.hashCode()))
				: null;
		builder.parallel(parallel).executor(executor).detectTimeout(Duration.ofMillis(execution.getTimeout()));
	}

	protected void applyDetectorScorer(DefaultGuardrailEngine.Builder builder, AssemblyContext context,
			DetectorScorerSpec detectorScorerSpec, SeverityScoreSpec severityScoreSpec) {
		detectorScorerSpec = detectorScorerSpec != null ? detectorScorerSpec : new DetectorScorerSpec();
		severityScoreSpec = severityScoreSpec != null ? severityScoreSpec : new SeverityScoreSpec();

		SeverityScoreProvider severityScoreProvider = new DefaultSeverityScoreProvider(severityScoreSpec.toMap());

		// 默认检测器评分 -> TODO: 后续增加多检测器
		RiskModelSpec riskModelSpec = detectorScorerSpec.getRiskModel();
		RiskModel defaultRiskModel = new WeightedSigmoidRiskModel(riskModelSpec.require("k", Double.class),
				riskModelSpec.require("theta", Double.class), riskModelSpec.require("maxRaw", Double.class));
		DetectorScorer defaultDetectorScorer = new DefaultDetectorScorer(defaultRiskModel, severityScoreProvider);
		builder.defaultDetectorScorer(defaultDetectorScorer);
	}

	protected void applyAggregator(DefaultGuardrailEngine.Builder builder, AssemblyContext context,
			ScoreAggregatorSpec scoreAggregatorSpec) {
		if (scoreAggregatorSpec == null) {
			scoreAggregatorSpec = new ScoreAggregatorSpec();
		}

		RiskModelSpec riskModelSpec = scoreAggregatorSpec.getRiskModel();
		RiskModel riskModel = new DecreasingCumulativeRiskModel(riskModelSpec.require("decayFactor", Double.class),
				riskModelSpec.require("maxRaw", Double.class));

		ScoreAggregator scoreAggregator = new DefaultScoreAggregator(riskModel,
				scoreAggregatorSpec.getDetectorWeights());
		builder.scoreAggregator(scoreAggregator);
	}

	protected void applyAdjudicator(DefaultGuardrailEngine.Builder builder, AssemblyContext context,
			AdjudicatorSpec adjudicatorSpec) {
		if (adjudicatorSpec == null) {
			adjudicatorSpec = new AdjudicatorSpec();
		}

		AdjudicationPolicy adjudicationPolicy = new AdjudicationPolicy();
		adjudicationPolicy.setRedLineEnabled(adjudicatorSpec.isRedLineEnabled());
		adjudicationPolicy.setRedLineDecision(adjudicatorSpec.getRedLineDecision());
		adjudicationPolicy.setSeverityDecisions(adjudicatorSpec.getSeverityDecisions());
		adjudicationPolicy.setDefaultDecision(adjudicatorSpec.getDefaultDecision());
		adjudicationPolicy.setScoreRules(adjudicatorSpec.toScoreRules());
		Adjudicator adjudicator = new PolicyAdjudicator(adjudicationPolicy);
		builder.adjudicator(adjudicator);
	}

	// =====================================================
	// Resolver
	// =====================================================

	protected List<InputNormalizer> resolveNormalizers(List<InputNormalizerSpec> specs, AssemblyContext context) {

		if (CollectionUtils.isEmpty(specs)) {
			return Collections.emptyList();
		}

		List<InputNormalizer> result = new ArrayList<>();
		for (InputNormalizerSpec spec : specs) {
			result.add(normalizerResolver.resolve(spec, context));
		}
		return result;
	}

	protected List<Detector> resolveDetectors(List<DetectorSpec> specs, AssemblyContext context) {

		// Assert.notEmpty(specs, "At least one detector must be configured");

		List<Detector> result = new ArrayList<>();
		for (DetectorSpec spec : specs) {
			Detector detector = detectorResolver.resolve(spec, context);
			String library = spec.getLibrary();
			if (StringUtils.hasText(library)) {
				detector.setProhibitedLibrary(context.getLibrary(library));
			}
			result.add(detector);
		}
		return result;
	}

	protected List<DecisionTransformer> resolveTransformers(List<DecisionTransformerSpec> specs,
			AssemblyContext context) {

		if (CollectionUtils.isEmpty(specs)) {
			return Collections.emptyList();
		}

		List<DecisionTransformer> result = new ArrayList<>();
		for (DecisionTransformerSpec spec : specs) {
			result.add(transformerResolver.resolve(spec, context));
		}
		return result;
	}

	protected List<ProhibitedLibrary> resolveLibraries(List<ProhibitedLibrarySpec> resources, AssemblyContext context) {
		if (CollectionUtils.isEmpty(resources)) {
			return Collections.emptyList();
		}
		// 应该改为懒加载方式
		return resources.stream()
			.map(resource -> prohibitedLibraryResolver.resolve(resource, context))
			.collect(Collectors.toList());
	}

}
