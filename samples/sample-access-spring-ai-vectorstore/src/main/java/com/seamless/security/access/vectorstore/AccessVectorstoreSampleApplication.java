package com.seamless.security.access.vectorstore;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import com.seamless.security.identity.autoconfigure.EnableSeamlessSecurity;

/**
 * @author William Qin
 **/
@EnableSeamlessSecurity
@SpringBootApplication
public class AccessVectorstoreSampleApplication {

	public static void main(String[] args) {
		SpringApplication.run(AccessVectorstoreSampleApplication.class, args);
	}

}