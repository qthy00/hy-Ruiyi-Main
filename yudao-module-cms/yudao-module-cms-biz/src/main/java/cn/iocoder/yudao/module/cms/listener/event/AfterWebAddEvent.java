package cn.iocoder.yudao.module.cms.listener.event;

import cn.iocoder.yudao.module.cms.controller.admin.site.vo.CmsSiteSaveReqVO;
import cn.iocoder.yudao.module.cms.dal.dataobject.site.CmsSiteDO;
import lombok.Getter;
import org.springframework.context.ApplicationEvent;

import java.io.Serial;

@Getter
public class AfterWebAddEvent extends ApplicationEvent {

	@Serial
	private static final long serialVersionUID = 1L;

	private final Long appId;
	private final String appName;
	private final String path;
	private final Long siteId;
	private final String pipeCode;


	public AfterWebAddEvent(Object source, Long appId, String appName, String path, Long siteId, String pipeCode) {
		super(source);
		this.appId  = appId;
		this.appName = appName;
		this.path = path;
		this.siteId = siteId;
		this.pipeCode = pipeCode;
	}
}
