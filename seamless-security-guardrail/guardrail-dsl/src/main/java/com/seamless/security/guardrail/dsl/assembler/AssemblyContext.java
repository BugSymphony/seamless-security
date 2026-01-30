package com.seamless.security.guardrail.dsl.assembler;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

import com.seamless.security.guardrail.api.prohibited.ProhibitedLibrary;
import com.seamless.security.guardrail.core.util.Assert;

/**
 * 构建上下文
 *
 * @author William Qin
 **/
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@ToString
public class AssemblyContext {

	/**
	 * 违规库资源
	 */
	private Map<String, ProhibitedLibrary> libraries = new HashMap<>();

	/**
	 * 添加违规库资源
	 * @param library 违规库资源
	 */
	public void addLibrary(ProhibitedLibrary library) {
		libraries.put(library.name(), library);
	}

	/**
	 * 获取违规库资源
	 * @param name 违规库资源名称
	 * @return 违规库资源
	 */
	public ProhibitedLibrary getLibrary(String name) {
		return libraries.get(name);
	}

	public void putLibraries(List<ProhibitedLibrary> libraries) {
		Assert.notEmpty(libraries, "libraries must not be empty");
		Map<String, ProhibitedLibrary> map = libraries.stream()
			.collect(Collectors.toMap(ProhibitedLibrary::name, library -> library));
		this.libraries.putAll(map);
	}

	public void putLibraries(Map<String, ProhibitedLibrary> libraries) {
		Assert.notEmpty(libraries, "libraries must not be empty");
		this.libraries.putAll(libraries);
	}

}
