package cn.iocoder.yudao.module.cms.dal.dataobject.content.examQuestionUnchecked;

import lombok.*;

import java.time.LocalDateTime;

import com.baomidou.mybatisplus.annotation.*;
import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;

/**
 * 试题-待确认答案表（采集数据） DO
 *
 * @author Lilia
 */
@TableName("cms_info_exam_uncertain")
@KeySequence("cms_info_exam_uncertain_seq") // 用于 Oracle、PostgreSQL、Kingbase、DB2、H2 数据库的主键自增。如果是 MySQL 等数据库，可不写。
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CmsExamQuestionUncheckedDO extends BaseDO {

    /**
     * 索引id
     */
    @TableId
    private Long id;
    /**
     * 列表栏目(大类目)
     */
    @TableField(value = "lm_d")
    private String catalog;
    /**
     * 题目类目
     */
    @TableField(value = "lm_x")
    private String category;
    /**
     * 题目试卷出处
     */
    @TableField(value = "cc")
    private String origin;
    /**
     * 题目类型
     */
    @TableField(value = "lx")
    private String type;
    /**
     * 原数据发布时间
     */
    @TableField(value = "sj_y")
    private LocalDateTime pubTime;
    /**
     * 数据采集时间
     */
    @TableField(value = "sj_x")
    private LocalDateTime acqTime;
    /**
     * 采集来源
     */
    @TableField(value = "cj")
    private String source;
    /**
     * 题目内容
     */
    @TableField(value = "tm")
    private String content;
    /**
     * 题目选项[###进行分割]
     */
    @TableField(value = "da")
    private String optionBox;
    /**
     * 采集时的答案
     */
    @TableField(value = "cj_da")
    private String answerAcq;
    /**
     * 参考答案图示
     */
    @TableField(value = "ck")
    private String answerPic;
    /**
     * 原采集搜索关键字
     */
    @TableField(value = "gjz")
    private String keyword;
    /**
     * 采集地址
     */
    @TableField(value = "dz")
    private String acqAddress;
    /**
     * 是否已被确认答案,默认0待确认
     *
     */
    @TableField(value = "bool")
    private Boolean isChecked;
    /**
     * 最终答案[只填写选项即可],简答题例外
     */
    @TableField(value = "dm")
    private String answer;

}