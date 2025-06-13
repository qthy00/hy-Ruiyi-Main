
package cn.iocoder.yudao.module.cms.listener;

import cn.hutool.core.collection.CollUtil;
import cn.iocoder.yudao.module.cms.dal.dataobject.column.CmsColumnDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.application.CmsApplicationDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.article.CmsArticleDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.site.CmsSiteDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.words.CmsHotWordDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.words.CmsHotWordGroupDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.words.CmsTagWordDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.words.CmsTagWordGroupDO;
import cn.iocoder.yudao.module.cms.enums.ContentCopyType;
import cn.iocoder.yudao.module.cms.listener.event.BeforeContentSaveEvent;
import cn.iocoder.yudao.module.cms.listener.event.BeforeSiteDeleteEvent;
import cn.iocoder.yudao.module.cms.service.content.IContent;
import cn.iocoder.yudao.module.cms.service.content.impl.ApplicationContentType;
import cn.iocoder.yudao.module.cms.service.content.impl.ArticleContentType;
import cn.iocoder.yudao.module.cms.service.property.impl.HotWordGroupsProperty;
import cn.iocoder.yudao.module.cms.service.site.CmsSiteService;
import cn.iocoder.yudao.module.cms.service.words.*;
import cn.iocoder.yudao.module.system.async.AsyncTaskManager;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import java.util.*;

@Slf4j
@Component
@RequiredArgsConstructor
public class WordEventListener {

	private final CmsSensitiveWordService sensitiveWordService;

	private final CmsHotWordService hotWordService;

	private final CmsHotWordGroupService hotWordGroupService;

	private final CmsTagWordService tagWordService;

	private final CmsTagWordGroupService tagWordGroupService;

	private final CmsErrorProneWordService errorProneWordService;

	private final CmsSiteService siteService;

	@EventListener
	public void beforeContentSave(BeforeContentSaveEvent event) {
		IContent<?> content = event.getContent();
		Map<Long, CmsColumnDO> catalogMap = event.getCatalogMap();
		// 跳过链接内容或映射内容
		if (content.getContentEntity().isLinkContent()
				|| ContentCopyType.isMapping(content.getContentEntity().getCopyType())) {
			return;
		}

		// 获取内容 HTML，并处理
		if (ArticleContentType.ID.equals(content.getContentType())) {
			CmsArticleDO articleDetail = (CmsArticleDO) content.getExtendEntity();
			String processedHtml = processContentHtml(content, articleDetail.getContentHtml(), catalogMap);
			articleDetail.setContentHtml(processedHtml);
		}

		if (ApplicationContentType.ID.equals(content.getContentType())) {
			CmsApplicationDO applicationDO = (CmsApplicationDO) content.getExtendEntity();
			String processedHtml = processContentHtml(content, applicationDO.getContentHtml(), catalogMap);
			applicationDO.setContentHtml(processedHtml);
		}
	}

	private String processContentHtml(IContent<?> content, String contentHtml, Map<Long, CmsColumnDO> catalogMap) {
		// 敏感词处理
		contentHtml = sensitiveWordService.replaceSensitiveWords(contentHtml, null);
		// 易错词处理
		contentHtml = errorProneWordService.replaceErrorProneWords(contentHtml);
		// 热词处理
		CmsSiteDO site = siteService.getSite(content.getSiteId());
		Set<String> groupCodeSet = extractHotWordGroupCodes(catalogMap, site);

		if (CollUtil.isNotEmpty(groupCodeSet)) {
			contentHtml = hotWordService.replaceHotWords(
					contentHtml, site.getId().toString(), groupCodeSet, null, null);
		}

		return contentHtml;
	}

	private Set<String> extractHotWordGroupCodes(Map<Long, CmsColumnDO> catalogMap, CmsSiteDO site) {
		Set<String> groupCodeSet = new HashSet<>();

		if (catalogMap == null || catalogMap.isEmpty()) {
			String[] groupCodes = HotWordGroupsProperty.getHotWordGroupCodes(
					null,
					site.getConfigProps());
			mergeGroupCodes(groupCodeSet, groupCodes);
		} else {
			for (CmsColumnDO catalog : catalogMap.values()) {
				String[] groupCodes = HotWordGroupsProperty.getHotWordGroupCodes(
						catalog.getConfigProps(),
						site.getConfigProps());
				mergeGroupCodes(groupCodeSet, groupCodes);
			}
		}
		return groupCodeSet;
	}

