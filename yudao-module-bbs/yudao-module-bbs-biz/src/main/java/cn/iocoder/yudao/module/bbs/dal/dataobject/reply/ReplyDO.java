package cn.iocoder.yudao.module.bbs.dal.dataobject.reply;

import lombok.*;
import java.util.*;
import java.time.LocalDateTime;
import java.time.LocalDateTime;
import com.baomidou.mybatisplus.annotation.*;
import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;
import org.checkerframework.checker.units.qual.A;

/**
 * 论坛回复 DO
 *
 * @author Lilia
 */
@TableName("bbs_reply")
@KeySequence("bbs_reply_seq") // 用于 Oracle、PostgreSQL、Kingbase、DB2、H2 数据库的主键自增。如果是 MySQL 等数据库，可不写。
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReplyDO extends BaseDO {

    /**
     * 索引ID
     */
    @TableId
    private Long id;
    /**
     * 父回复ID
     */
    private Long pid;
    /**
     * 用户唯一ID
     */
    private String uid;
    /**
     * 被回复用户ID
     */
    private String toUid;
    /**
     * 评论ID
     */
    private Long commentId;
    /**
     * 是否为员工
     */
    private Boolean staff;
    /**
     * 图片地址
     */
    private String media;
    /**
     * 内容
     */
    private String content;
    /**
     * 排序
     */
    private Integer sort;
    /**
     * IP地址
     */
    private String ip;
    /**
     * 状态 10.待审核 20.已发布 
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

}