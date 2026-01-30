package com.seamless.security.guardrail.text.prohibited.factory;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.kohsuke.MetaInfServices;

import com.seamless.security.guardrail.api.prohibited.ProhibitedEntry;
import com.seamless.security.guardrail.api.prohibited.ProhibitedLibrary;
import com.seamless.security.guardrail.api.prohibited.ProhibitedSource;
import com.seamless.security.guardrail.dsl.assembler.AssemblyContext;
import com.seamless.security.guardrail.dsl.exception.ResolverException;
import com.seamless.security.guardrail.dsl.spec.ProhibitedLibrarySpec;
import com.seamless.security.guardrail.dsl.spi.ProhibitedLibraryFactory;
import com.seamless.security.guardrail.text.prohibited.DefaultProhibitedLibrary;

/**
 * 文件违规库工厂
 *
 * @author William Qin
 **/
@MetaInfServices(ProhibitedLibraryFactory.class)
public class FileProhibitedLibraryFactory implements ProhibitedLibraryFactory {

	private static final ObjectMapper om = new ObjectMapper();

	@Override
	public String key() {
		return ProhibitedSource.LOCAL_FILE.name();
	}

	@Override
	public ProhibitedLibrary create(ProhibitedLibrarySpec spec, AssemblyContext context) {
		String path = spec.require("path", String.class, true);
		boolean classpath = spec.optional("classpath", Boolean.class, false);
		InputStream is = openInputStream(path, classpath);
		List<ProhibitedEntry> entries;
		try {
			entries = om.readValue(is, new TypeReference<>() {
			});
		}
		catch (IOException e) {
			throw new IllegalStateException("Failed to parse prohibited library file: " + path, e);
		}

		try {
			return DefaultProhibitedLibrary.of(spec.getName(), ProhibitedSource.LOCAL_FILE, entries);
		}
		catch (Exception e) {
			throw new ResolverException("Failed to create " + key() + " detector", e);
		}
	}

	/**
	 * 根据配置打开对应的输入流。
	 * @param path 文件路径
	 * @param classpath 是否是类路径资源
	 */
	private InputStream openInputStream(String path, boolean classpath) {

		try {
			if (classpath) {
				InputStream is = getClass().getClassLoader().getResourceAsStream(path);

				if (is == null) {
					throw new IllegalStateException("Classpath resource not found: " + path);
				}
				return is;
			}

			Path configPath = Paths.get(path);
			if (!Files.exists(configPath)) {
				throw new IllegalStateException("File not found: " + configPath.toAbsolutePath());
			}

			return Files.newInputStream(configPath);

		}
		catch (IOException e) {
			throw new IllegalStateException("Failed to open prohibited library file: " + path, e);
		}
	}

}
