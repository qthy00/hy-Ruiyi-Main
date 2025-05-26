package cn.iocoder.yudao.module.cms.dal.dataobject.comment;

import lombok.*;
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
public class CmsCommentDO extends BaseDO {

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
     * 赞同数
     */
    private Long likeCount;
    /**
     * 不赞同数
     */
    private Long dislikeCount;
    /**
     * 回复数
     */
    private Long replyCount;
    /**
     * 状态
     */
    private Integer status;

}