package cn.iocoder.yudao.module.member.mq.producer.like;

import cn.iocoder.yudao.module.member.mq.config.MemberLikeConfig;
import cn.iocoder.yudao.module.member.mq.message.MemberLikeMessage;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

/**
 * @author Lilia
 * @Description
 * @date 2025/5/30 17:36
 **/
@Slf4j
@Component
public class MemberLikeProducer {

    @Resource
    private RabbitTemplate rabbitTemplate;


    /**
     * 发送 {@link MemberLikeMessage} 消息， 采集完毕
     *
     * @param memberId   用户ID
     * @param dataType   数据类型
     * @param dataId     信息ID
     * @param voteType   踩赞类型
     */
    public void sendMemberLikeFinished(Long memberId, String dataType, Long dataId, Integer voteType) {
        MemberLikeMessage message = new MemberLikeMessage()
                .setMemberId(memberId)
                .setDataType(dataType)
                .setDataId(dataId)
                .setVoteType(voteType);
        rabbitTemplate.convertAndSend(MemberLikeConfig.EXCHANGE, MemberLikeConfig.ROUTING_KEY, message);
    }

}
