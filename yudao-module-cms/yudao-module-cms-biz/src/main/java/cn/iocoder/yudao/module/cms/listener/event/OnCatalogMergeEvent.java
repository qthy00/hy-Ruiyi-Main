package cn.iocoder.yudao.module.cms.listener.event;

import cn.iocoder.yudao.module.cms.dal.dataobject.column.CmsColumnDO;
import cn.iocoder.yudao.module.system.api.user.dto.AdminUserRespDTO;
import lombok.Getter;
import lombok.Setter;
import org.springframework.context.ApplicationEvent;

import java.util.List;

@Getter
@Setter
public class OnCatalogMergeEvent extends ApplicationEvent {

	private CmsColumnDO targetCatalog;

	private List<CmsColumnDO> mergeCatalogs;

	private AdminUserRespDTO operator;

	public OnCatalogMergeEvent(Object source, CmsColumnDO targetCatalog, List<CmsColumnDO> mergeCatalogs, AdminUserRespDTO operator) {
		super(source);
		this.targetCatalog = targetCatalog;
		this.mergeCatalogs = mergeCatalogs;
		this.operator = operator;
	}
}
