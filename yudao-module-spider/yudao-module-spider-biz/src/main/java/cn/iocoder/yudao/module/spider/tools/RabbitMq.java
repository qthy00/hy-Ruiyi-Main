package cn.iocoder.yudao.module.spider.tools;

import jakarta.annotation.Resource;
import org.springframework.amqp.rabbit.core.RabbitTemplate;

/**
 * @author Lilia
 * @Description
 * @date 2024-10-28 9:26
 **/
public class RabbitMq {

    @Resource
    private RabbitTemplate rabbitTemplate;


    public void testSendMsg2Queue() {
        System.out.println("Hello World!");
            String queueName = "simple.queue";
            String msg = "hello, amqp!";
            rabbitTemplate.convertAndSend(queueName,msg);
    }
}
