package com.seamless.security.identity.core.support.utils;

import java.util.Locale;

import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.context.support.ReloadableResourceBundleMessageSource;
import org.springframework.stereotype.Component;

import com.seamless.security.identity.core.support.constants.SecurityConstants;
import com.seamless.security.identity.core.support.exception.ErrorCode;

/**
 * @author William Qin
 **/
@Component
public class I18nUtil {

	/**
	 * 创建MessageSource
	 * @param baseName 资源文件名
	 * @return MessageSource
	 */
	public static ReloadableResourceBundleMessageSource createMessageSource(String baseName) {
		ReloadableResourceBundleMessageSource messageSource = new ReloadableResourceBundleMessageSource();
		messageSource.setBasename(baseName);
		messageSource.setDefaultEncoding(SecurityConstants.DEFAULT_CHARSET);
		messageSource.setUseCodeAsDefaultMessage(true);
		messageSource.setDefaultLocale(Locale.CHINESE);
		return messageSource;
	}

	/**
	 * 获取国际化信息
	 * @param messageSource 国际化资源
	 * @param errorCode 错误码
	 * @param params 参数
	 * @return 国际化信息
	 */
	public static String getMessage(MessageSource messageSource, ErrorCode errorCode, Object... params) {
		String key = errorCode.getClass().getSimpleName() + "." + errorCode.name();
		return messageSource.getMessage(key, params, errorCode.defaultMessage(), LocaleContextHolder.getLocale());
	}

}
