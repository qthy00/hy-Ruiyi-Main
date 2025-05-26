package cn.iocoder.yudao.module.cms.listener;


import cn.iocoder.yudao.module.cms.dal.dataobject.content.CmsContentDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.site.CmsSiteDO;
import cn.iocoder.yudao.module.cms.fixed.dict.CommentAuditStatus;
import cn.iocoder.yudao.module.cms.listener.event.AfterCommentSubmitEvent;
import cn.iocoder.yudao.module.cms.listener.event.BeforeCommentSubmitEvent;
import cn.iocoder.yudao.module.cms.service.ContentDynamicDataService;
import cn.iocoder.yudao.module.cms.service.content.CmsContentService;
import cn.iocoder.yudao.module.cms.service.property.impl.EnableCommentAudit;
import cn.iocoder.yudao.module.cms.service.site.CmsSiteService;
import lombok.RequiredArgsConstructor;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class CommentEventListener {

	public static final String COMMENT_SOURCE_TYPE_CONTENT = "cms_content";

	private final ContentDynamicDataService contentDynamicDataService;

	private final CmsContentService contentService;

	private final CmsSiteService siteService;

	@EventListener
	public void beforeCommentSubmit(BeforeCommentSubmitEvent event) {
		//if (!COMMENT_SOURCE_TYPE_CONTENT.equals(event.getComment().getSourceType())) {
		//	return;
		//}
		//Optional<CmsContentDO> opt = this.contentService.dao().lambdaQuery()
		//		.select(List.of(CmsContentDO::getSiteId))
		//		.eq(CmsContentDO::getId, event.getComment().getSourceId())
		//		.oneOpt();
		//if (opt.isEmpty()) {
		//	throw new RuntimeException("Comment content not found: " + event.getComment().getSourceId());
		//}
		//CmsSiteDO site = this.siteService.getSite(opt.get().getSiteId());
		//if (!EnableCommentAudit.getValue(site.getConfigProps())) {
		//	event.getComment().setAuditStatus(CommentAuditStatus.PASSED);
		//}
	}

	@EventListener
	public void afterCommentSubmit(AfterCommentSubmitEvent event) {
	//	if (!COMMENT_SOURCE_TYPE_CONTENT.equals(event.getComment().getSourceType())) {
	//		return;
	//	}
	//	Long contentId = Long.valueOf(event.getComment().getSourceId());
	//	this.contentDynamicDataService.increaseCommentCount(contentId);
	}
}
