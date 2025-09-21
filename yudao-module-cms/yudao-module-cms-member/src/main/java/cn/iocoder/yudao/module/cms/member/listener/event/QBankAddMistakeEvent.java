package cn.iocoder.yudao.module.cms.member.listener.event;

import cn.iocoder.yudao.module.cms.dal.dataobject.content.question.CmsQuestionDO;
import lombok.Getter;
import org.springframework.context.ApplicationEvent;

import java.io.Serial;

/**
 * @author Lilia
 * @Description
 * @date 2025/9/17 18:57
 **/
@Getter
public class QBankAddMistakeEvent extends ApplicationEvent {
    @Serial
    private static final long serialVersionUID = 1L;

    private final CmsQuestionDO question;

    private final Long userId;

    private final Long tenantId;

    private final String typeName;

    public QBankAddMistakeEvent(Object source, CmsQuestionDO question, Long userId, String typeName, Long tenantId) {
        super(source);
        this.question = question;
        this.userId = userId;
        this.typeName = typeName;
        this.tenantId = tenantId;
    }
}
