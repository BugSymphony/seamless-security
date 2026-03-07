package com.seamless.security.identity.auth.domain.dto;

import java.io.Serializable;
import java.util.Date;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author William Qin
 **/
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Data
public class LogoutRequest implements Serializable {

	private static final long serialVersionUID = -89320320131455035L;

	/**
	 * 访问令牌
	 */
	private String token;

	/**
	 * 刷新令牌
	 */
	private String refreshToken;

	/**
	 * 用户名
	 */
	private String username;

	/**
	 * 登出时间
	 */
	private Date logoutTime;

}
