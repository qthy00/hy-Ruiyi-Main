package cn.iocoder.yudao.module.search.mq.consumer;


import cn.iocoder.yudao.module.cms.mq.message.CmsElasticMessage;
import cn.iocoder.yudao.module.search.service.ContentIndexService;
import cn.iocoder.yudao.module.search.service.QuestionIndexService;
import co.elastic.clients.elasticsearch._types.ElasticsearchException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitHandler;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.List;

/**
 * @author Lilia
 * @Description
 * @date 2025/5/30 17:48
 **/

@Component
@RabbitListener(queues = CmsElasticMessage.QUEUE)
@Slf4j
@RequiredArgsConstructor
public class CmsElasticConsumer {

    private final ContentIndexService contentIndexService;

    private final QuestionIndexService questionIndexService;

    @RabbitHandler
    public void onMessage(CmsElasticMessage message) throws IOException {
        String messageType = message.getMessageType();
        if (contentIndexService.isElasticSearchUnavailable()) {
            return;
        }
        switch (messageType) {
            case CmsElasticMessage.TYPE_AFTER_SITE_ADD:
                contentIndexService.createIndex(message.getSiteId());
                break;
            case CmsElasticMessage.TYPE_AFTER_SITE_DELETE:
                contentIndexService.deleteIndex(message.getSiteId());
                break;
            case CmsElasticMessage.TYPE_AFTER_CONTENT_DELETE:
            case CmsElasticMessage.TYPE_AFTER_CONTENT_OFFLINE:
                try {
                    this.contentIndexService.deleteContentDoc(message.getSiteId(), List.of(message.getContentId()));
                } catch (ElasticsearchException | IOException e) {
                    log.error("Delete es index document failed: {}", message.getContentId(), e);
                }
                break;
            case CmsElasticMessage.TYPE_AFTER_CATALOG_MOVE:
                try {
                    this.contentIndexService.rebuildCatalog(message.getFromCatalog(), true);
                } catch (InterruptedException e) {
                    throw new RuntimeException(e);
                }
                break;
            case CmsElasticMessage.TYPE_AFTER_QUESTION_DELETE:
                questionIndexService.bulkDeleteQuestions(message.getQuestionIds(), message.getSiteId());
                break;
            case CmsElasticMessage.TYPE_AFTER_QUESTION_UPDATE:
                questionIndexService.bulkUpdateQuestions(message.getQuestionIds(), message.getSiteId());
                break;
            default:
                log.error("[onMessage][消息内容({})]", message);
        }


    }
}
