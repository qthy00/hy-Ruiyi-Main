package cn.iocoder.yudao.module.member.dal.dataobject.qBank.mistakes;

import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

import java.time.LocalDateTime;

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
     * 用户id
     */
    private Long userId;
    /**
     * 错误的题目ID
     */
    private Long questionId;
    /**
     * 题目类型
     */
    private String typeName;
    /**
     * 错误次数
     */
    private Integer mistakeCount;
    /**
     * 用户自填错题原因
     */
    private String userReason;
    /**
     * 系统标注错题原因
     */
    private String systemReason;
    /**
     * 最后一次复习时间
     */
    private LocalDateTime lastReviewTime;

    /**
     * 是否掌握
     */
    private Boolean isMastered;


}