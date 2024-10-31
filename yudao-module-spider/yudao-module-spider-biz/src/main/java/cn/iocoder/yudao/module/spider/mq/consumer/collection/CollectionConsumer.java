package cn.iocoder.yudao.module.spider.mq.consumer.collection;

import cn.iocoder.yudao.framework.common.enums.UserTypeEnum;
import cn.iocoder.yudao.module.spider.enums.CollectionStatus;
import cn.iocoder.yudao.module.spider.mq.message.collection.CollectionMessage;
import cn.iocoder.yudao.module.spider.service.tasklist.TaskListService;
import cn.iocoder.yudao.module.system.service.notify.NotifySendService;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitHandler;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;


/**
 * @author Lilia
 * @Description
 * @date 2024-10-29 14:19
 **/
@Component
@RabbitListener(queues = CollectionMessage.QUEUE)
@Slf4j
public class CollectionConsumer {

    @Resource
    private NotifySendService notifySendService;

    @Resource
    private TaskListService taskListService;

    @RabbitHandler
    public void onMessage(CollectionMessage message) {
        log.info("[onMessage][消息内容({})]", message);
        taskListService.updateTaskCollectionStatus(message.getTaskId(), CollectionStatus.COMPLETED);
        Map<String, Object> templateParams = new HashMap<>();
        templateParams.put("taskId", message.getTaskId());
        templateParams.put("taskName", message.getTaskName());
        notifySendService.sendSingleNotify(message.getUserId(), UserTypeEnum.ADMIN.getValue(), "Spider-Collected", templateParams);




    }

}
