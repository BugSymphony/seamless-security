package com.seamless.security.identity.core.config;

import java.util.HashSet;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * @author William Qin
 **/
@Data
@ConfigurationProperties(prefix = "seamless.security")
public class SecurityProperties {

	private final User user = new User();

	@Data
	public static class User {

		private String name = "user";

		private String password = UUID.randomUUID().toString();

		private boolean passwordGenerated = true;

		private Set<String> roles = new HashSet<>();

		private Set<String> functionPermissions = new HashSet<>();

		private Set<DataPermission> dataPermissions = new HashSet<>();

	}

	@Data
	public static class DataPermission {

		private String code;

		private String policy;

		@Override
		public boolean equals(Object o) {
			if (this == o)
				return true;
			if (o == null || getClass() != o.getClass())
				return false;
			DataPermission that = (DataPermission) o;
			return Objects.equals(code, that.code);
		}

		@Override
		public int hashCode() {
			return Objects.hash(code);
		}

	}

}
