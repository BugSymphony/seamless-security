package com.seamless.security.guardrail.core.engine;

import java.time.Duration;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.seamless.security.guardrail.api.detector.Detector;
import com.seamless.security.guardrail.api.detector.DetectorContext;
import com.seamless.security.guardrail.api.detector.DetectorResult;
import com.seamless.security.guardrail.api.engine.GuardrailDecision;
import com.seamless.security.guardrail.api.engine.GuardrailEngine;
import com.seamless.security.guardrail.api.engine.GuardrailRequest;
import com.seamless.security.guardrail.api.model.DecisionEvidence;
import com.seamless.security.guardrail.api.model.Severity;
import com.seamless.security.guardrail.api.pipeline.DecisionTransformer;
import com.seamless.security.guardrail.api.pipeline.InputNormalizer;
import com.seamless.security.guardrail.core.context.GuardrailContext;
import com.seamless.security.guardrail.core.detector.DetectorContextBuilder;
import com.seamless.security.guardrail.core.engine.lifecycle.EngineLifecycle;
import com.seamless.security.guardrail.core.engine.lifecycle.EnginePhase;
import com.seamless.security.guardrail.core.risk.adjudicator.Adjudicator;
import com.seamless.security.guardrail.core.risk.adjudicator.DecisionOutcome;
import com.seamless.security.guardrail.core.risk.aggregator.AggregateScore;
import com.seamless.security.guardrail.core.risk.aggregator.ScoreAggregator;
import com.seamless.security.guardrail.core.risk.scorer.DetectorScore;
import com.seamless.security.guardrail.core.risk.scorer.DetectorScorer;
import com.seamless.security.guardrail.core.util.CollectionUtils;

/**
 * 默认的 Guardrail 引擎
 *
 * @author William Qin
 **/
public class DefaultGuardrailEngine implements GuardrailEngine {

	private static final Logger logger = LoggerFactory.getLogger(DefaultGuardrailEngine.class);

	// ===== pipeline =====

	/**
	 * 输入标准化器
	 */
	private final List<InputNormalizer> normalizers;

	/**
	 * 检测器
	 */
	private final List<Detector> detectors;

	/**
	 * 决策转换器
	 */
	private final List<DecisionTransformer> transformers;

	/**
	 * 短路等级阈值
	 */
	private final Severity rejectSeverityThreshold;

	/**
	 * 最终结果中评分证据是否擦除
	 */
	private final boolean eraseEvidence;

	// ===== risk =====

	/**
	 * 评分聚合器
	 */
	private final ScoreAggregator scoreAggregator;

	/**
	 * 仲裁器
	 */
	private final Adjudicator adjudicator;

	/**
	 * 检测器评分器
	 */
	private final Map<String, DetectorScorer> detectorScorers;

	/**
	 * 默认的检测器评分器
	 */
	private final DetectorScorer defaultDetectorScorer;

	// ===== lifecycle =====
	private final List<EngineLifecycle> lifecycles;

	// ===== parallel =====

	/**
	 * 是否并行执行检测
	 */
	private final boolean parallel;

	/**
	 * 检测超时时间
	 */
	private final ExecutorService executor;

	/**
	 * 检测超时
	 */
	private final Duration detectTimeout;

	private DefaultGuardrailEngine(Builder builder) {
		this.normalizers = builder.normalizers;
		this.detectors = builder.detectors;
		this.transformers = builder.transformers;
		this.rejectSeverityThreshold = builder.rejectSeverityThreshold;
		this.eraseEvidence = builder.eraseEvidence;
		this.scoreAggregator = builder.scoreAggregator;
		this.adjudicator = builder.adjudicator;
		this.detectorScorers = builder.detectorScorers;
		this.defaultDetectorScorer = builder.defaultDetectorScorer;
		this.lifecycles = builder.lifecycles;
		this.parallel = builder.parallel;
		this.executor = builder.executor;
		this.detectTimeout = builder.detectTimeout;
	}

	@Override
	public GuardrailDecision evaluate(GuardrailRequest request) {

		GuardrailContext ctx = new GuardrailContext(request);
		ctx.setPhase(EnginePhase.INIT);
		notifyStart(ctx);

		try {
			ctx.setPhase(EnginePhase.NORMALIZE);
			normalize(ctx);

			ctx.setPhase(EnginePhase.DETECT);
			List<DetectorScore> detectorScores = detect(ctx);

			ctx.setPhase(EnginePhase.AGGREGATE);
			AggregateScore aggregateScore = aggregate(ctx, detectorScores);

			ctx.setPhase(EnginePhase.ADJUDICATE);
			DecisionOutcome decisionOutcome = adjudicate(ctx, aggregateScore);

			ctx.setPhase(EnginePhase.TRANSFORM);
			GuardrailDecision guardrailDecision = buildResult(ctx, decisionOutcome);
			guardrailDecision = transform(guardrailDecision);

			ctx.setPhase(EnginePhase.COMPLETE);
			notifyComplete(ctx);

			if (eraseEvidence) {
				guardrailDecision.setEvidences(null);
			}
			return guardrailDecision;

		}
		catch (Exception ex) {
			ctx.setPhase(EnginePhase.ERROR);
			notifyError(ex, ctx);
			throw ex;
		}
	}

