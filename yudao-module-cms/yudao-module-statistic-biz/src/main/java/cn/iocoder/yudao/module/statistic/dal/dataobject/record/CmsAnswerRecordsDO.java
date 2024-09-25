package cn.iocoder.yudao.module.statistic.dal.dataobject.record;

import lombok.*;
import java.util.*;
import java.time.LocalDateTime;
import java.time.LocalDateTime;
import com.baomidou.mybatisplus.annotation.*;
import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;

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
    private String uid;
    /**
     * 所属题目ID
     */
    private Long questionId;
    /**
     * 用户的答案
     */
    private String userAnswer;
    /**
     * 是否正确
     */
    private Boolean correct;
    /**
     * 得分
     */
    private Double score;

}