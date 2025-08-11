package cn.iocoder.yudao.module.member.listener.event;


import cn.iocoder.yudao.module.member.dal.dataobject.favorite.FavoriteDO;
import lombok.Getter;
import org.springframework.context.ApplicationEvent;

import java.io.Serial;


/**
 * @author Lilia
 * @Description 会员取消收藏后事件
 * @date 2025/4/10 07:15
 **/
@Getter
public class AfterMemberCancelFavoriteEvent extends ApplicationEvent {

    @Serial
    private static final long serialVersionUID = 1L;

    private final FavoriteDO memberFavorites;

    public AfterMemberCancelFavoriteEvent(Object source, FavoriteDO memberFavorites) {
        super(source);
        this.memberFavorites = memberFavorites;
    }
}
