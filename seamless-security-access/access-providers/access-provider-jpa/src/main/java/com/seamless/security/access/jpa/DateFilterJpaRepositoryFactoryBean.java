package com.seamless.security.access.jpa;

import jakarta.persistence.EntityManager;
import org.springframework.context.ApplicationContext;
import org.springframework.data.jpa.repository.support.JpaRepositoryFactory;
import org.springframework.data.jpa.repository.support.JpaRepositoryFactoryBean;
import org.springframework.data.jpa.repository.support.JpaRepositoryImplementation;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.core.RepositoryInformation;
import org.springframework.data.repository.core.support.RepositoryFactorySupport;

import com.seamless.security.access.core.filter.engine.DataFilterEngine;

/**
 * JPA数据过滤仓库工厂类
 *
 * @author William Qin
 **/
public class DateFilterJpaRepositoryFactoryBean<T extends Repository<S, ID>, S, ID>
		extends JpaRepositoryFactoryBean<T, S, ID> {

	private final DataFilterEngine dataFilterEngine;

	public DateFilterJpaRepositoryFactoryBean(Class<? extends T> repositoryInterface,
			ApplicationContext applicationContext, DataFilterEngine dataFilterEngine) {
		super(repositoryInterface);
		this.dataFilterEngine = dataFilterEngine;
	}

	@Override
	protected RepositoryFactorySupport createRepositoryFactory(EntityManager entityManager) {
		return new JpaRepositoryFactory(entityManager) {
			@Override
			protected JpaRepositoryImplementation<?, ?> getTargetRepository(RepositoryInformation information,
					EntityManager entityManager) {
				return new DataFilterJpaRepository<T, ID>((Class<T>) information.getDomainType(), entityManager,
						dataFilterEngine);
			}
		};
	}

}
