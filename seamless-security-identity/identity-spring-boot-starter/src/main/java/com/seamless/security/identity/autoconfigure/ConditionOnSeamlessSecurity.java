package com.seamless.security.identity.autoconfigure;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;

/**
 * 启动条件注解，所有模块的自动化配置类必须使用此注解。
 *
 * @author William Qin
 **/
@ConditionalOnBean(SeamlessSecurityMarkerConfiguration.Marker.class)
@Retention(RetentionPolicy.RUNTIME)
@Target({ ElementType.METHOD, ElementType.TYPE })
@Documented
public @interface ConditionOnSeamlessSecurity {

}
