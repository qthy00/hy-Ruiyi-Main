package cn.iocoder.yudao.module.cms.mq.consumer;

import cn.iocoder.yudao.framework.tenant.core.context.TenantContextHolder;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.CmsContentDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.site.CmsSiteDO;
import cn.iocoder.yudao.module.cms.enums.CommentConstants;
import cn.iocoder.yudao.module.cms.fixed.CommentAuditStatus;
import cn.iocoder.yudao.module.cms.mq.message.CommentSendMessage;
import cn.iocoder.yudao.module.cms.service.ContentDynamicDataService;
import cn.iocoder.yudao.module.cms.service.content.CmsContentService;
import cn.iocoder.yudao.module.cms.service.property.impl.EnableCommentAudit;
import cn.iocoder.yudao.module.cms.service.site.CmsSiteService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitHandler;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

/**
 * @author Lilia
 * @Description
 * @date 2025/3/22 15:49
 **/
@Component
@RabbitListener(queues = CommentSendMessage.QUEUE_COMMENT)
@Slf4j
@RequiredArgsConstructor
public class CommentConsumer {

    public static final String COMMENT_SOURCE_TYPE_CONTENT = CommentConstants.COMMENT_SOURCE_TYPE;

    private final ContentDynamicDataService contentDynamicDataService;

    private final CmsContentService contentService;

    private final CmsSiteService siteService;

    @RabbitHandler
    public void onMessage(CommentSendMessage message) {
        log.info("[onMessage][消息内容({})]", message);
        TenantContextHolder.setTenantId(message.getTenantId());
        switch (message.getMessageType()) {
            case CommentSendMessage.TYPE_BEFORE_SUBMIT:
                if (!COMMENT_SOURCE_TYPE_CONTENT.equals(message.getComment().getSourceType())) {
                    return;
                }
                Optional<CmsContentDO> opt = this.contentService.dao().lambdaQuery()
                        .select(List.of(CmsContentDO::getSiteId))
                        .eq(CmsContentDO::getId, message.getComment().getSourceId())
                        .oneOpt();
                if (opt.isEmpty()) {
                    throw new RuntimeException("Comment content not found: " + message.getComment().getSourceId());
                }
                CmsSiteDO site = this.siteService.getSite(opt.get().getSiteId());
                if (!EnableCommentAudit.getValue(site.getConfigProps())) {
                    message.getComment().setAuditStatus(CommentAuditStatus.PASSED);
                }
                break;
            case CommentSendMessage.TYPE_AFTER_SUBMIT:
                if (!COMMENT_SOURCE_TYPE_CONTENT.equals(message.getComment().getSourceType())) {
                    return;
                }
                Long contentId = Long.valueOf(message.getComment().getSourceId());
                this.contentDynamicDataService.increaseCommentCount(contentId);
                break;
            default:
                log.error("[onMessage][消息内容({})]", message);
                break;
        }
    }
}

