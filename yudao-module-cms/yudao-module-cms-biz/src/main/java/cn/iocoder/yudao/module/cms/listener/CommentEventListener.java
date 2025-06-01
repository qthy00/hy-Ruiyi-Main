package cn.iocoder.yudao.module.cms.listener;


import cn.iocoder.yudao.module.cms.listener.event.AfterCommentSubmitEvent;
import cn.iocoder.yudao.module.cms.service.ContentDynamicDataService;
import lombok.RequiredArgsConstructor;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class CommentEventListener {

	private final ContentDynamicDataService contentDynamicDataService;

	@EventListener
	public void afterCommentSubmit(AfterCommentSubmitEvent event) {
		this.contentDynamicDataService.increaseCommentCount(event.getContentId());
	}
}