	/**
	 * 输入标准化 / 预处理
	 * @param context 引擎上下文
	 */
	protected void normalize(GuardrailContext context) {
		if (CollectionUtils.isEmpty(normalizers)) {
			return;
		}

		Object input = context.getInput();
		for (InputNormalizer normalizer : normalizers) {
			input = normalizer.normalize(input);
			if (input == null) {
				throw new IllegalStateException("InputNormalizer returned null: " + normalizer);
			}
		}
		context.setInput(input);
	}

	/**
	 * 检测并评分
	 * @param context 引擎上下文
	 * @return 检测结果
	 */
	protected List<DetectorScore> detect(GuardrailContext context) {

		if (CollectionUtils.isEmpty(detectors)) {
			return Collections.emptyList();
		}

		return parallel ? doParallelDetect(context) : doDetect(context);
	}

	/**
	 * 综合评分
	 * @param ctx 引擎上下文
	 * @param detectorScores 检测结果
	 * @return 评分结果
	 */
	protected AggregateScore aggregate(GuardrailContext ctx, List<DetectorScore> detectorScores) {
		return CollectionUtils.isEmpty(detectorScores) ? AggregateScore.safe()
				: scoreAggregator.aggregate((detectorScores));
	}

	/**
	 * 判断结果
	 * @param ctx 引擎上下文
	 * @param aggregateScore 评分结果
	 * @return 判断结果
	 */
	protected DecisionOutcome adjudicate(GuardrailContext ctx, AggregateScore aggregateScore) {
		return aggregateScore != null ? adjudicator.adjudicate(aggregateScore) : DecisionOutcome.allow();
	}

	/**
	 * 转换结果
	 * @param guardrailDecision 引擎结果
	 * @return 转换结果
	 */
	private GuardrailDecision transform(GuardrailDecision guardrailDecision) {
		if (CollectionUtils.isEmpty(transformers)) {
			return guardrailDecision;
		}

		for (DecisionTransformer transformer : transformers) {
			if (transformer.shouldTransform(guardrailDecision)) {
				guardrailDecision = transformer.transform(guardrailDecision);
			}
		}
		return guardrailDecision;
	}

	/**
	 * 是否应该短路
	 * @param detectorScore 检测结果
	 * @return 是否应该短路
	 */
	protected boolean shouldShortCircuit(DetectorScore detectorScore) {
		if (rejectSeverityThreshold == null || detectorScore.severity().ordinal() < rejectSeverityThreshold.ordinal()) {
			return false;
		}
		return true;
	}

	protected List<DetectorScore> doDetect(GuardrailContext context) {

		List<DetectorScore> scores = new ArrayList<>(detectors.size());

		for (Detector detector : detectors) {
			try {
				DetectorScore score = detecting(detector, context);
				scores.add(score);

				if (shouldShortCircuit(score)) {
					logger.debug("Short-circuit triggered by detector={}", detector.getId());
					break;
				}
			}
			catch (Exception ex) {
				logger.error("Detector {} failed.", detector.getId(), ex);
			}
		}

		return scores;
	}

	protected List<DetectorScore> doParallelDetect(GuardrailContext context) {

		List<CompletableFuture<DetectorScore>> futures = new ArrayList<>();
		List<DetectorScore> scores = Collections.synchronizedList(new ArrayList<>(detectors.size()));

		AtomicBoolean shortCircuited = new AtomicBoolean(false);

		for (Detector detector : detectors) {
			CompletableFuture<DetectorScore> future = CompletableFuture.supplyAsync(() -> {
				try {
					return detecting(detector, context);
				}
				catch (Exception ex) {
					logger.error("Detector {} failed.", detector.getId(), ex);
					// 只要有一个 future 异常，allOf 就异常完成
					return null;
				}
			}, executor).whenComplete((score, ex) -> {
				if (ex != null || score == null) {
					return;
				}

				if (shortCircuited.get()) {
					return;
				}

				scores.add(score);

				if (shouldShortCircuit(score) && shortCircuited.compareAndSet(false, true)) {
					cancelRemaining(futures);
				}
			});
			futures.add(future);
		}

		CompletableFuture<Void> all = CompletableFuture.allOf(futures.toArray(new CompletableFuture[0]));

		try {
			all.get(detectTimeout.toMillis(), TimeUnit.MILLISECONDS);
		}
		catch (TimeoutException e) {
			logger.error("Parallel detect timeout.");
			cancelRemaining(futures);
		}
		catch (Exception e) {
			logger.error("Parallel detect execution error.", e);
		}

		return scores;
	}

	private DetectorScore detecting(Detector detector, GuardrailContext context) {
		DetectorContext detectorContext = DetectorContextBuilder.of().guardrailContext(context).build();
		DetectorResult detectorResult = detector.detect(detectorContext);
		return getDetectorScorer(detector).score(detectorResult);
	}

	protected void cancelRemaining(List<CompletableFuture<DetectorScore>> futures) {
		for (CompletableFuture<?> f : futures) {
			if (!f.isDone()) {
				f.cancel(true);
			}
		}
	}

