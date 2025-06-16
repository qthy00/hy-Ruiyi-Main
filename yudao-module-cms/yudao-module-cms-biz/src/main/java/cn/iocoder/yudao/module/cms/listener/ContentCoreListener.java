package cn.iocoder.yudao.module.cms.listener;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.cms.dal.dataobject.column.CmsColumnDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.BCmsContent;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.CmsContentDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.CmsQuestionAssignDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.contentRela.CmsContentRelaDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.publishPipe.CmsPublishPipeDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.resource.CmsResourceDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.site.CmsSiteDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.siteProperty.CmsSitePropertyDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.template.CmsTemplateDO;
import cn.iocoder.yudao.module.cms.dal.mysql.content.CmsQuestionAssignMapper;
import cn.iocoder.yudao.module.cms.enums.ContentCopyType;
import cn.iocoder.yudao.module.cms.fixed.ContentStatus;
import cn.iocoder.yudao.module.cms.listener.event.*;
import cn.iocoder.yudao.module.cms.service.advertisement.CmsPageWidgetService;
import cn.iocoder.yudao.module.cms.service.column.CmsColumnService;
import cn.iocoder.yudao.module.cms.service.content.CmsContentService;
import cn.iocoder.yudao.module.cms.service.contentRela.CmsContentRelaService;
import cn.iocoder.yudao.module.cms.service.internal.impl.InternalDataType_Content;
import cn.iocoder.yudao.module.cms.service.publishPipe.CmsPublishPipeService;
import cn.iocoder.yudao.module.cms.service.resource.CmsResourceService;
import cn.iocoder.yudao.module.cms.service.site.CmsSiteService;
import cn.iocoder.yudao.module.cms.service.siteProperty.CmsSitePropertyService;
import cn.iocoder.yudao.module.cms.service.template.CmsTemplateService;
import cn.iocoder.yudao.module.cms.utils.InternalUrlUtils;
import cn.iocoder.yudao.module.cms.utils.SiteUtils;
import cn.iocoder.yudao.module.system.async.AsyncTaskManager;
import cn.iocoder.yudao.module.system.fixed.dict.YesOrNo;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.github.yulichang.wrapper.MPJLambdaWrapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Slf4j
@Component
@RequiredArgsConstructor
public class ContentCoreListener {

	private final CmsSiteService siteService;
	
	private final CmsSitePropertyService sitePropertyService;
	
	private final CmsColumnService catalogService;

	private final CmsPublishPipeService publishPipeService;

	private final CmsContentService contentService;
	
	private final CmsResourceService resourceService;
	
	private final CmsPageWidgetService pageWidgetService;
	
	private final CmsTemplateService templateService;
	
	private final CmsContentRelaService contentRelaService;

	private final AsyncTaskManager asyncTaskManager;

	private final CmsQuestionAssignMapper questionAssignMapper;

