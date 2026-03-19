package cn.iocoder.yudao.module.member.dal.dataobject.qBank.paper;

import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

import java.math.BigDecimal;

/**
 * 用户试卷答题 DO
 *
 * @author Lilia
 */
@TableName("member_exam_paper_answer")
@KeySequence("member_exam_paper_answer_seq") // 用于 Oracle、PostgreSQL、Kingbase、DB2、H2 数据库的主键自增。如果是 MySQL 等数据库，可不写。
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MemberPaperAnswerDO extends BaseDO {

    /**
     * 用户试卷ID
     */
    @TableId
    private Long id;
    /**
     * 用户ID
     */
    private Long userId;
    /**
     * 用户试卷ID
     */
    private Long paperId;
    /**
     * 题目ID
     */
    private Long questionId;

    /**
     * 题目类型
     */
    private Integer questionType;
    /**
     * 用户答案
     */
    private String userAnswer;
    /**
     * 是否正确（0=错，1=对，NULL=待批改）
     */
    private Integer isCorrect;
    /**
     * 得分
     */
    private BigDecimal score;
    /**
     * 答题用时（秒）
     */
    private Integer spendTime;


}
