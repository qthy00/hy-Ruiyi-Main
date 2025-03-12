package cn.iocoder.yudao.module.cms.service.words;

import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.CmsArticleDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.site.CmsSiteDO;
import cn.iocoder.yudao.module.cms.enums.ContentCopyType;
import cn.iocoder.yudao.module.cms.mq.ContentSendMessage;
import cn.iocoder.yudao.module.cms.mq.dto.MqContentDTO;
import cn.iocoder.yudao.module.cms.mq.dto.MqExtendEntityDTO;
import cn.iocoder.yudao.module.cms.service.content.IContent;
import cn.iocoder.yudao.module.cms.service.content.impl.ArticleContentType;
import cn.iocoder.yudao.module.cms.service.property.impl.HotWordGroupsProperty;
import cn.iocoder.yudao.module.cms.service.site.CmsSiteService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Objects;

/**
 * @author Lilia
 * @Description
 * @date 2025/3/4 06:41
 **/
@Slf4j
@Component
@RequiredArgsConstructor
public class WordEventService {
    private final CmsSensitiveWordService sensitiveWordService;

    private final CmsHotWordService hotWordService;

    private final CmsHotWordGroupService hotWordGroupService;

    private final CmsTagWordService tagWordService;

    private final CmsTagWordGroupService tagWordGroupService;

    private final CmsErrorProneWordService errorProneWordService;

    private final CmsSiteService siteService;

    public void beforeContentSave(ContentSendMessage message) {
        MqExtendEntityDTO entity = message.getExtendEntity();
        MqContentDTO content = message.getContent();
        if (ArticleContentType.ID.equals(content.getContentType()) && !content.isLinkContent()
                && !ContentCopyType.isMapping(content.getCopyType())) {
            CmsArticleDO articleDetail = BeanUtils.toBean(entity, CmsArticleDO.class);
            String contentHtml = articleDetail.getContentHtml();
            // 敏感词处理
            contentHtml = sensitiveWordService.replaceSensitiveWords(contentHtml, null);
            // 易错词处理
            contentHtml = errorProneWordService.replaceErrorProneWords(contentHtml);
            // 热词处理
            CmsSiteDO site = siteService.getSite(content.getSiteId());
            String[] groupCodes = HotWordGroupsProperty.getHotWordGroupCodes(message.getCatalog().getConfigProps(), site.getConfigProps());
            if (Objects.nonNull(groupCodes) && groupCodes.length > 0) {
                contentHtml = hotWordService.replaceHotWords(contentHtml, site.getId().toString(), groupCodes, null, null);
            }
            articleDetail.setContentHtml(contentHtml);
        }
    }
}