	@EventListener
	public void beforeSiteDelete(BeforeSiteDeleteEvent event) {
		CmsSiteDO site = event.getSite();
		Long siteId = event.getSite().getId();
		int pageSize = 500;
		// 删除发布通道
		this.publishPipeService.deletePublishPipeBySite(site);
		// 删除页面部件
		AsyncTaskManager.setTaskProgressInfo(90, "正在删除页面部件数据");
		this.pageWidgetService.deletePageWidgetBySiteId(siteId);
		// 删除内容数据
		try {
			long total = this.contentService.dao().countBySiteId(siteId);
			for (long i = 0; i * pageSize < total; i++) {
				AsyncTaskManager.setTaskProgressInfo((int)  (i * pageSize * 100 / total), "正在删除内容数据：" + (i * pageSize) + "/" + total);
				List<Long> contentIds = this.contentService.dao()
						.pageBySiteId(
								new Page<>(0, pageSize, false),
								siteId,
								List.of(CmsContentDO::getId)
						).getRecords().stream().map(CmsContentDO::getId).toList();
				this.contentService.dao().removeBatchByIds(contentIds);
			}
			// 删除备份内容数据
			total = this.contentService.dao().countBackupBySiteId(siteId);
			for (long i = 0; i * pageSize < total; i++) {
				AsyncTaskManager.setTaskProgressInfo((int)  (i * pageSize * 100 / total), "正在删除内容备份数据：" + (i * pageSize) + "/" + total);
				List<Long> backupIds = this.contentService.dao()
						.pageBackupBySiteId(
								new Page<>(0, pageSize, false),
								siteId,
								List.of(BCmsContent::getId)
						).getRecords().stream().map(BCmsContent::getBackupId).toList();
				this.contentService.dao().removeBackupBatchByIds(backupIds);
			}
		} catch (Exception e) {
			AsyncTaskManager.addErrMessage("删除内容错误：" + e.getMessage());
			log.error("Delete cms_content failed on site[{}] delete.", siteId, e);
		}
		// 删除资源数据
		try {
			long total = this.resourceService.selectCountBySiteId(siteId);
			for (long i = 0; i * pageSize < total; i++) {
				AsyncTaskManager.setTaskProgressInfo((int)  (i * pageSize * 100 / total), "正在删除资源数据：" + (i * pageSize) + "/" + total);
				LambdaQueryWrapper<CmsResourceDO> wrapper = new LambdaQueryWrapper<CmsResourceDO>()
						.eq(CmsResourceDO::getSiteId, siteId).last("limit " + pageSize);
				this.resourceService.deleteByQuery(wrapper);
			}
		} catch (Exception e) {
			AsyncTaskManager.addErrMessage("删除资源数据错误：" + e.getMessage());
			log.error("Delete cms_resource failed on site[{}] delete.", siteId, e);
		}
		// 删除栏目
		try {
			long total = this.catalogService.selectCountBySiteId(siteId);

			for (long i = 0; i * pageSize < total; i++) {
				AsyncTaskManager.setTaskProgressInfo((int)  (i * pageSize * 100 / total), "正在删除栏目数据：" + (i * pageSize) + "/" + total);
				LambdaQueryWrapper<CmsColumnDO> query = new LambdaQueryWrapper<CmsColumnDO>()
						.eq(CmsColumnDO::getSiteId, siteId).last("limit " + pageSize);
				this.catalogService.deleteByQuery(query);
			}
		} catch (Exception e) {
			AsyncTaskManager.addErrMessage("删除栏目数据错误：" + e.getMessage());
			log.error("Delete cms_resource failed on site[{}] delete.", siteId, e);
		}
		// 删除站点扩展属性
		try {
			long total = this.sitePropertyService.selectCountBySiteId(siteId);
			for (long i = 0; i * pageSize < total; i++) {
				AsyncTaskManager.setTaskProgressInfo((int)  (i * pageSize * 100 / total), "正在删除站点扩展属性数据：" + (i * pageSize) + "/" + total);
				LambdaQueryWrapper<CmsSitePropertyDO> query = new LambdaQueryWrapper<CmsSitePropertyDO>()
						.eq(CmsSitePropertyDO::getSiteId, siteId).last("limit " + pageSize);
				this.sitePropertyService.deleteByQuery(query);
			}
		} catch (Exception e) {
			AsyncTaskManager.addErrMessage("删除站点扩展属性错误：" + e.getMessage());
			log.error("Delete site properties failed on site[{}] delete.", siteId, e);
		}
		// 删除模板数据
		try {
			long total = this.templateService.selectCountBySiteId(siteId);
			for (long i = 0; i * pageSize < total; i++) {
				AsyncTaskManager.setTaskProgressInfo((int)  (i * pageSize * 100 / total), "正在删除模板数据：" + (i * pageSize) + "/" + total);
				LambdaQueryWrapper<CmsTemplateDO> wrapper = new LambdaQueryWrapper<CmsTemplateDO>()
						.eq(CmsTemplateDO::getSiteId, siteId).last("limit " + pageSize);
				this.templateService.deleteByQuery(wrapper);
			}
		} catch (Exception e) {
			AsyncTaskManager.addErrMessage("删除模板数据错误：" + e.getMessage());
			log.error("Delete templates failed on site[{}] delete.", siteId, e);
		}
		// 删除内容关联表数据
		try {
			long total = this.contentRelaService.selectCountBySiteId(siteId);
			for (long i = 0; i * pageSize < total; i++) {
				AsyncTaskManager.setTaskProgressInfo((int)  (i * pageSize * 100 / total), "正在内容关联表数据：" + (i * pageSize) + "/" + total);
				LambdaQueryWrapper<CmsContentRelaDO> wrapper = new LambdaQueryWrapper<CmsContentRelaDO>()
						.eq(CmsContentRelaDO::getSiteId, siteId).last("limit " + pageSize);
				this.contentRelaService.deleteByQuery(wrapper);
			}
		} catch (Exception e) {
			AsyncTaskManager.addErrMessage("删除内容关联表数据错误：" + e.getMessage());
			log.error("Delete content relatives failed on site[{}] delete.", siteId, e);
		}
	}

	@EventListener
	public void afterSiteDelete(AfterSiteDeleteEvent event) {
		CmsSiteDO site = event.getSite();
		this.publishPipeService.deletePublishPipeBySite(site);
	}

	@EventListener
	public void afterCatalogSave(AfterCatalogSaveEvent event) {
		CmsColumnDO catalog = event.getCatalog();
		// 栏目路径变更，各发布通道路径变更
		if (!event.getOldPath().equals(catalog.getClassUrl())) {
			List<CmsPublishPipeDO> publishPipes = this.publishPipeService.getPublishPipeList(catalog.getSiteId());
			if (!publishPipes.isEmpty()) {
				CmsSiteDO site = this.siteService.getSite(catalog.getSiteId());
				for (CmsPublishPipeDO publishPipe : publishPipes) {
					String siteRoot = SiteUtils.getSiteRoot(site, publishPipe.getCode());
					String from = siteRoot + event.getOldPath();
					String to = siteRoot + catalog.getClassUrl();
					try {
						Files.move(Paths.get(from), Paths.get(to), StandardCopyOption.REPLACE_EXISTING);
					} catch (IOException e) {
						log.error("Move {} to {} failed!", from, to);
					}
				}
			}
		}
	}

