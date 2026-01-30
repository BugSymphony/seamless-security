package com.seamless.security.identity.core.domain.token;

import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.SuperBuilder;

/**
 * @author William Qin
 **/
@SuperBuilder
@Getter
@Setter
@ToString(callSuper = true)
@EqualsAndHashCode(callSuper = true)
public class RefreshToken extends AbstractToken {

	private int refreshCount;

	private int maxRefreshCount;

}
