package cn.iocoder.yudao.module.cms.listener.event;


import cn.iocoder.yudao.module.cms.service.content.IContent;
import lombok.Getter;
import org.springframework.context.ApplicationEvent;

import java.io.Serial;

@Getter
public class AfterContentToPublishEvent extends ApplicationEvent {

	@Serial
	private static final long serialVersionUID = 1L;

	private final IContent<?> content;

	private final Long tenantId;

	public AfterContentToPublishEvent(Object source, IContent<?> content, Long tenantId) {
		super(source);
		this.content = content;
		this.tenantId = tenantId;
	}
}
