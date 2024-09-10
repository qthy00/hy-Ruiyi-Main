package cn.iocoder.yudao.module.statistic.dal.dataobject.statistic;

import lombok.*;
import java.util.*;
import java.time.LocalDateTime;
import java.time.LocalDateTime;
import com.baomidou.mybatisplus.annotation.*;
import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;

/**
 * 用户答题统计 DO
 *
 * @author 叶福东
 */
@TableName("member_exam_stats")
@KeySequence("member_exam_stats_seq") // 用于 Oracle、PostgreSQL、Kingbase、DB2、H2 数据库的主键自增。如果是 MySQL 等数据库，可不写。
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CmsExamStatisticDO extends BaseDO {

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
     * 总做题数量
     */
    private Integer totalQuestions;
    /**
     * 答对的题目数量
     */
    private Integer correctQuestions;
    /**
     * 正确率
     */
    private Double accuracy;
    /**
     * 平均得分
     */
    private Double averageScore;

}