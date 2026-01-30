package com.seamless.security.access.core.spec.value;

import java.io.Serializable;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

import com.seamless.security.access.core.spec.column.Column;

/**
 * @author William Qin
 **/
@Getter
@Setter
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class ColumnValue implements Value, Serializable {

	private static final long serialVersionUID = 5462866312863395633L;

	/**
	 * 字段
	 */
	private Column value;

}