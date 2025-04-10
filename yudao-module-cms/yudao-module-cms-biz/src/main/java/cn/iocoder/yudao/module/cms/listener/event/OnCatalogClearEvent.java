package cn.iocoder.yudao.module.cms.listener.event;


import cn.iocoder.yudao.module.cms.dal.dataobject.column.CmsColumnDO;
import cn.iocoder.yudao.module.system.api.user.dto.AdminUserRespDTO;
import lombok.Getter;
import lombok.Setter;
import org.springframework.context.ApplicationEvent;

@Getter
@Setter
public class OnCatalogClearEvent extends ApplicationEvent {

	private CmsColumnDO catalog;

	private AdminUserRespDTO operator;

	public OnCatalogClearEvent(Object source, CmsColumnDO catalog, AdminUserRespDTO operator) {
		super(source);
		this.catalog = catalog;
		this.operator = operator;
	}
}
