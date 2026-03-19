package cn.iocoder.yudao.module.cms.listener.event;

import cn.iocoder.yudao.module.cms.dal.dataobject.column.CmsColumnDO;
import cn.iocoder.yudao.module.system.api.user.dto.AdminUserRespDTO;
import lombok.Getter;
import org.springframework.context.ApplicationEvent;

import java.io.Serial;

@Getter
public class BeforeCatalogDeleteEvent extends ApplicationEvent {
	
	@Serial
	private static final long serialVersionUID = 1L;

	private final CmsColumnDO catalog;
	
	private final AdminUserRespDTO operator;
	
	public BeforeCatalogDeleteEvent(Object source, CmsColumnDO catalog, AdminUserRespDTO operator) {
		super(source);
		this.catalog = catalog;
		this.operator = operator;
	}
}
