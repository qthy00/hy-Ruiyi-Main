package cn.iocoder.yudao.module.cms.listener.event;


import cn.iocoder.yudao.module.cms.dal.dataobject.content.question.CmsQuestionDO;
import cn.iocoder.yudao.module.cms.service.content.IContent;
import lombok.Getter;
import org.apache.catalina.LifecycleState;
import org.apache.poi.ss.formula.functions.T;
import org.springframework.context.ApplicationEvent;

import java.io.Serial;
import java.util.List;

@Getter
public class AfterQuestionSaveEvent extends ApplicationEvent {

	@Serial
	private static final long serialVersionUID = 1L;

	private final List<CmsQuestionDO> questions;

	private final Long siteId;

	private List<Long> deleteIds;

	public AfterQuestionSaveEvent(Object source, List<CmsQuestionDO> questions, Long siteId) {
        super(source);
        this.questions = questions;
		this.siteId = siteId;
	}

	public AfterQuestionSaveEvent(Object source, List<CmsQuestionDO> questions, List<Long> deleteIds,  Long siteId) {
		super(source);
		this.questions = questions;
		this.siteId = siteId;
		this.deleteIds = deleteIds;
	}
}
