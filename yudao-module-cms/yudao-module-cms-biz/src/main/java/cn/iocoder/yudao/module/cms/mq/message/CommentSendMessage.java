package cn.iocoder.yudao.module.cms.mq.message;

import cn.iocoder.yudao.module.cms.dal.dataobject.comment.CommentDO;
import lombok.Data;

/**
 * @author Lilia
 * @Description
 * @date 2025/3/22 15:39
 **/
@Data
public class CommentSendMessage {

    public static final String QUEUE_COMMENT = "qthy.cms.message.comment";

    public static final String TYPE_BEFORE_SUBMIT = "COMMENT_BEFORE_SUBMIT";
    public static final String TYPE_AFTER_SUBMIT = "COMMENT_AFTER_SUBMIT";

    private CommentDO comment;

    private String messageType;

    private Long tenantId;
}
