package cn.iocoder.yudao.module.statistic.listener;


import cn.iocoder.yudao.framework.common.util.number.IdUtils;
import cn.iocoder.yudao.framework.tenant.core.context.TenantContextHolder;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.CmsContentDO;
import cn.iocoder.yudao.module.cms.listener.event.*;
import cn.iocoder.yudao.module.statistic.CatalogContentCountByStatus;
import cn.iocoder.yudao.module.statistic.UserContentCountByStatus;
import lombok.RequiredArgsConstructor;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import java.util.Set;

@Component
@RequiredArgsConstructor
public class CmsStatEventListener {

	private final CatalogContentCountByStatus catalogContentCountByStatus;

	private final UserContentCountByStatus userContentCountByStatus;

	private void triggerStatUpdate(CmsContentDO content, Set<Long> catalogIds, Long tenantId) {
		TenantContextHolder.setTenantId(tenantId);

		// 更新栏目内容统计数据
		for (Long catalogId : catalogIds) {
			catalogContentCountByStatus.triggerChange(catalogId);
		}
		if (!IdUtils.validate(content.getContributorId())) {
			// 更新用户内容统计数据
			userContentCountByStatus.triggerChange(content.getCreator(), content.getSiteId());
		}
	}

	@EventListener
	public void afterContentSave(AfterContentSaveEvent event) {
		triggerStatUpdate(event.getContent().getContentEntity(), event.getContent().getCatalogIds(), event.getTenantId());
	}

	@EventListener
	public void afterContentDelete(AfterContentDeleteEvent event) {
		triggerStatUpdate(event.getContent().getContentEntity(), event.getContent().getCatalogIds(), event.getTenantId());
	}

	@EventListener
	public void afterContentToPublish(AfterContentToPublishEvent event) {
		triggerStatUpdate(event.getContent().getContentEntity(), event.getContent().getCatalogIds(), event.getTenantId());
	}

	@EventListener
	public void afterContentPublish(AfterContentPublishEvent event) {
		triggerStatUpdate(event.getContent().getContentEntity(), event.getContent().getCatalogIds(), event.getTenantId());
	}

	@EventListener
	public void afterContentOffline(AfterContentOfflineEvent event) {
		triggerStatUpdate(event.getContent().getContentEntity(), event.getContent().getCatalogIds(), event.getTenantId());
	}
}
