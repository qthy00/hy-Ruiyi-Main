package cn.iocoder.yudao.module.cms.dal.dataobject.comment;

import lombok.*;
import java.util.*;
import java.time.LocalDateTime;
import java.time.LocalDateTime;
import java.time.LocalDateTime;
import com.baomidou.mybatisplus.annotation.*;
import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;

/**
 * 用户评论 DO
 *
 * @author 叶福东
 */
@TableName("cms_inter_comment")
@KeySequence("cms_inter_comment_seq") // 用于 Oracle、PostgreSQL、Kingbase、DB2、H2 数据库的主键自增。如果是 MySQL 等数据库，可不写。
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CmsCommentDO extends BaseDO {

    /**
     * 索引id
     */
    @TableId
    private Long id;
    /**
     * 评价人的用户编号，关联 MemberUserDO 的 id 编号
     */
    private Long userId;
    /**
     * 评价人名称
     */
    private String userNickname;
    /**
     * 评价人头像
     */
    private String userAvatar;
    /**
     * 是否匿名
     *
     * 枚举 {@link TODO infra_boolean_string 对应的类}
     */
    private Boolean anonymous;
    /**
     * 是否可见，true:显示false:隐藏
     *
     * 枚举 {@link TODO infra_boolean_string 对应的类}
     */
    private Boolean visible;
    /**
     * 关联信息id
     */
    private Long dataId;
    /**
     * 回复其他评论的id
     */
    private Integer replyId;
    /**
     * 评论内容
     */
    private String content;
    /**
     * 评论图片地址数组
     */
    private String picUrls;
    /**
     * 归属网站id
     */
    private Long webId;
    /**
     * 删除时间
     */
    private LocalDateTime deletedTime;

}