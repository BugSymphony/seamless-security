package com.seamless.security.audit.observation;

import io.micrometer.observation.ObservationRegistry;
import org.springframework.beans.BeansException;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.config.BeanPostProcessor;

/**
 * @author William Qin
 **/
public class AuditObservationRegistryPostProcessor implements BeanPostProcessor {

	private final ObjectProvider<AuditObservationHandler<?>> observationHandlers;

	public AuditObservationRegistryPostProcessor(ObjectProvider<AuditObservationHandler<?>> observationHandlers) {
		this.observationHandlers = observationHandlers;
	}

	@Override
	public Object postProcessAfterInitialization(Object bean, String beanName) throws BeansException {
		if (bean instanceof ObservationRegistry registry) {
			observationHandlers.orderedStream()
				.forEach(handler -> registry.observationConfig().observationHandler(handler));
		}

		return bean;
	}

}
