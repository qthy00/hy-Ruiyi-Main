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

	public AfterContentToPublishEvent(Object source, IContent<?> content) {
		super(source);
		this.content = content;
	}
}
