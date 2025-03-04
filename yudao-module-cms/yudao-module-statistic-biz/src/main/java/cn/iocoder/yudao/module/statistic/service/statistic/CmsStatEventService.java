package cn.iocoder.yudao.module.statistic.service.statistic;

import cn.iocoder.yudao.framework.common.util.number.IdUtils;
import cn.iocoder.yudao.module.cms.api.content.dto.CmsContentDTO;
import cn.iocoder.yudao.module.cms.mq.ContentSendMessage;
import cn.iocoder.yudao.module.cms.mq.dto.MqContentDTO;
import cn.iocoder.yudao.module.statistic.CatalogContentCountByStatus;
import cn.iocoder.yudao.module.statistic.UserContentCountByStatus;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * @author Lilia
 * @Description
 * @date 2025/3/4 08:12
 **/
@Slf4j
@Component
@RequiredArgsConstructor
public class CmsStatEventService {

    private final CatalogContentCountByStatus catalogContentCountByStatus;

    private final UserContentCountByStatus userContentCountByStatus;

    private void triggerStatUpdate(MqContentDTO content) {
        // 更新栏目内容统计数据
        catalogContentCountByStatus.triggerChange(content.getCatalogId());
        if (!IdUtils.validate(content.getContributorId())) {
            // 更新用户内容统计数据
            userContentCountByStatus.triggerChange(content.getCreator(), content.getSiteId());
        }
    }

    public void afterContentSave(ContentSendMessage message) {
        triggerStatUpdate(message.getContent());
    }


    public void afterContentDelete(ContentSendMessage message) {
        triggerStatUpdate(message.getContent());
    }

    public void afterContentToPublish(ContentSendMessage message) {
        triggerStatUpdate(message.getContent());
    }

    public void afterContentPublish(ContentSendMessage message) {
        triggerStatUpdate(message.getContent());
    }

    public void afterContentOffline(ContentSendMessage message) {
        triggerStatUpdate(message.getContent());
    }
}
