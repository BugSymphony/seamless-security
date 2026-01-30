package com.seamless.security.access.core.spec.column;

import java.io.Serial;
import java.io.Serializable;

import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author William Qin
 **/
@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, property = "type")
@JsonSubTypes({ @JsonSubTypes.Type(value = Field.class, name = "field"),
		@JsonSubTypes.Type(value = Attribute.class, name = "attribute") })

@AllArgsConstructor
@NoArgsConstructor
@Data
public class Column implements Serializable {

	@Serial
	private static final long serialVersionUID = 6801729243035408460L;

	/**
	 * 列名
	 */
	private String name;

	/**
	 * 别名
	 */
	private String alias;

	/**
	 * 列名
	 * @return 列名
	 */
	public String column() {
		return name;
	}

}
