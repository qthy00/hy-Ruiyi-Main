package cn.iocoder.yudao.module.cms.listener.event;

import cn.iocoder.yudao.module.cms.controller.admin.site.vo.CmsSiteSaveReqVO;
import cn.iocoder.yudao.module.cms.dal.dataobject.site.CmsSiteDO;
import lombok.Getter;
import org.springframework.context.ApplicationEvent;

import java.io.Serial;

@Getter
public class AfterSiteSaveEvent extends ApplicationEvent {
	
	@Serial
	private static final long serialVersionUID = 1L;
	
	private final CmsSiteSaveReqVO siteDTO;
	
	private final CmsSiteDO site;
	
	public AfterSiteSaveEvent(Object source, CmsSiteDO site, CmsSiteSaveReqVO dto) {
		super(source);
		this.site = site;
		this.siteDTO = dto;
	}
}
