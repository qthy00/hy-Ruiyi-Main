package cn.iocoder.yudao.module.member.listener.event;

import lombok.Getter;
import org.springframework.context.ApplicationEvent;

import java.io.Serial;


/**
 * @author Lilia
 * @Description 会员收藏数据保存前事件
 * @date 2025/4/10 07:17
 **/
@Getter
public class BeforeMemberFavoriteEvent extends ApplicationEvent {

    @Serial
    private static final long serialVersionUID = 1L;

    private final String dataType;

    private final Long dataId;

    public BeforeMemberFavoriteEvent(Object source, String dataType, Long dataId) {
        super(source);
        this.dataType = dataType;
        this.dataId = dataId;
    }
}
