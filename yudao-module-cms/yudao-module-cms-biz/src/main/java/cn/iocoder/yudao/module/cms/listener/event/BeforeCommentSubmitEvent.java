package cn.iocoder.yudao.module.cms.listener.event;

import cn.iocoder.yudao.module.cms.dal.dataobject.comment.CmsCommentDO;
import lombok.Getter;
import org.springframework.context.ApplicationEvent;

import java.io.Serial;

/**
 * @author Lilia
 * @Description 评论保存数据库前事件
 * @date 2025/4/10 06:15
 **/
@Getter
public class BeforeCommentSubmitEvent extends ApplicationEvent {

	@Serial
	private static final long serialVersionUID = 1L;

	private final CmsCommentDO comment;

	public BeforeCommentSubmitEvent(Object source, CmsCommentDO comment) {
		super(source);
		this.comment = comment;
	}
}
