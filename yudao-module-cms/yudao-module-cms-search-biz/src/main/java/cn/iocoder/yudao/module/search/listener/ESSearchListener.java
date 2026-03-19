package cn.iocoder.yudao.module.search.listener;

import cn.hutool.core.collection.CollUtil;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.question.CmsQuestionDO;
import cn.iocoder.yudao.module.cms.listener.event.*;
import cn.iocoder.yudao.module.cms.service.content.IContent;
import cn.iocoder.yudao.module.search.service.ContentIndexService;
import cn.iocoder.yudao.module.search.service.QuestionIndexService;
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

	private final QuestionIndexService questionIndexService;

	//@EventListener
	//public void afterSiteDelete(AfterSiteDeleteEvent event) throws IOException {
	//	if (contentIndexService.isElasticSearchUnavailable()) {
	//		return;
	//	}
	//	contentIndexService.deleteIndex(event.getSite().getId());
	//}

	//@EventListener
	//public void afterSiteAdd(AfterSiteAddEvent event) {
	//	if (contentIndexService.isElasticSearchUnavailable()) {
	//		return;
	//	}
	//	contentIndexService.createIndex(event.getSite().getId());
	//}

	//@EventListener
	//public void afterContentDelete(AfterContentDeleteEvent event) {
	//	if (contentIndexService.isElasticSearchUnavailable()) {
	//		return;
	//	}
	//	CmsContentDO content = event.getContent().getContentEntity();
	//	try {
	//		this.contentIndexService.deleteContentDoc(content.getSiteId(), List.of(content.getId()));
	//	} catch (ElasticsearchException | IOException e) {
	//		log.error("Delete es index document failed: {}", content.getId(), e);
	//	}
	//}
	@EventListener
	public void afterQuestionSave(AfterQuestionSaveEvent event) throws IOException {
		if (questionIndexService.isElasticSearchUnavailable()) {
			return;
		}
		Long siteId = event.getSiteId();
		if(CollUtil.isNotEmpty(event.getDeleteIds())){
			questionIndexService.bulkDeleteQuestions(event.getDeleteIds(), siteId);
		}
		List<CmsQuestionDO> questions = event.getQuestions();
		this.questionIndexService.bulkUpsertQuestions(questions, siteId);
	}


	@EventListener
	public void afterContentPublish(AfterContentPublishEvent event) {
		if (contentIndexService.isElasticSearchUnavailable()) {
			return;
		}
		IContent<?> content = event.getContent();
		this.contentIndexService.createContentDoc(content);
	}

	//@EventListener
	//public void afterContentOfflineEvent(AfterContentOfflineEvent event) {
	//	if (contentIndexService.isElasticSearchUnavailable()) {
	//		return;
	//	}
	//	CmsContentDO content = event.getContent().getContentEntity();
	//	try {
	//		this.contentIndexService.deleteContentDoc(content.getSiteId(), List.of(content.getId()));
	//	} catch (ElasticsearchException | IOException e) {
	//		log.error("Delete es index document failed: {}", content.getId(), e);
	//	}
	//}

	//@EventListener
	//public void afterCatalogMoveEvent(AfterCatalogMoveEvent event) {
	//	if (contentIndexService.isElasticSearchUnavailable()) {
	//		return;
	//	}
	//	try {
	//		this.contentIndexService.rebuildCatalog(event.getFromCatalog(), true);
	//	} catch (InterruptedException e) {
	//		throw new RuntimeException(e);
	//	}
	//}
}
