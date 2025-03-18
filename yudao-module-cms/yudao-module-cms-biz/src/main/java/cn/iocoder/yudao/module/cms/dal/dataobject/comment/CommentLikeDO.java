package cn.iocoder.yudao.module.cms.dal.dataobject.comment;

import lombok.*;
import java.util.*;
import java.time.LocalDateTime;
import java.time.LocalDateTime;
import com.baomidou.mybatisplus.annotation.*;
import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;

/**
 * CMS回复点赞 DO
 *
 * @author Lilia
 */
@TableName("cms_comment_like")
@KeySequence("cms_comment_like_seq") // 用于 Oracle、PostgreSQL、Kingbase、DB2、H2 数据库的主键自增。如果是 MySQL 等数据库，可不写。
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CommentLikeDO extends BaseDO {

    /**
     * ID
     */
    @TableId
    private Long id;
    /**
     * 评论ID
     */
    private Long commentId;
    /**
     * 点赞用户ID
     */
    private Long uid;

}