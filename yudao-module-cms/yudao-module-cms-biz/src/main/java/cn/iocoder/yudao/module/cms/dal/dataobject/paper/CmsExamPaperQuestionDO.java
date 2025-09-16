package cn.iocoder.yudao.module.cms.dal.dataobject.paper;

import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

import java.math.BigDecimal;

/**
 * 试卷题目关联 DO
 *
 * @author Lilia
 */
@TableName("cms_info_exam_paper_question")
@KeySequence("cms_info_exam_paper_question_seq") // 用于 Oracle、PostgreSQL、Kingbase、DB2、H2 数据库的主键自增。如果是 MySQL 等数据库，可不写。
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CmsExamPaperQuestionDO extends BaseDO {

    /**
     * 索引
     */
    @TableId
    private Long id;
    /**
     * 试卷表id
     */
    private Long paperId;
    /**
     * 题目id(关联contentId)
     */
    private Long questionId;
    /**
     * 题型
     */
    private Integer questionType;
    /**
     * 本题分值
     */
    private BigDecimal score;
    /**
     * 题目排序
     */
    private Integer sort;


}