	private GuardrailDecision buildResult(GuardrailContext ctx, DecisionOutcome decisionOutcome) {
		if (decisionOutcome == null) {
			return GuardrailDecision.allow();
		}

		AggregateScore aggregateScore = decisionOutcome.score();
		if (aggregateScore == null) {
			return GuardrailDecision.builder().decision(decisionOutcome.decisionType()).build();
		}

		List<DecisionEvidence> evidences = Optional.ofNullable(aggregateScore.detectorScores())
			.map(detectorScores -> detectorScores.stream()
				.map(score -> DecisionEvidence.of(score.getDetectorId(), score.score(), score.severity(),
						score.getHits()))
				.collect(Collectors.toList()))
			.orElse(Collections.emptyList());

		return GuardrailDecision.builder()
			.decision(decisionOutcome.decisionType())
			.severity(aggregateScore.highestSeverity())
			.riskScore(aggregateScore.score())
			.evidences(evidences)
			.rawPayload(ctx.getRawInput())
			.payload(ctx.getInput())
			.build();
	}

	protected DetectorScorer getDetectorScorer(Detector detector) {
		DetectorScorer detectorScorer = (detectorScorers == null) ? defaultDetectorScorer
				: detectorScorers.getOrDefault(detector.getId(), defaultDetectorScorer);
		if (detectorScorer == null)
			throw new IllegalStateException("DetectorScorer cannot be null.");
		return detectorScorer;
	}

	// ----------------------------------------------------------------------
	// lifecycle
	// ----------------------------------------------------------------------

	private void notifyStart(GuardrailContext ctx) {
		if (lifecycles == null || lifecycles.isEmpty()) {
			return;
		}
		for (EngineLifecycle l : lifecycles) {
			try {
				l.onStart(ctx);
			}
			catch (Throwable ignore) {
				// swallow
			}
		}
	}

	private void notifyComplete(GuardrailContext ctx) {
		if (lifecycles == null || lifecycles.isEmpty()) {
			return;
		}
		for (EngineLifecycle l : lifecycles) {
			try {
				l.onComplete(ctx);
			}
			catch (Throwable ignore) {
				// swallow
			}
		}
	}

	private void notifyError(Exception ex, GuardrailContext ctx) {
		if (lifecycles == null || lifecycles.isEmpty()) {
			return;
		}

		for (EngineLifecycle l : lifecycles) {
			try {
				l.onError(ex, ctx);
			}
			catch (Throwable ignore) {
				// swallow
			}
		}
	}

	// -----------------------------------------------------------------------
	// builder
	// -----------------------------------------------------------------------

	public static Builder builder() {
		return new Builder();
	}

	public static class Builder {

		private List<InputNormalizer> normalizers;

		private List<Detector> detectors;

		private List<DecisionTransformer> transformers;

		private Severity rejectSeverityThreshold = Severity.CRITICAL;

		private boolean eraseEvidence;

		private ScoreAggregator scoreAggregator;

		private Adjudicator adjudicator;

		private Map<String, DetectorScorer> detectorScorers;

		private DetectorScorer defaultDetectorScorer;

		private List<EngineLifecycle> lifecycles;

		private boolean parallel = false;

		private ExecutorService executor;

		private Duration detectTimeout = Duration.ofSeconds(3);

		public Builder normalizers(List<InputNormalizer> normalizers) {
			this.normalizers = normalizers;
			return this;
		}

		public Builder detectors(List<Detector> detectors) {
			this.detectors = detectors;
			return this;
		}

		public Builder transformers(List<DecisionTransformer> transformers) {
			this.transformers = transformers;
			return this;
		}

		public Builder rejectSeverityThreshold(Severity rejectSeverityThreshold) {
			this.rejectSeverityThreshold = rejectSeverityThreshold;
			return this;
		}

		public Builder eraseEvidence(boolean eraseEvidence) {
			this.eraseEvidence = eraseEvidence;
			return this;
		}

		public Builder scoreAggregator(ScoreAggregator scoreAggregator) {
			this.scoreAggregator = scoreAggregator;
			return this;
		}

		public Builder adjudicator(Adjudicator adjudicator) {
			this.adjudicator = adjudicator;
			return this;
		}

		public Builder detectorScorers(Map<String, DetectorScorer> detectorScorers) {
			this.detectorScorers = detectorScorers;
			return this;
		}

		public Builder defaultDetectorScorer(DetectorScorer defaultDetectorScorer) {
			this.defaultDetectorScorer = defaultDetectorScorer;
			return this;
		}

		public Builder lifecycles(List<EngineLifecycle> lifecycles) {
			this.lifecycles = lifecycles;
			return this;
		}

		public Builder parallel(boolean parallel) {
			this.parallel = parallel;
			return this;
		}

		public Builder executor(ExecutorService executor) {
			this.executor = executor;
			return this;
		}

		public Builder detectTimeout(Duration detectTimeout) {
			this.detectTimeout = detectTimeout;
			return this;
		}

		public DefaultGuardrailEngine build() {
			return new DefaultGuardrailEngine(this);
		}

	}

}
