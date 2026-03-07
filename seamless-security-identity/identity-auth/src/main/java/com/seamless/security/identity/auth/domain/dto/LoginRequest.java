package com.seamless.security.identity.auth.domain.dto;

import java.io.Serializable;

import lombok.Data;

/**
 * @author William Qin
 **/
@Data
public class LoginRequest implements Serializable {

	private static final long serialVersionUID = 284533806370159937L;

	/**
	 * 用户名
	 */
	private String username;

	/**
	 * 密码
	 */
	private String password;

}
