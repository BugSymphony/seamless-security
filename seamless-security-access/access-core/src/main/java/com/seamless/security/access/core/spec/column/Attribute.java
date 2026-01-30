package com.seamless.security.access.core.spec.column;

import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

/**
 * @author William Qin
 **/
@Getter
@Setter
@ToString(callSuper = true)
@EqualsAndHashCode(callSuper = true)
public class Attribute extends Column {

	private static final long serialVersionUID = -3281878156445490445L;

	public Attribute(String name, String alias) {
		super(name, alias);
	}

	public Attribute() {
	}

}