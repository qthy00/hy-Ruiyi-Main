package cn.iocoder.yudao.module.statistic.dal.dataobject.mistakes;

import lombok.*;
import java.util.*;
import java.time.LocalDateTime;
import java.time.LocalDateTime;
import com.baomidou.mybatisplus.annotation.*;
import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;

/**
 * 用户错题记录 DO
 *
 * @author 叶福东
 */
@TableName("member_exam_mistakes")
@KeySequence("member_exam_mistakes_seq") // 用于 Oracle、PostgreSQL、Kingbase、DB2、H2 数据库的主键自增。如果是 MySQL 等数据库，可不写。
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CmsExamMistakesDO extends BaseDO {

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
     * 错误的题目ID
     */
    private Long questionId;
    /**
     * 错误次数
     */
    private Integer mistakeCount;

}