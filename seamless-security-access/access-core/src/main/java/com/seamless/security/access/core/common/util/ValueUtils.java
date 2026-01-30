package com.seamless.security.access.core.common.util;

import java.util.List;

import com.seamless.security.access.core.policy.context.PolicyContext;
import com.seamless.security.access.core.spec.column.Column;
import com.seamless.security.access.core.spec.value.ColumnValue;
import com.seamless.security.access.core.spec.value.MultipleValue;
import com.seamless.security.access.core.spec.value.SingleValue;
import com.seamless.security.access.core.spec.value.Value;

/**
 * @author William Qin
 **/
public class ValueUtils {

	public static <T> T getValue(PolicyContext attributes, Value value) {
		if (value == null) {
			return null;
		}
		if (value instanceof ColumnValue) {
			return (T) getValue(attributes, (ColumnValue) value);
		}
		else if (value instanceof SingleValue) {
			return (T) getValue(attributes, (SingleValue) value);
		}
		else if (value instanceof MultipleValue) {
			return (T) getValue(attributes, (MultipleValue) value);
		}
		return null;
	}

	public static String getValue(PolicyContext attributes, SingleValue value) {
		return value.getValue();
	}

	public static List<String> getValue(PolicyContext attributes, MultipleValue value) {
		return value.getValues();
	}

	public static Object getValue(PolicyContext attributes, ColumnValue value) {
		Column column = value.getValue();
		return attributes.getAttribute(column.column());
	}

}
