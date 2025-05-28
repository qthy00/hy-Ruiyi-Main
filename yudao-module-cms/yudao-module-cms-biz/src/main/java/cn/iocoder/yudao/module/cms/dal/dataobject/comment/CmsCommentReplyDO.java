package cn.iocoder.yudao.module.cms.dal.dataobject.comment;

import cn.iocoder.yudao.framework.mybatis.core.type.StringListTypeHandler;
import lombok.*;
import com.baomidou.mybatisplus.annotation.*;
import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;

import java.util.List;

/**
 * 论坛回复 DO
 *
 * @author Lilia
 */
@TableName(value = "cms_comment_reply", autoResultMap = true)
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CmsCommentReplyDO extends BaseDO {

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
    private Long uid;

    private String  nickname;
    /**
     * 被回复用户ID
     */
    private Long toUid;


    private String toNickname;
    /**
     * 评论ID
     */
    private Long commentId;

    /**
     * 站点ID
     */
    private Long siteId;
    /**
     * 是否为员工
     */
    private Boolean staff;
    /**
     * 图片地址
     */
    @TableField(typeHandler = StringListTypeHandler.class)
    private List<String> media;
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

    @TableField(exist = false)
    private String area;
    /**
     * 赞同数
     */
    private Long likeCount;
    /**
     * 不赞同数
     */
    private Long dislikeCount;
    /**
     * 状态 
     */
    private Integer status;

}