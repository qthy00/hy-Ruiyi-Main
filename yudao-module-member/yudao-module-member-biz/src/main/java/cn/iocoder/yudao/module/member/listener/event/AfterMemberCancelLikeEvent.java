package cn.iocoder.yudao.module.member.listener.event;

import cn.iocoder.yudao.module.member.dal.dataobject.like.MemberLikeDO;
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

    private final MemberLikeDO memberLike;

    public AfterMemberCancelLikeEvent(Object source, MemberLikeDO memberLike) {
        super(source);
        this.memberLike = memberLike;
    }
}
