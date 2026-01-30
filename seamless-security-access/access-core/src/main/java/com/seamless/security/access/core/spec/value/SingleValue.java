package com.seamless.security.access.core.spec.value;

import java.io.Serializable;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

/**
 * @author William Qin
 **/
@Getter
@Setter
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class SingleValue implements Value, Serializable {

	private static final long serialVersionUID = 4121111105814894494L;

	private String value;

}