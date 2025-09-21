package cn.iocoder.yudao.module.member.dal.dataobject.qBank.record;

import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

import java.time.LocalDateTime;

/**
 * 用户答题记录 DO
 *
 * @author Lilia
 */
@TableName("member_exam_records")
@KeySequence("member_exam_records_seq") // 用于 Oracle、PostgreSQL、Kingbase、DB2、H2 数据库的主键自增。如果是 MySQL 等数据库，可不写。
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CmsAnswerRecordsDO extends BaseDO {

    /**
     * 编号
     */
    @TableId
    private Long id;
    /**
     * 用户唯一id
     */
    private Long userId;
    /**
     * 所属题目ID
     */
    private Long questionId;
    /**
     * 用户的答案
     */
    private String answer;
    /**
     * 是否正确
     */
    private Boolean correct;
    /**
     * 得分
     */
    private Double score;
    /**
     * 耗时
     */
    private Integer spendTime;
    /**
     * 犹豫次数
     */
    private Integer hesitationCount;
    /**
     * 答题时间
     */
    private LocalDateTime answerTime;
    /**
     * 是否重复做错
     */
    private Integer isRepeat;

}