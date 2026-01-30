package com.seamless.security.access.core.spec.value;

import java.io.Serializable;
import java.util.List;

import lombok.Data;

/**
 * @author William Qin
 **/
@Data
public class MultipleValue implements Value, Serializable {

	private static final long serialVersionUID = 1521381204367164382L;

	private List<String> values;

}