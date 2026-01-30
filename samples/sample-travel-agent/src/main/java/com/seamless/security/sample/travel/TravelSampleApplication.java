package com.seamless.security.sample.travel;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

import com.seamless.security.access.jpa.DateFilterJpaRepositoryFactoryBean;
import com.seamless.security.identity.autoconfigure.EnableSeamlessSecurity;

/**
 * @author William Qin
 **/
@EnableJpaRepositories(repositoryFactoryBeanClass = DateFilterJpaRepositoryFactoryBean.class)
@EnableSeamlessSecurity
@SpringBootApplication
public class TravelSampleApplication {

	public static void main(String[] args) {
		SpringApplication.run(TravelSampleApplication.class, args);
	}

}
