package cn.iocoder.yudao.module.spider.mq.consumer.collection;

import cn.iocoder.yudao.framework.common.enums.UserTypeEnum;
import cn.iocoder.yudao.module.infra.api.websocket.WebSocketSenderApi;
import cn.iocoder.yudao.module.spider.enums.CollectionStatus;
import cn.iocoder.yudao.module.spider.mq.message.collection.CollectionMessage;
//import cn.iocoder.yudao.module.spider.service.task.SpiderTaskService;
//import cn.iocoder.yudao.module.spider.service.tasklist.TaskListService;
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

    //@Resource
    //private TaskListService taskListService;

    //@Resource
    //private SpiderTaskService taskService;

    @Resource
    private WebSocketSenderApi webSocketSenderApi;

    @RabbitHandler
    public void onMessage(CollectionMessage message) {
        log.info("[onMessage][消息内容({})]", message);

        switch (message.getStatus()) {
            case CollectionStatus.IN_PROGRESS:
                //taskService.startCollection(message.getTaskId(), message.getUserId(), false);
                break;
            case CollectionStatus.COLLECT_RESUME:
                //taskService.startCollection(message.getTaskId(), message.getUserId(), true);
                break;
            case CollectionStatus.COMPLETED:
                Map<String, Object> templateParams = new HashMap<>();
                templateParams.put("taskId", message.getTaskId());
                templateParams.put("taskName", message.getTaskName());
                notifySendService.sendSingleNotify(message.getUserId(), UserTypeEnum.ADMIN.getValue(), "Spider-Collected", templateParams);
                webSocketSenderApi.sendObject(UserTypeEnum.ADMIN.getValue(), "spider-notice", message);
                break;
            default:
                log.error("Unknown message: " + message);
        }
    }


}
