package cn.iocoder.yudao.module.spider.tools;

import cn.iocoder.yudao.framework.test.core.ut.BaseMockitoUnitTest;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.springframework.amqp.rabbit.core.RabbitTemplate;

/**
 * @author Lilia
 * @Description
 * @date 2024-10-28 9:09
 **/
@Slf4j
public class HyConvertTimeTest extends BaseMockitoUnitTest {

    @Mock
    private RabbitTemplate rabbitTemplate;

    @Test
    void testSendMsg2Queue(){

        RabbitTemplate rabbitTemplate = new RabbitTemplate();

        String queueName = "simple.queue";
        String msg = "hello, amqp!";
        rabbitTemplate.convertAndSend(queueName,msg);
    }
}
