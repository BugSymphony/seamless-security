package com.seamless.security.guardrail.core.util;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.OptionalDouble;

/**
 * ScoreUtils - 一组用于把原始 rule 输出映射、归一与合并的工具函数。
 *
 * @author William Qin
 */
public class ScoreUtils {

	private ScoreUtils() {
	}

	/** -------------------- 基础工具 -------------------- */

	/**
	 * 把任意 double 安全地约束到 [0,1]
	 */
	public static double clamp(double v) {
		if (Double.isNaN(v) || Double.isInfinite(v))
			return 0.0;
		if (v < 0.0)
			return 0.0;
		if (v > 1.0)
			return 1.0;
		return v;
	}

	/**
	 * Sigmoid 函数
	 */
	public static double sigmoid(double x) {
		// 防止 overflow：对大负数/大正数稳定处理
		if (x >= 40.0)
			return 1.0;
		if (x <= -40.0)
			return 0.0;
		return 1.0 / (1.0 + Math.exp(-x));
	}

	/**
	 * Platt scaling: 把任意数值 x 映射为 0..1 概率 使用场景：logit 或 raw model score 的概率校准 platt(x) =
	 * 1/(1+exp(-(a*x + b)))
	 */
	public static double platt(double x, double a, double b) {
		return clamp(sigmoid(a * x + b));
	}

	/**
	 * 将百分制 0..100 映射到 0..1
	 */
	public static double fromPercent(double rawPercent) {
		return clamp(rawPercent / 100.0);
	}

	/**
	 * 基于数量的提升：base + perExtra*(count-1)
	 */
	public static double fromCountBased(double base, int count, double perExtra) {
		if (count <= 0)
			return 0.0;
		double val = base + perExtra * Math.max(0, count - 1);
		return clamp(val);
	}

	/**
	 * 把相似度（1 == 完全相同）映射为 score（保守起点 0.2）
	 */
	public static double mapSimilarity(double distNormalized) {
		// distNormalized ∈ [0,1], 1 == identical
		// 通过把最低值抬到 0.2 减少误报敏感性
		double v = 0.2 + 0.8 * clamp(distNormalized);
		return clamp(v);
	}

	/**
	 * 根据编辑距离和最大长度计算 normalized similarity
	 */
	public static double similarityFromLevenshtein(int dist, int maxLen) {
		if (maxLen <= 0)
			return 0.0;
		double sim = 1.0 - ((double) dist / (double) maxLen);
		return clamp(sim);
	}

	/**
	 * 基于匹配长度的微提升（例如 regex 捕获很长序列时略微提高分数）
	 */
	public static double mapLengthInfluence(int matchLength, double base, double perChar) {
		if (matchLength <= 0)
			return clamp(base);
		return clamp(base + perChar * matchLength);
	}

	/** -------------------- 合并方法 -------------------- */

	/**
	 * 加权平均：weights 可不归一化（方法内部会处理）
	 */
	public static double weightedAverage(Map<String, Double> scores, Map<String, Double> weights) {
		if (scores == null || scores.isEmpty())
			return 0.0;
		double num = 0.0;
		double den = 0.0;
		for (Map.Entry<String, Double> e : scores.entrySet()) {
			double s = e.getValue() == null ? 0.0 : clamp(e.getValue());
			double w = weights == null ? 1.0 : clamp(weights.getOrDefault(e.getKey(), 1.0));
			num += s * w;
			den += w;
		}
		if (den <= 0.0)
			return 0.0;
		return clamp(num / den);
	}

	/**
	 * Noisy-OR: 1 - Π(1 - s_i) —— 适用于“独立风险信号至少一个触发”的情形
	 */
	public static double noisyOr(List<Double> scores) {
		if (scores == null || scores.isEmpty())
			return 0.0;
		double prod = 1.0;
		for (Double d : scores) {
			double s = d == null ? 0.0 : clamp(d);
			prod *= (1.0 - s);
		}
		return clamp(1.0 - prod);
	}

	/**
	 * 取最大值（严格模式）
	 */
	public static double maxScore(List<Double> scores) {
		if (scores == null || scores.isEmpty())
			return 0.0;
		OptionalDouble max = scores.stream().filter(Objects::nonNull).mapToDouble(ScoreUtils::clamp).max();
		return max.isPresent() ? clamp(max.getAsDouble()) : 0.0;
	}

}
