package cn.iocoder.yudao.module.search.listener;

import cn.iocoder.yudao.module.cms.dal.dataobject.content.CmsContentDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.site.CmsSiteDO;
import cn.iocoder.yudao.module.cms.listener.event.*;
import cn.iocoder.yudao.module.cms.service.content.IContent;
import cn.iocoder.yudao.module.search.service.ContentIndexService;
import co.elastic.clients.elasticsearch._types.ElasticsearchException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class ESSearchListener {

	private final ContentIndexService contentIndexService;

	@EventListener
	public void afterSiteDelete(AfterSiteDeleteEvent event) throws IOException {
		if (contentIndexService.isElasticSearchUnavailable()) {
			return;
		}
		contentIndexService.deleteIndex(event.getSite().getId());
	}

	@EventListener
	public void afterSiteAdd(AfterSiteAddEvent event) {
		if (contentIndexService.isElasticSearchUnavailable()) {
			return;
		}
		contentIndexService.createIndex(event.getSite().getId());
	}

	@EventListener
	public void afterContentDelete(AfterContentDeleteEvent event) {
		if (contentIndexService.isElasticSearchUnavailable()) {
			return;
		}
		CmsContentDO content = event.getContent().getContentEntity();
		try {
			this.contentIndexService.deleteContentDoc(content.getSiteId(), List.of(content.getId()));
		} catch (ElasticsearchException | IOException e) {
			log.error("Delete es index document failed: {}", content.getId(), e);
		}
	}

	@EventListener
	public void afterContentPublish(AfterContentPublishEvent event) {
		if (contentIndexService.isElasticSearchUnavailable()) {
			return;
		}
		IContent<?> content = event.getContent();
		this.contentIndexService.createContentDoc(content);
	}

	@EventListener
	public void afterContentOfflineEvent(AfterContentOfflineEvent event) {
		if (contentIndexService.isElasticSearchUnavailable()) {
			return;
		}
		CmsContentDO content = event.getContent().getContentEntity();
		try {
			this.contentIndexService.deleteContentDoc(content.getSiteId(), List.of(content.getId()));
		} catch (ElasticsearchException | IOException e) {
			log.error("Delete es index document failed: {}", content.getId(), e);
		}
	}

	@EventListener
	public void afterCatalogMoveEvent(AfterCatalogMoveEvent event) {
		if (contentIndexService.isElasticSearchUnavailable()) {
			return;
		}
		try {
			this.contentIndexService.rebuildCatalog(event.getFromCatalog(), true);
		} catch (InterruptedException e) {
			throw new RuntimeException(e);
		}
	}
}
