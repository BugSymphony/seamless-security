package com.seamless.security.access.core.spec.value;

import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;

/**
 * @author William Qin
 **/
@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, property = "type")
@JsonSubTypes({ @JsonSubTypes.Type(value = SingleValue.class, name = "single"),
		@JsonSubTypes.Type(value = MultipleValue.class, name = "multiple"),
		@JsonSubTypes.Type(value = ColumnValue.class, name = "column") })
public interface Value {

}
