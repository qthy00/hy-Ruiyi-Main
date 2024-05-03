package cn.iocoder.yudao.module.cms.dal.dataobject.feedback;

import lombok.*;
import java.util.*;
import java.time.LocalDateTime;
import java.time.LocalDateTime;
import java.time.LocalDateTime;
import com.baomidou.mybatisplus.annotation.*;
import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;

/**
 * 用户反馈 DO
 *
 * @author 叶福东
 */
@TableName("member_inter_feedback")
@KeySequence("member_inter_feedback_seq") // 用于 Oracle、PostgreSQL、Kingbase、DB2、H2 数据库的主键自增。如果是 MySQL 等数据库，可不写。
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CmsFeedbackDO extends BaseDO {

    /**
     * 索引id
     */
    @TableId
    private Long id;
    /**
     * 用户ID
     */
    private Long userId;
    /**
     * 用户昵称
     */
    private String userNickname;
    /**
     * 用户头像
     */
    private String userAvatar;
    /**
     * 用户IP
     */
    private String userIp;
    /**
     * 是否匿名
     */
    private Boolean anonymous;
    /**
     * 错误类型
     */
    private Integer type;
    /**
     * 关联信息ID
     */
    private Long dataId;
    /**
     * 反馈内容
     */
    private String text;
    /**
     * 反馈回复
     */
    private String reply;
    /**
     * 站点ID
     */
    private Long webId;
    /**
     * 删除时间
     */
    private LocalDateTime deletedTime;

}