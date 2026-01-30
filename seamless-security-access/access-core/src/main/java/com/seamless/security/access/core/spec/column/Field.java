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
public class Field extends Column {

	private static final long serialVersionUID = -4630465610990492169L;

	public Field() {
	}

	public Field(String name) {
		super(name, name);
	}

	public Field(String name, String alias) {
		super(name, alias);
	}

}
