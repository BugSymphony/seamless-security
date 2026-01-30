package com.seamless.security.guardrail.core.util;

/**
 * 嵌入向量计算工具类
 * <p>
 * {@link org.springframework.ai.vectorstore.SimpleVectorStore.EmbeddingMath}
 **/
public class EmbeddingMath {

	private EmbeddingMath() {
		throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
	}

	public static double cosineSimilarity(float[] vectorX, float[] vectorY) {
		if (vectorX == null || vectorY == null) {
			throw new RuntimeException("Vectors must not be null");
		}
		if (vectorX.length != vectorY.length) {
			throw new IllegalArgumentException("Vectors lengths must be equal");
		}

		float dotProduct = dotProduct(vectorX, vectorY);
		float normX = norm(vectorX);
		float normY = norm(vectorY);

		if (normX == 0 || normY == 0) {
			throw new IllegalArgumentException("Vectors cannot have zero norm");
		}

		return dotProduct / (Math.sqrt(normX) * Math.sqrt(normY));
	}

	public static float dotProduct(float[] vectorX, float[] vectorY) {
		if (vectorX.length != vectorY.length) {
			throw new IllegalArgumentException("Vectors lengths must be equal");
		}

		float result = 0;
		for (int i = 0; i < vectorX.length; ++i) {
			result += vectorX[i] * vectorY[i];
		}

		return result;
	}

	public static float norm(float[] vector) {
		return dotProduct(vector, vector);
	}

}
