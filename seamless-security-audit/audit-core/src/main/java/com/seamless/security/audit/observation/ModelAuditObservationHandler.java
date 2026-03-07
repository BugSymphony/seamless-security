package com.seamless.security.audit.observation;

import java.time.Instant;

import io.micrometer.observation.Observation;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.util.Assert;

import com.seamless.security.audit.AuditContextProvider;
import com.seamless.security.audit.AuditEvent;
import com.seamless.security.audit.AuditEventPublisher;
import com.seamless.security.audit.AuditEventSupport;
import com.seamless.security.audit.AuditIdProvider;
import com.seamless.security.audit.AuditPrincipalProvider;
import com.seamless.security.audit.event.AuditStandardEvent;

/**
 * @author William Qin
 **/
public abstract class ModelAuditObservationHandler<T extends Observation.Context, H extends AuditStandardEvent.AuditStandardEventBuilder>
		implements AuditObservationHandler<T>, InitializingBean {

	private final AuditEventPublisher auditEventPublisher;

	private final AuditIdProvider<String> auditIdProvider;

	private AuditContextProvider auditContextProvider;

	private AuditPrincipalProvider auditPrincipalProvider;

	public ModelAuditObservationHandler(AuditEventPublisher auditEventPublisher) {
		this.auditEventPublisher = auditEventPublisher;
		this.auditIdProvider = AuditIdProvider.DEFAULT;
	}

	protected ModelAuditObservationHandler(AuditEventPublisher auditEventPublisher,
			AuditIdProvider<String> auditIdProvider, AuditContextProvider auditContextProvider,
			AuditPrincipalProvider auditPrincipalProvider) {
		this.auditEventPublisher = auditEventPublisher;
		this.auditIdProvider = auditIdProvider == null ? AuditIdProvider.DEFAULT : auditIdProvider;
		this.auditContextProvider = auditContextProvider;
		this.auditPrincipalProvider = auditPrincipalProvider;
	}

	@Override
	public void afterPropertiesSet() throws Exception {
		Assert.notNull(auditEventPublisher, "An auditEventPublisher must be set");
	}

	@Override
	public void onStart(T context) {
		context.put(START_TIME, Instant.now());
	}

	@Override
	public void onStop(T context) {
		// 构建开始
		H builder = createBuilder(context);

		// 时间戳
		builder.id(auditIdProvider.generateId()).startTime((context.get(START_TIME))).endTime(Instant.now());
		// Type
		AuditEvent.Type type = type();
		builder.type(type);

		// 操作主体
		if (auditPrincipalProvider != null) {
			builder.principal(auditPrincipalProvider.getPrincipal());
		}

		// 调用会话上下文
		if (auditContextProvider != null) {
			builder.context(auditContextProvider.getContext());
		}

		// 事件状态
		Throwable throwable = context.getError();
		if (throwable != null) {
			builder.status(AuditEventSupport.getStatus(throwable)).errorMessage(throwable.getMessage());
		}
		else {
			builder.status(AuditEvent.Status.SUCCESS);
		}

		// request
		request(context, builder);

		// response
		response(context, builder);

		postStop(context, builder);

		// 发布审计事件
		auditEventPublisher.publish(builder.build());
	}

	protected void postStop(T context, H builder) {
	}

	protected abstract AuditEvent.Type type();

	/**
	 * 创建AuditModelEvent构造器
	 * @param context 上下文
	 * @return 构造器
	 */
	protected abstract H createBuilder(T context);

	protected abstract void request(T context, H builder);

	protected abstract void response(T context, H builder);

}
