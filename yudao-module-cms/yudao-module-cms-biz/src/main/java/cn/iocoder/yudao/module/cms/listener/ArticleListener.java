package cn.iocoder.yudao.module.cms.listener;

import cn.iocoder.yudao.module.cms.controller.admin.content.vo.article.ArticleVO;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.article.BCmsArticle;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.article.CmsArticleDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.site.CmsSiteDO;
import cn.iocoder.yudao.module.cms.listener.event.AfterContentEditorInitEvent;
import cn.iocoder.yudao.module.cms.listener.event.BeforeSiteDeleteEvent;
import cn.iocoder.yudao.module.cms.service.content.IArticleBodyFormat;
import cn.iocoder.yudao.module.cms.service.content.article.CmsArticleService;
import cn.iocoder.yudao.module.system.async.AsyncTaskManager;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Objects;

@Slf4j
@Component
@RequiredArgsConstructor
public class ArticleListener {

	private final CmsArticleService articleService;

	@EventListener
	public void beforeSiteDelete(BeforeSiteDeleteEvent event) {
		CmsSiteDO site = event.getSite();
		Long siteId = site.getId();
		int pageSize = 1000;
		// 删除文章数据
		try {
			long total = articleService.dao().countBySiteId(siteId);
			for (long i = 0; i * pageSize < total; i++) {
				AsyncTaskManager.setTaskProgressInfo((int)  (i * pageSize * 100 / total), "正在删除文章数据：" + (i * pageSize) + "/" + total);

				List<Long> contentIds = articleService.dao().pageBySiteId(
						new Page<>(0, pageSize, false),
						siteId,
						List.of(CmsArticleDO::getContentId)
				).getRecords().stream().map(CmsArticleDO::getContentId).toList();
				articleService.dao().removeBatchByIds(contentIds);
			}
		} catch (Exception e) {
			AsyncTaskManager.addErrMessage("删除文章数据错误：" + e.getMessage());
			log.error("Delete article failed on site[{}] delete.", siteId, e);
		}
		// 删除文章备份数据
		try {
			long total = articleService.dao().countBackupBySiteId(siteId);
			for (long i = 0; i * pageSize < total; i++) {
				AsyncTaskManager.setTaskProgressInfo((int)  (i * pageSize * 100 / total), "正在删除文章备份数据：" + (i * pageSize) + "/" + total);
				List<Long> backupIds = articleService.dao().pageBackupBySiteId(
						new Page<>(0, pageSize, false),
						siteId,
						List.of(BCmsArticle::getBackupId)
				).getRecords().stream().map(BCmsArticle::getBackupId).toList();
				articleService.dao().removeBackupBatchByIds(backupIds);
			}
		} catch (Exception e) {
			AsyncTaskManager.addErrMessage("删除文章备份数据错误：" + e.getMessage());
			log.error("Delete backup article failed on site[{}] delete.", site.getId(), e);
		}
	}

	@EventListener
	public void afterContentEditorInit(AfterContentEditorInitEvent event) {
		if (event.getContentVO() instanceof ArticleVO vo) {
			IArticleBodyFormat articleBodyFormat = articleService.getArticleBodyFormat(vo.getFormat());
			if (Objects.nonNull(articleBodyFormat)) {
				vo.setContentHtml(articleBodyFormat.initEditor(vo.getContentHtml()));
			} else {
                log.warn("Unsupported article body format: {}", vo.getFormat());
			}
		}
	}
}
