package cn.iocoder.yudao.module.cms.dal.dataobject.comment;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.*;
import java.util.*;
import java.time.LocalDateTime;
import java.time.LocalDateTime;
import com.baomidou.mybatisplus.annotation.*;
import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;

/**
 * CMS回复 DO
 *
 * @author Lilia
 */
@TableName("cms_comment")
@KeySequence("cms_comment_seq") // 用于 Oracle、PostgreSQL、Kingbase、DB2、H2 数据库的主键自增。如果是 MySQL 等数据库，可不写。
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CommentDO extends BaseDO {

    /**
     * ID
     */
    @TableId
    private Long id;
    /**
     * 评论用户ID
     */
    private Long uid;
    /**
     * 父级评论ID
     */
    private Long parentId;
    /**
     * 回复用户ID
     */
    private Long replyUid;
    /**
     * 回复数
     */
    private Integer replyCount;
    /**
     * 评论对象类型
     */
    private String sourceType;
    /**
     * 评论对象ID
     */
    private String sourceId;

    @TableField(exist = false)
    private String sourceTitle;

    @TableField(exist = false)
    private String sourceUrl;

    /**
     * 评论内容
     */
    private String content;
    /**
     * 评论点赞数
     */
    private Integer likeCount;
    /**
     * 评论审核状态
     */
    private Integer auditStatus;
    /**
     * IP地址
     */
    private String ip;
    /**
     * 属地
     */
    private String location;
    /**
     * 客户端类型
     */
    private String clientType;
    /**
     * User-Agent
     */
    @JsonIgnore
    private String userAgent;

    /**
     * 回复列表
     */
    @TableField(exist = false)
    private List<CommentDO> replyList;

}