package cn.iocoder.yudao.module.cms.listener.event;


import cn.iocoder.yudao.module.cms.service.content.IContent;
import lombok.Getter;
import org.springframework.context.ApplicationEvent;

import java.io.Serial;

@Getter
public class AfterContentSaveEvent extends ApplicationEvent {
	
	@Serial
	private static final long serialVersionUID = 1L;
	
	private final IContent<?> content;

	private final boolean add;
	private final Long tenantId;
	
	public AfterContentSaveEvent(Object source, IContent<?> content, boolean add, Long tenantId) {
		super(source);
		this.content = content;
		this.add = add;
		this.tenantId = tenantId;
	}
}
