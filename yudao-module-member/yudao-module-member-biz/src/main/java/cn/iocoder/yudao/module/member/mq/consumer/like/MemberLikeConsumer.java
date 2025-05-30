package cn.iocoder.yudao.module.member.mq.consumer.like;

import cn.iocoder.yudao.module.member.enums.like.MemberLikeVoteTypeEnum;
import cn.iocoder.yudao.module.member.mq.config.MemberLikeConfig;
import cn.iocoder.yudao.module.member.mq.message.MemberLikeMessage;
import cn.iocoder.yudao.module.member.service.like.MemberLikeService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitHandler;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

/**
 * @author Lilia
 * @Description
 * @date 2025/5/30 17:48
 **/

@Component
@RabbitListener(queues = MemberLikeConfig.QUEUE)
@Slf4j
@RequiredArgsConstructor
public class MemberLikeConsumer {

    private final MemberLikeService memberLikeService;

    @RabbitHandler
    public void onMessage(MemberLikeMessage message) {
        String dataType = message.getDataType();
        Long dataId = message.getDataId();
        Integer voteType = message.getVoteType();
        Long userId = message.getMemberId();

        // 根据类型更新对应对象的点赞/点踩数量
        memberLikeService.handleLikeOrDislike(dataType, dataId, voteType, userId);
    }
}
