package com.seamless.security.sample.travel.config;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import jakarta.annotation.PostConstruct;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.stereotype.Component;

import com.seamless.security.sample.travel.model.TravelKnowledgeEntity;
import com.seamless.security.sample.travel.repository.TravelKnowledgeRepository;

/**
 * @author William Qin
 **/
@Component
public class TravelKnowledgeInitializer {

	// 城市，景点名称，景点描述
	private static final String[][] ATTRACTIONS = {
			// 上海
			{ "上海", "外滩",
					"外滩位于上海市黄浦区黄浦江畔，是上海最具代表性的城市景观之一。这里集中分布着大量20世纪初建成的历史建筑，涵盖哥特式、巴洛克式、新古典主义等多种风格，"
							+ "展现了上海近代城市发展的历史脉络。外滩沿江步道适合步行游览，是游客了解上海城市风貌的重要区域。" },
			{ "上海", "东方明珠",
					"东方明珠广播电视塔位于上海市浦东新区陆家嘴金融区，是上海的标志性建筑之一。塔体由多个球体结构组成，具有鲜明的城市识别度。"
							+ "游客可在塔内参观观光层、展览区域，了解上海城市发展相关内容。东方明珠所在区域周边高楼林立，是上海现代城市形象的重要组成部分。" },

			// 北京
			{ "北京", "故宫",
					"故宫位于北京市中心，是明清两代的皇家宫殿建筑群，也是中国现存规模最大、保存最完整的古代宫殿建筑。整个建筑群布局严谨，中轴对称，"
							+ "体现了传统皇家建筑的等级秩序与礼制思想。故宫现作为博物馆对外开放，展示了大量历史文物和宫廷相关展陈内容。" },
			{ "北京", "天安门",
					"天安门广场位于北京市中心，是世界上面积较大的城市广场之一，周边分布着多处重要建筑和公共设施。广场空间开阔，是举行重大公共活动的重要场所。"
							+ "游客在此可进行步行参观，了解北京城市中轴线布局及相关历史背景，是北京城市公共空间的重要组成部分。" },

			// 杭州
			{ "杭州", "西湖",
					"西湖位于杭州市中心，是中国著名的自然与人文景观结合的湖泊景区。湖区由多个湖面、岛屿、堤岸和周边山体构成，形成丰富的景观层次。"
							+ "西湖周边分布着步道、公园和历史遗迹，适合进行休闲游览。该区域长期以来是杭州城市形象的重要代表。" },
			{ "杭州", "灵隐寺", "灵隐寺位于杭州市西湖西北部山麓，是杭州历史悠久的佛教寺庙之一。寺院依山而建，周边自然环境清幽，与山林景观相融合。"
					+ "寺内建筑布局体现传统寺庙风格，长期作为宗教活动与文化参观场所。灵隐寺在杭州旅游与历史文化中具有重要地位。" } };

	private final VectorStore vectorStore;

	private final TravelKnowledgeRepository repository;

	public TravelKnowledgeInitializer(VectorStore vectorStore, TravelKnowledgeRepository repository) {
		this.vectorStore = vectorStore;
		this.repository = repository;
	}

	@PostConstruct
	public void init() {
		vectorStore.add(documents());
		repository.saveAll(attractions());
	}

	private List<Document> documents() {
		return attractions().stream()
			.map(a -> document(a.getAttractionName(), a.getCity(), a.getDescription()))
			.collect(Collectors.toList());
	}

	private Document document(String name, String city, String desc) {
		return new Document(name + ":" + desc, Map.of("city", city));
	}

	private List<TravelKnowledgeEntity> attractions() {
		return Arrays.stream(ATTRACTIONS)
			.map(attraction -> attraction(attraction[1], attraction[0], attraction[2]))
			.collect(Collectors.toList());
	}

	private TravelKnowledgeEntity attraction(String name, String city, String desc) {
		TravelKnowledgeEntity a = new TravelKnowledgeEntity();
		a.setAttractionName(name);
		a.setCity(city);
		a.setDescription(desc);
		return a;
	}

}
