package cn.iocoder.yudao.module.cms.listener.event;

import cn.iocoder.yudao.module.cms.dal.dataobject.column.CmsColumnDO;
import lombok.Getter;
import org.springframework.context.ApplicationEvent;

import java.io.Serial;
import java.util.List;

@Getter
public class AfterCatalogMoveEvent extends ApplicationEvent {
	
	@Serial
	private static final long serialVersionUID = 1L;

	private final CmsColumnDO fromCatalog;
	
	private final CmsColumnDO toCatalog;
	
	private final List<CmsColumnDO> childrenCatalogs;
	
	public AfterCatalogMoveEvent(Object source, CmsColumnDO fromCatalog, CmsColumnDO toCatalog, List<CmsColumnDO> children) {
		super(source);
		this.fromCatalog = fromCatalog;
		this.toCatalog = toCatalog;
		this.childrenCatalogs = children;
	}
}
