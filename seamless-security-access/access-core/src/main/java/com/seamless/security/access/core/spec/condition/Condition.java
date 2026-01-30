package com.seamless.security.access.core.spec.condition;

import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;

/**
 * @author William Qin
 **/
@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, property = "type")
@JsonSubTypes({ @JsonSubTypes.Type(value = AtomicCondition.class, name = "atomic"),
		@JsonSubTypes.Type(value = NestedCondition.class, name = "nested") })
public interface Condition {

}