	private void mergeGroupCodes(Set<String> groupCodeSet, String[] groupCodes) {
		if (groupCodes != null) {
			for (String code : groupCodes) {
				if (StringUtils.isNotBlank(code)) {
					groupCodeSet.add(code);
				}
			}
		}
	}

	@EventListener
	public void beforeSiteDelete(BeforeSiteDeleteEvent event) {
		Long siteId = event.getSite().getId();
		long pageSize = 500;
		long total = 0;
		try {
			// 删除热词分组数据
			total = this.hotWordGroupService.selectCountByOwner(siteId);
			for (int i = 0; i * pageSize < total; i++) {
				AsyncTaskManager.setTaskProgressInfo((int) (i * pageSize * 100 / total),
						"正在删热词分组数据：" + (i * pageSize) + "/" + total);
				LambdaQueryWrapper<CmsHotWordGroupDO> wrapper = new LambdaQueryWrapper<CmsHotWordGroupDO>()
						.eq(CmsHotWordGroupDO::getOwner, siteId)
						.last("limit " + pageSize);
				this.hotWordGroupService.deleteByQuery(wrapper);
			}
		} catch (Exception e) {
			AsyncTaskManager.addErrMessage("删除热词分组数据错误：" + e.getMessage());
			log.error("Delete hot word group failed on site[{}] delete", siteId);
		}
		try {
			// 删除热词数据
			total = this.hotWordService.selectCountByOwner(siteId);
			for (int i = 0; i * pageSize < total; i++) {
				AsyncTaskManager.setTaskProgressInfo((int) (i * pageSize * 100 / total),
						"正在删热词数据：" + (i * pageSize) + "/" + total);
				LambdaQueryWrapper<CmsHotWordDO> wrapper = new LambdaQueryWrapper<CmsHotWordDO>()
						.eq(CmsHotWordDO::getOwner, siteId)
						.last("limit " + pageSize);
				this.hotWordService.deleteByQuery(wrapper);
			}
		} catch (Exception e) {
			AsyncTaskManager.addErrMessage("删除热词数据错误：" + e.getMessage());
			log.error("Delete hot word failed on site[{}] delete", siteId);
		}
		try {
			// 删除TAG词分组数据
			total = this.tagWordGroupService.selectCountByOwner(siteId);
			for (int i = 0; i * pageSize < total; i++) {
				AsyncTaskManager.setTaskProgressInfo((int) (i * pageSize * 100 / total),
						"正在删除TAG词分组数据：" + (i * pageSize) + "/" + total);
				LambdaQueryWrapper<CmsTagWordGroupDO> wrapper = new LambdaQueryWrapper<CmsTagWordGroupDO>()
						.eq(CmsTagWordGroupDO::getOwner, siteId).last("limit " + pageSize);
				this.tagWordGroupService.deleteByQuery(wrapper);
			}
		} catch (Exception e) {
			AsyncTaskManager.addErrMessage("删除TAG词分组数据错误：" + e.getMessage());
			log.error("Delete tag word group failed on site[{}] delete", siteId);
		}
		try {
			// 删除TAG词数据
			total = this.tagWordService.selectCountByOwner(siteId);
			for (int i = 0; i * pageSize < total; i++) {
				AsyncTaskManager.setTaskProgressInfo((int) (i * pageSize * 100 / total),
						"正在删除TAG词数据：" + (i * pageSize) + "/" + total);
				LambdaQueryWrapper<CmsTagWordDO> wrapper = new LambdaQueryWrapper<CmsTagWordDO>()
						.eq(CmsTagWordDO::getOwner, siteId).last("limit " + pageSize);
				this.tagWordService.deleteByQuery(wrapper);
			}
		} catch (Exception e) {
			AsyncTaskManager.addErrMessage("删除TAG词数据错误：" + e.getMessage());
			log.error("Delete tag word failed on site[{}] delete", siteId);
		}
	}
}

