package cn.iocoder.yudao.module.member.dal.dataobject.qBank.paper;

import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 存储用户的交卷情况 DO
 *
 * @author Lilia
 */
@TableName("member_exam_paper")
@KeySequence("member_exam_paper_seq") // 用于 Oracle、PostgreSQL、Kingbase、DB2、H2 数据库的主键自增。如果是 MySQL 等数据库，可不写。
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MemberPaperDO extends BaseDO {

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
     * 试卷ID
     */
    private Long paperId;
    /**
     * 开考时间
     */
    private LocalDateTime startTime;
    /**
     * 交卷时间
     */
    private LocalDateTime submitTime;
    /**
     * 得分
     */
    private BigDecimal score;
    /**
     * 状态（0=未交卷，1=已交卷，2=批改中，3=已批改）
     */
    private Integer status;


}
