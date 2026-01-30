package com.seamless.security.access.jpa;

import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import org.springframework.core.annotation.AnnotationUtils;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.support.JpaEntityInformation;
import org.springframework.data.jpa.repository.support.SimpleJpaRepository;
import org.springframework.util.StringUtils;

import com.seamless.security.access.core.filter.engine.DataFilterEngine;
import com.seamless.security.access.core.filter.provider.DataFilterType;
import com.seamless.security.access.core.policy.annotation.FilterPolicy;

/**
 * 数据过滤仓库
 *
 * @author William Qin
 **/
public class DataFilterJpaRepository<T, ID> extends SimpleJpaRepository<T, ID> {

	private final DataFilterEngine dataFilterEngine;

	public DataFilterJpaRepository(JpaEntityInformation<T, ?> entityInformation, EntityManager entityManager,
			DataFilterEngine dataFilterEngine) {
		super(entityInformation, entityManager);
		this.dataFilterEngine = dataFilterEngine;
	}

	public DataFilterJpaRepository(Class<T> domainClass, EntityManager entityManager,
			DataFilterEngine dataFilterEngine) {
		super(domainClass, entityManager);
		this.dataFilterEngine = dataFilterEngine;
	}

	@Override
	protected <S extends T> TypedQuery<S> getQuery(Specification<S> spec, Class<S> domainClass, Sort sort) {
		spec = doFilter(spec, domainClass);
		return super.getQuery(spec, domainClass, sort);
	}

	@Override
	protected <S extends T> TypedQuery<Long> getCountQuery(Specification<S> spec, Class<S> domainClass) {
		spec = doFilter(spec, domainClass);
		return super.getCountQuery(spec, domainClass);
	}

	protected <S extends T> Specification<S> doFilter(Specification<S> spec, Class<S> domainClass) {
		FilterPolicy filterPolicy = AnnotationUtils.getAnnotation(domainClass, FilterPolicy.class);
		if (filterPolicy == null || !StringUtils.hasText(filterPolicy.value())) {
			return spec;
		}
		return dataFilterEngine.doFilter(DataFilterType.JPA, filterPolicy.value());
	}

}
