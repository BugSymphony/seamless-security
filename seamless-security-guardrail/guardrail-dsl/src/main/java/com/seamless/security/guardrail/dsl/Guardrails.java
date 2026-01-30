package com.seamless.security.guardrail.dsl;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Objects;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.dataformat.yaml.YAMLFactory;

import com.seamless.security.guardrail.api.engine.GuardrailEngine;
import com.seamless.security.guardrail.dsl.assembler.GuardrailEngineAssembler;
import com.seamless.security.guardrail.dsl.resolver.impl.DecisionTransformerResolver;
import com.seamless.security.guardrail.dsl.resolver.impl.DetectorResolver;
import com.seamless.security.guardrail.dsl.resolver.impl.InputNormalizerResolver;
import com.seamless.security.guardrail.dsl.resolver.impl.ProhibitedLibraryResolver;
import com.seamless.security.guardrail.dsl.spec.GuardrailSpec;

/**
 * Guardrails 静态工厂类
 * <p>
 * 提供从 YAML 配置文件快速创建 GuardrailEngine 的便捷方法
 * </p>
 *
 * @author William Qin
 */
public class Guardrails {

	private static final ObjectMapper YAML_MAPPER = new ObjectMapper(new YAMLFactory());

	private static final GuardrailEngineAssembler DEFAULT_ASSEMBLER = new GuardrailEngineAssembler(
			new InputNormalizerResolver(), new DetectorResolver(), new DecisionTransformerResolver(),
			new ProhibitedLibraryResolver());

	/**
	 * 从 classpath 下的 YAML 资源创建 GuardrailEngine
	 * @param resourcePath classpath 资源路径（如 "guardrails/default.yaml"）
	 * @return GuardrailEngine 实例
	 * @throws IOException 资源不存在或读取失败
	 */
	public static GuardrailEngine fromYamlResource(String resourcePath) throws IOException {
		ClassLoader cl = Thread.currentThread().getContextClassLoader();
		return fromYamlResource(resourcePath, cl);
	}

	/**
	 * 从指定 ClassLoader 的 classpath 下读取 YAML 创建 GuardrailEngine
	 * @param resourcePath classpath 资源路径
	 * @param classLoader ClassLoader
	 * @return GuardrailEngine 实例
	 * @throws IOException 资源不存在或读取失败
	 */
	public static GuardrailEngine fromYamlResource(String resourcePath, ClassLoader classLoader) throws IOException {

		Objects.requireNonNull(resourcePath, "resourcePath must not be null");
		Objects.requireNonNull(classLoader, "classLoader must not be null");

		try (InputStream is = classLoader.getResourceAsStream(resourcePath)) {
			if (is == null) {
				throw new FileNotFoundException("Guardrail YAML resource not found on classpath: " + resourcePath);
			}
			return fromYaml(is);
		}
	}

	/**
	 * 从 YAML 文件路径创建 GuardrailEngine
	 * @param yamlPath YAML 文件路径
	 * @return GuardrailEngine 实例
	 * @throws IOException 文件读取异常
	 */
	public static GuardrailEngine fromYaml(Path yamlPath) throws IOException {
		String yamlContent = Files.readString(yamlPath);
		return fromYamlContent(yamlContent);
	}

	/**
	 * 从 YAML 文件输入流创建 GuardrailEngine
	 * @param inputStream YAML 文件输入流
	 * @return GuardrailEngine 实例
	 * @throws IOException 文件读取异常
	 */
	public static GuardrailEngine fromYaml(InputStream inputStream) throws IOException {
		GuardrailSpec spec = YAML_MAPPER.readValue(inputStream, GuardrailSpec.class);
		return DEFAULT_ASSEMBLER.assemble(spec);
	}

	/**
	 * 从 YAML 字符串内容创建 GuardrailEngine
	 * @param yamlContent YAML 字符串内容
	 * @return GuardrailEngine 实例
	 * @throws IOException YAML 解析异常
	 */
	public static GuardrailEngine fromYamlContent(String yamlContent) throws IOException {
		GuardrailSpec spec = YAML_MAPPER.readValue(yamlContent, GuardrailSpec.class);
		return DEFAULT_ASSEMBLER.assemble(spec);
	}

	/**
	 * 从 GuardrailSpec 直接创建 GuardrailEngine
	 * @param spec Guardrail 规范对象
	 * @return GuardrailEngine 实例
	 */
	public static GuardrailEngine fromSpec(GuardrailSpec spec) {
		return DEFAULT_ASSEMBLER.assemble(spec);
	}

	/**
	 * 使用自定义的 GuardrailEngineAssembler 从 YAML 文件路径创建 GuardrailEngine
	 * @param yamlPath YAML 文件路径
	 * @param assembler 自定义装配器
	 * @return GuardrailEngine 实例
	 * @throws IOException 文件读取异常
	 */
	public static GuardrailEngine fromYaml(Path yamlPath, GuardrailEngineAssembler assembler) throws IOException {
		String yamlContent = Files.readString(yamlPath);
		return fromYamlContent(yamlContent, assembler);
	}

	/**
	 * 使用自定义的 GuardrailEngineAssembler 从 YAML 字符串内容创建 GuardrailEngine
	 * @param yamlContent YAML 字符串内容
	 * @param assembler 自定义装配器
	 * @return GuardrailEngine 实例
	 * @throws IOException YAML 解析异常
	 */
	public static GuardrailEngine fromYamlContent(String yamlContent, GuardrailEngineAssembler assembler)
			throws IOException {
		GuardrailSpec spec = YAML_MAPPER.readValue(yamlContent, GuardrailSpec.class);
		return assembler.assemble(spec);
	}

}