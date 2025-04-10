package cn.iocoder.yudao.module.cms.listener.event;

import cn.iocoder.yudao.module.cms.controller.admin.content.vo.ContentVO;
import lombok.Getter;
import org.springframework.context.ApplicationEvent;

import java.io.Serial;

@Getter
public class AfterContentEditorInitEvent extends ApplicationEvent {
	
	@Serial
	private static final long serialVersionUID = 1L;

	private final ContentVO contentVO;
	
	public AfterContentEditorInitEvent(Object source, ContentVO vo) {
		super(source);
		this.contentVO = vo;
	}
}
