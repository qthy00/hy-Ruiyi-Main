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
    private String catalog;
    /**
     * 题目类目
     */
    private String category;
    /**
     * 题目试卷出处
     */
    private String origin;
    /**
     * 题目类型
     */
    private String type;
    /**
     * 原数据发布时间
     */
    private LocalDateTime pubTime;
    /**
     * 采集来源
     */
    private String source;
    /**
     * 题目内容
     */
    private String content;
    /**
     * 题目选项[###进行分割]
     */
    private String optionBox;
    /**
     * 采集时的答案
     */
    private String answerAcq;
    /**
     * 采集时答案解析
     */
    private String answerAnaly;
    /**
     * 采集时题目考点
     */
    private String answerPoint;

    /**
     * 参考答案图示
     */
    private String answerPic;
    /**
     * 原采集搜索关键字
     */
    private String keyword;
    /**
     * 采集地址
     */
    private String acqAddress;
    /**
     * 是否已被确认答案,默认0待确认
     *
     */
    private Boolean isChecked;
    /**
     * 最终答案[只填写选项即可],简答题例外
     */
    private String answer;
    /**
     * 父级题目ID
     */
    private Long parentId;
    /**
     * 父级题目下的子题目排序
     */
    private Integer parentSonOrder;
    /**
     * 父级题目下的子题目类型
     */
    private String parentSonPattern;
    /**
     * 父级题目
     */
    private String parentQuestion;
    /**
     * 题目难度
     */
    private Integer difficulty;
    /**
     * 题目年份
     */
    private Integer questionYear;



}