package cn.iocoder.yudao.module.cms.listener.event;

import lombok.Getter;
import org.springframework.context.ApplicationEvent;

import java.io.Serial;


/**
 * @author Lilia
 * @Description 评论保存数据库后事件
 * @date 2025/4/10 06:16
 **/
@Getter
public class AfterCommentSubmitEvent extends ApplicationEvent {

	@Serial
	private static final long serialVersionUID = 1L;

	private final Long contentId;

	public AfterCommentSubmitEvent(Object source, Long contentId) {
		super(source);
		this.contentId = contentId;
	}
}
