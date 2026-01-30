package com.seamless.security.guardrail.text.prohibited;

import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

import com.seamless.security.guardrail.api.prohibited.ProhibitedEntry;
import com.seamless.security.guardrail.api.prohibited.ProhibitedLibrary;
import com.seamless.security.guardrail.api.prohibited.ProhibitedQuery;
import com.seamless.security.guardrail.api.prohibited.ProhibitedSource;
import com.seamless.security.guardrail.core.util.Assert;

/**
 * 默认的违规库实现
 *
 * @author William Qin
 **/
public class DefaultProhibitedLibrary implements ProhibitedLibrary {

	private final String name;

	private final ProhibitedSource source;

	private final Map<String, ProhibitedEntry> entryMap;

	private DefaultProhibitedLibrary(String name, ProhibitedSource source, Map<String, ProhibitedEntry> entryMap) {
		this.name = name;
		this.source = source;
		this.entryMap = entryMap;
	}

	@Override
	public String name() {
		return name;
	}

	@Override
	public ProhibitedSource source() {
		return source;
	}

	@Override
	public ProhibitedEntry get(String key) {
		return entryMap.get(key);
	}

	@Override
	public Collection<ProhibitedEntry> entries() {
		return entryMap.values();
	}

	@Override
	public Collection<ProhibitedEntry> query(ProhibitedQuery query) {
		if (query == null) {
			return entries();
		}

		return null;
	}

	public static DefaultProhibitedLibrary of(String name, ProhibitedSource source,
			Collection<ProhibitedEntry> entries) {

		Assert.hasText(name, "library name must not be empty");
		Assert.notNull(source, "source must not be null");
		Assert.notEmpty(entries, "entries must not be empty");

		Map<String, ProhibitedEntry> map = new LinkedHashMap<>();

		for (ProhibitedEntry entry : entries) {
			String key = entry.content();
			if (map.containsKey(key)) {
				throw new IllegalStateException("Duplicate prohibited entry: " + key);
			}
			map.put(key, entry);
		}

		return new DefaultProhibitedLibrary(name, source, Collections.unmodifiableMap(map));
	}

}
