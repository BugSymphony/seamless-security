package com.seamless.security.guardrail.text.detector;

import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

import org.ahocorasick.trie.Emit;
import org.ahocorasick.trie.Trie;

import com.seamless.security.guardrail.api.detector.DetectorContext;
import com.seamless.security.guardrail.api.detector.Hit;
import com.seamless.security.guardrail.api.prohibited.ProhibitedLibrary;
import com.seamless.security.guardrail.core.detector.ProhibitedEntryDetector;
import com.seamless.security.guardrail.core.util.CollectionUtils;

/**
 * Aho-Corasick 词库检测器
 *
 * @author William Qin
 **/
public class AhoCorasickDetector extends ProhibitedEntryDetector {

	private final Trie trie;

	public AhoCorasickDetector(String id, ProhibitedLibrary library, boolean ignoreCase) {
		super(id, library, ignoreCase);

		// 创建并初始化 Trie
		Trie.TrieBuilder builder = Trie.builder();
		if (this.ignoreCase)
			builder = builder.ignoreCase();
		List<String> keywords = library.entries()
			.stream()
			.map(entry -> ignoreCase ? entry.content().toLowerCase(Locale.ROOT) : entry.content())
			.collect(Collectors.toList());
		this.trie = builder.addKeywords(keywords).build();
	}

	@Override
	protected List<Hit> doDetect(DetectorContext context) {
		String text = context.getPayload();

		// AC 自动机解析 text
		Collection<Emit> emits = trie.parseText(text);
		if (CollectionUtils.isEmpty(emits)) {
			return Collections.emptyList();
		}

		// 转换为 Hit
		return emits.stream().map(emit -> {
			String kw = emit.getKeyword();
			String key = ignoreCase ? kw.toLowerCase(Locale.ROOT) : kw;
			return Hit.builder()
				.term(kw)
				.location(Hit.Location.of(emit.getStart(), emit.getEnd()))
				.entry(library.get(key))
				.build();
		}).collect(Collectors.toList());
	}

	@Override
	protected List<Hit> mergeHits(List<Hit> rawHits) {
		// no op
		return rawHits;
	}

}
