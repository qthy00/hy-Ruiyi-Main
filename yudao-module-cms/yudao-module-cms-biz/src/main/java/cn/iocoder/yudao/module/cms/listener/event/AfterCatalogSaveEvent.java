package cn.iocoder.yudao.module.cms.listener.event;


import cn.iocoder.yudao.module.cms.dal.dataobject.column.CmsColumnDO;
import lombok.Getter;
import org.springframework.context.ApplicationEvent;

import java.io.Serial;
import java.util.Map;

@Getter
public class AfterCatalogSaveEvent extends ApplicationEvent {

	@Serial
	private static final long serialVersionUID = 1L;

	private final String oldPath;

	private final Map<String, Object> extendParams;

	private final CmsColumnDO catalog;

	public AfterCatalogSaveEvent(Object source, CmsColumnDO catalog, String oldPath, Map<String, Object> extendParams) {
		super(source);
		this.catalog = catalog;
		this.oldPath = oldPath;
		this.extendParams = extendParams;
	}
}
