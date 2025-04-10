package cn.iocoder.yudao.module.cms.listener.event;


import cn.iocoder.yudao.module.cms.dal.dataobject.column.CmsColumnDO;
import lombok.Getter;
import org.springframework.context.ApplicationEvent;

import java.io.Serial;

@Getter
public class AfterCatalogDeleteEvent extends ApplicationEvent {
	
	@Serial
	private static final long serialVersionUID = 1L;

	private final CmsColumnDO catalog;
	
	public AfterCatalogDeleteEvent(Object source, CmsColumnDO catalog) {
		super(source);
		this.catalog = catalog;
	}
}
