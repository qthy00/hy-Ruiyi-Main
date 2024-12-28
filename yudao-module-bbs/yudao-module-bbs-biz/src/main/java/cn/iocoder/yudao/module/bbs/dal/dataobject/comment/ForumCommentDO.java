package cn.iocoder.yudao.module.bbs.dal.dataobject.comment;

import lombok.*;
import java.util.*;
import java.time.LocalDateTime;
import java.time.LocalDateTime;
import com.baomidou.mybatisplus.annotation.*;
import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;

/**
 * 论坛评论 DO
 *
 * @author Lilia
 */
@TableName("bbs_comment")
@KeySequence("bbs_comment_seq") // 用于 Oracle、PostgreSQL、Kingbase、DB2、H2 数据库的主键自增。如果是 MySQL 等数据库，可不写。
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ForumCommentDO extends BaseDO {

    /**
     * 索引ID
     */
    @TableId
    private Long id;
    /**
     * 用户唯一ID
     */
    private String uid;
    /**
     * 帖子ID
     */
    private Long postId;
    /**
     * 是否为员工
     */
    private Boolean staff;
    /**
     * 内容
     */
    private String content;
    /**
     * 图片地址
     */
    private String media;
    /**
     * 排序
     */
    private Integer sort;
    /**
     * IP地址
     */
    private String ip;
    /**
     * 状态 10.待审核 20.已发布 110.待审核用户删除 120.已发布用户删除 100010.待审核员工删除 100020.已发布员工删除
     */
    private Integer status;
    /**
     * 赞同数
     */
    private Long likeCount;
    /**
     * 赞同数
     */
    private Long dislikeCount;
    /**
     * 回复数
     */
    private Long replyCount;

}