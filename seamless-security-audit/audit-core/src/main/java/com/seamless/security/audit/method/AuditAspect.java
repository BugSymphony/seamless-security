package com.seamless.security.audit.method;

import java.lang.reflect.Method;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.aspectj.lang.reflect.MethodSignature;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.DefaultParameterNameDiscoverer;
import org.springframework.expression.EvaluationContext;
import org.springframework.expression.Expression;
import org.springframework.expression.spel.standard.SpelExpressionParser;
import org.springframework.expression.spel.support.StandardEvaluationContext;
import org.springframework.util.StringUtils;

import com.seamless.security.audit.AuditContextProvider;
import com.seamless.security.audit.AuditEvent;
import com.seamless.security.audit.AuditEventPublisher;
import com.seamless.security.audit.AuditEventSupport;
import com.seamless.security.audit.AuditIdProvider;
import com.seamless.security.audit.AuditPrincipalProvider;
import com.seamless.security.audit.event.AuditMethodEvent;

/**
 * 方法审计切面
 *
 * @author William Qin
 **/
@Aspect
public class AuditAspect {

	private static final Logger log = LoggerFactory.getLogger(AuditAspect.class);

	private final AuditEventPublisher publisher;

	private final AuditIdProvider<String> auditIdProvider;

	private AuditContextProvider auditContextProvider;

	private AuditPrincipalProvider auditPrincipalProvider;

	private final SpelExpressionParser spel = new SpelExpressionParser();

	private final DefaultParameterNameDiscoverer discoverer = new DefaultParameterNameDiscoverer();

	/**
	 * 缓存参数名称
	 */
	private final Map<Method, String[]> paramNameCache = new ConcurrentHashMap<>();

	/**
	 * 缓存spel表达式
	 */
	private final Map<String, Expression> spelCache = new ConcurrentHashMap<>();

	public AuditAspect(AuditEventPublisher publisher) {
		this.publisher = Objects.requireNonNull(publisher, "AuditEventPublisher cannot be null!");
		this.auditIdProvider = AuditIdProvider.DEFAULT;
	}

	public AuditAspect(AuditEventPublisher publisher, AuditIdProvider<String> auditIdProvider,
			AuditContextProvider auditContextProvider, AuditPrincipalProvider auditPrincipalProvider) {
		this.publisher = Objects.requireNonNull(publisher, "AuditEventPublisher cannot be null!");
		this.auditIdProvider = Objects.requireNonNull(auditIdProvider, "AuditIdProvider cannot be null!");
		this.auditContextProvider = auditContextProvider;
		this.auditPrincipalProvider = auditPrincipalProvider;
	}

	@Pointcut("@annotation(com.seamless.security.audit.method.Audit)")
	public void auditPointcut() {
	}

	@Around("auditPointcut()")
	public Object around(ProceedingJoinPoint joinPoint) throws Throwable {
		Instant startTimestamp = Instant.now();
		Object result = null;
		Throwable thrown = null;
		try {
			result = joinPoint.proceed();
			return result;
		}
		catch (Throwable t) {
			thrown = t;
			throw t;
		}
		finally {
			try {
				safeAudit(joinPoint, result, thrown, startTimestamp);
			}
			catch (Throwable t) {
				log.error("Failed to audit method", t);
			}
		}
	}

	protected void safeAudit(ProceedingJoinPoint joinPoint, Object result, Throwable e, Instant startTimestamp) {
		try {
			audit(joinPoint, result, e, startTimestamp);
		}
		catch (Exception ex) {
			// 这里仅记录，不传播
			log.warn("Exception during audit processing (ignored): {}", ex.toString());
		}
	}

