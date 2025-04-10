package cn.iocoder.yudao.module.cms.listener.event;

import cn.iocoder.yudao.module.cms.dal.dataobject.content.CmsContentDO;
import lombok.Getter;
import org.springframework.context.ApplicationEvent;

import java.io.Serial;

@Getter
public class AfterContentCopyEvent extends ApplicationEvent {

	@Serial
	private static final long serialVersionUID = 1L;

	private final CmsContentDO sourceContent;

	private final CmsContentDO copyContent;

	private boolean add;

	public AfterContentCopyEvent(Object source, CmsContentDO sourceContent, CmsContentDO copyContent) {
		super(source);
		this.sourceContent = sourceContent;
		this.copyContent = copyContent;
	}
}
