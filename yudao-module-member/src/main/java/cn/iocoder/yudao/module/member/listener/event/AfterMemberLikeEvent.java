package cn.iocoder.yudao.module.member.listener.event;

import cn.iocoder.yudao.module.member.dal.dataobject.like.MemberLikeDO;
import lombok.Getter;
import org.springframework.context.ApplicationEvent;

import java.io.Serial;


/**
 * @author Lilia
 * @Description 会员点赞数据保存后事件
 * @date 2025/4/10 07:16
 **/
@Getter
public class AfterMemberLikeEvent extends ApplicationEvent {

    @Serial
    private static final long serialVersionUID = 1L;

    private final MemberLikeDO memberLike;

    public AfterMemberLikeEvent(Object source, MemberLikeDO memberLike) {
        super(source);
        this.memberLike = memberLike;
    }
}