	protected void audit(ProceedingJoinPoint joinPoint, Object result, Throwable e, Instant startTimestamp) {
		// 记录结束时间
		Instant endTimestamp = Instant.now();

		// 获取方法
		Object target = joinPoint.getTarget();
		Method method = getMethodFromJoinPoint(joinPoint);
		if (method == null) {
			log.warn("Unable to resolve method from joinPoint: {}", joinPoint);
			return;
		}

		// 获取审计注解信息
		Audit.AnnoInfo auditAnnoInfo = AuditAnnoUtils.getAnnoInfo(target.getClass(), method);
		if (auditAnnoInfo == null) {
			log.warn("Audit annotation info not found for {}#{}", target.getClass(), method);
			return;
		}

		// 构建基础事件
		AuditMethodEvent.AuditMethodEventBuilder builder = AuditMethodEvent.builder()
			.id(UUID.randomUUID().toString())
			.type(AuditMethodEvent.Type.METHOD)
			.module(auditAnnoInfo.module())
			.operation(auditAnnoInfo.operation())
			.operationType(auditAnnoInfo.operationType())
			.startTime(startTimestamp)
			.endTime(endTimestamp)
			.response(result);

		// 操作主体信息
		if (auditPrincipalProvider != null) {
			builder.principal(auditPrincipalProvider.getPrincipal());
		}

		// 调用会话上下文
		if (auditContextProvider != null) {
			builder.context(auditContextProvider.getContext());
		}

		// 审计事件状态
		if (e != null) {
			builder.status(AuditEventSupport.getStatus(e)).errorMessage(e.getMessage());
		}
		else {
			builder.status(AuditEvent.Status.SUCCESS);
		}

		// 解析资源对象和要保留参数
		if (auditAnnoInfo.resource() != null || auditAnnoInfo.args().length > 0) {
			Object[] args = joinPoint.getArgs();
			EvaluationContext ctx = buildEvaluationContext(method, args);

			// 资源对象
			String resourceExpr = auditAnnoInfo.resource();
			if (resourceExpr != null && !resourceExpr.trim().isEmpty()) {
				Object resource = safeEvaluateSpel(resourceExpr, ctx);
				builder.resource(resource);
			}

			// 参数
			Map<String, Object> input = new LinkedHashMap<>();
			if (auditAnnoInfo.args() != null) {
				for (String argExpr : auditAnnoInfo.args()) {
					if (argExpr == null || argExpr.trim().isEmpty()) {
						continue;
					}
					if (StringUtils.hasText(argExpr)) {
						Object value = safeEvaluateSpel(argExpr, ctx);
						input.put(argExpr, value);
					}
				}
			}
			builder.request(input);
		}

		// 发布审计事件
		publisher.publish(builder.build());
	}

	private Method getMethodFromJoinPoint(ProceedingJoinPoint joinPoint) {
		try {
			MethodSignature signature = (MethodSignature) joinPoint.getSignature();
			Method interfaceMethod = signature.getMethod();
			// 尝试从目标类获取具体实现方法
			Object target = joinPoint.getTarget();
			if (target != null) {
				try {
					return target.getClass().getMethod(interfaceMethod.getName(), interfaceMethod.getParameterTypes());
				}
				catch (NoSuchMethodException nsme) {
					// 回退到签名方法
					return interfaceMethod;
				}
			}
			return interfaceMethod;
		}
		catch (Exception ex) {
			log.warn("Unable to resolve method from join point", ex);
			return null;
		}
	}

	private EvaluationContext buildEvaluationContext(Method method, Object[] args) {
		StandardEvaluationContext ctx = new StandardEvaluationContext();
		String[] paramNames = paramNameCache.computeIfAbsent(method, m -> discoverer.getParameterNames(m));
		if (paramNames != null) {
			// 只绑定有名字且在 args 范围内的参数
			for (int i = 0; i < paramNames.length && i < args.length; i++) {
				if (paramNames[i] != null && !paramNames[i].isEmpty()) {
					ctx.setVariable(paramNames[i], args[i]);
				}
			}
		}
		// 同时把 arg0,arg1.. 也放进去，防止没有参数名或用户用下标引用
		for (int i = 0; i < args.length; i++) {
			ctx.setVariable("arg" + i, args[i]);
		}
		return ctx;
	}

	private String safeMessage(Throwable e) {
		return e == null ? null : e.getMessage();
	}

	private Object safeEvaluateSpel(String expression, EvaluationContext ctx) {
		if (!StringUtils.hasText(expression))
			return null;
		try {
			Expression exp = spelCache.computeIfAbsent(expression, spel::parseExpression);
			return exp.getValue(ctx);
		}
		catch (Exception ex) {
			log.debug("Failed to evaluate SpEL '{}': {}", expression, ex.toString());
			return null;
		}
	}

}
