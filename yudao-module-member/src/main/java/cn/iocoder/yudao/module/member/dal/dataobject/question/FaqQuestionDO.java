package cn.iocoder.yudao.module.member.dal.dataobject.question;

import com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler;
import lombok.*;
import java.util.*;
import java.time.LocalDateTime;
import java.time.LocalDateTime;
import java.time.LocalDateTime;
import com.baomidou.mybatisplus.annotation.*;
import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;

/**
 * 用户问题反馈 DO
 *
 * @author Lilia
 */
@TableName(value = "member_faq_question", autoResultMap = true)
@KeySequence("member_faq_question_seq") // 用于 Oracle、PostgreSQL、Kingbase、DB2、H2 数据库的主键自增。如果是 MySQL 等数据库，可不写。
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FaqQuestionDO extends BaseDO {

    /**
     * 索引ID
     */
    @TableId
    private Long id;
    /**
     * 用户ID
     */
    private Long userId;

    /**
     * 站点ID
     */
    private Long siteId;
    /**
     * 用户姓名
     */
    private String userName;
    /**
     * 用户邮箱
     */
    private String email;

    /**
     * 信息ID
     */
    private Long dataId;
    /**
     * 问题标题
     */
    private String question;
    /**
     * 补充说明
     */
    private String description;
    /**
     * 附件
     */
    @TableField(typeHandler = JacksonTypeHandler.class)
    private List<String> attachments;
    /**
     * 管理员答复内容
     */
    private String reply;
    /**
     * 问题分类
     */
    private Integer category;
    /**
     * 状态
     */
    private Integer status;
    /**
     * 是否公开到FAQ
     */
    private Boolean isPublic;
    /**
     * 排序
     */
    private Integer sort;
    /**
     * 回复时间
     */
    private LocalDateTime repliedAt;
    /**
     * 回复人
     */
    private String repliedBy;

    /**
     * 备注
     */
    private String remark;

}