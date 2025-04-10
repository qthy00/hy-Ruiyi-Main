package cn.iocoder.yudao.module.cms.listener.event;


import cn.iocoder.yudao.module.cms.dal.dataobject.site.CmsSiteDO;
import lombok.Getter;
import org.springframework.context.ApplicationEvent;

import java.io.Serial;

@Getter
public class BeforeSiteDeleteEvent extends ApplicationEvent {

	@Serial
	private static final long serialVersionUID = 1L;
	
	private final CmsSiteDO site;
	
	public BeforeSiteDeleteEvent(Object source, CmsSiteDO site) {
		super(source);
		this.site = site;
	}
}
