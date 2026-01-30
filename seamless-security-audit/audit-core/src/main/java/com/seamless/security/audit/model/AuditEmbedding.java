package com.seamless.security.audit.model;

/**
 * 单条嵌入信息
 *
 * @author William Qin
 **/
public record AuditEmbedding(
		// 忽略 float[] embedding 值，也看不懂，只审计元信息

		/**
		 * embedding 对应的索引
		 */
		Integer index,

		/**
		 * embedding 对应的模态类型，包括 TEXT、IMAGE、AUDIO、VIDEO
		 */
		String modalityType,

		/**
		 * embedding 对应的 文档 ID 或源文档标识
		 */
		String documentId,

		/**
		 * embedding 对应的 文档或源文档的 MIME 类型
		 */
		String mimeType,

		/**
		 * embedding 对应的 文档或源文档的数据
		 */
		Object documentData) {

}
