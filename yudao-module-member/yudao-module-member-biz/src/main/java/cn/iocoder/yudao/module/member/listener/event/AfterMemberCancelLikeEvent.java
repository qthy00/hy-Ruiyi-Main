package cn.iocoder.yudao.module.member.listener.event;

import cn.iocoder.yudao.module.member.dal.dataobject.like.LikeDO;
import lombok.Getter;
import org.springframework.context.ApplicationEvent;

import java.io.Serial;

/**
 * @author Lilia
 * @Description 会员取消点赞后事件
 * @date 2025/4/10 07:15
 **/
@Getter
public class AfterMemberCancelLikeEvent extends ApplicationEvent {

    @Serial
    private static final long serialVersionUID = 1L;

    private final LikeDO memberLike;

    public AfterMemberCancelLikeEvent(Object source, LikeDO memberLike) {
        super(source);
        this.memberLike = memberLike;
    }
}