	@EventListener
	public void beforeCatalogDelete(BeforeCatalogDeleteEvent event) {
		CmsColumnDO catalog = event.getCatalog();
		// 删除栏目内容
		this.contentService.deleteContentsByCatalog(catalog.getId(), catalog.getParentList(), true, event.getOperator());
		// 删除页面部件
		this.pageWidgetService.deletePageWidgetsByCatalog(catalog.getParentList());
	}

	@EventListener
	public void onCatalogClear(OnCatalogClearEvent event) {
		CmsColumnDO catalog = event.getCatalog();
		// 删除栏目内容
		this.contentService.deleteContentsByCatalog(catalog.getId(), catalog.getParentList(), false, event.getOperator());
		// 删除页面部件
		this.pageWidgetService.deletePageWidgetsByCatalog(catalog.getParentList());
	}

	@EventListener
	public void onCatalogMergeEvent(OnCatalogMergeEvent event) {
		CmsColumnDO targetCatalog = event.getTargetCatalog();
		int pageSize = 200;
		MPJLambdaWrapper<CmsContentDO> wrapper = new MPJLambdaWrapper<CmsContentDO>()
				.leftJoin(CmsQuestionAssignDO.class, CmsQuestionAssignDO::getInfoId, CmsContentDO::getId);

		for (CmsColumnDO mergeCatalog : event.getMergeCatalogs()) {
			long lastContentId = 0;
			long count = 0;
			long total = contentService.getContentCountByQuery(
					wrapper.eq(CmsQuestionAssignDO::getCategoryId, mergeCatalog.getId())
			);
			if (total == 0) {
				continue;
			}
			while (true) {
				wrapper.eq(CmsQuestionAssignDO::getCategoryId, mergeCatalog.getId())
						.gt(CmsContentDO::getId, lastContentId)
						.orderByAsc(CmsContentDO::getId);
				PageParam pageParam = new PageParam().setPageNo(1).setPageSize(pageSize);
				PageResult<CmsContentDO> page = contentService.getContentPageByQuery(pageParam, wrapper);
				if (!page.getList().isEmpty()) {
					for (CmsContentDO content : page.getList()) {
						AsyncTaskManager.setTaskProgressInfo((int) (count * 100 / total),
								"正在合并内容：" + mergeCatalog.getName() + "[" + count + " / " + total + "]");
						this.contentService.moveContent(content,null, BeanUtils.toBean(targetCatalog, CmsColumnDO.class), event.getOperator());
						count++;
					}
					lastContentId = page.getList().get(page.getList().size() - 1).getId();
				}
				if (page.getList().size() < pageSize) {
					break;
				}
			}
		}
	}

	@EventListener
	public void afterContentDelete(AfterContentDeleteEvent event) {
		contentRelaService.onContentDelete(event.getContent().getContentEntity().getId());
	}

	@EventListener
	public void afterContentOffline(AfterContentOfflineEvent event) {
		final Long contentId = event.getContent().getContentEntity().getId();
		final String operator = event.getContent().getOperatorUName();
		asyncTaskManager.execute(() -> {
			List<CmsContentDO> toUpdateList = new ArrayList<>();
			// 映射关联内容同步下线
			List<CmsContentDO> mappingList = contentService.dao().lambdaQuery()
					.gt(CmsContentDO::getCopyType, ContentCopyType.Mapping)
					.eq(CmsContentDO::getCopyId, contentId)
					.list();

			for (CmsContentDO c : mappingList) {
				if (ContentStatus.PUBLISHED.equals(c.getStatus())) {
					List<CmsQuestionAssignDO> list = questionAssignMapper.selectList(CmsQuestionAssignDO::getInfoId, c.getId());
					Set<Long> catalogIds = list.stream().map(CmsQuestionAssignDO::getCategoryId).collect(Collectors.toSet());
					if (!catalogIds.isEmpty()) {
						Map<Long, CmsColumnDO> catalogMap = catalogService.getCatalogMap(catalogIds);
						List<CmsColumnDO> catalogs = new ArrayList<>(catalogMap.values());
						contentService.deleteStaticFiles(c, catalogs);
					}
				}
				c.setStatus(ContentStatus.OFFLINE);
				c.setUpdater(operator);
				toUpdateList.add(c);
			}

			// 标题内容同步下线
			String internalUrl = InternalUrlUtils.getInternalUrl(InternalDataType_Content.ID, contentId);
			List<CmsContentDO> linkList = contentService.dao().lambdaQuery()
					.eq(CmsContentDO::getLinkFlag, YesOrNo.YES)
					.eq(CmsContentDO::getRedirectUrl, internalUrl)
					.list();

			for (CmsContentDO c : linkList) {
				c.setStatus(ContentStatus.OFFLINE);
				c.setUpdater(operator);
				toUpdateList.add(c);
			}
			// 一次性批量更新
			if (!toUpdateList.isEmpty()) {
				contentService.dao().updateBatchById(toUpdateList);
			}
		});
	}

}
