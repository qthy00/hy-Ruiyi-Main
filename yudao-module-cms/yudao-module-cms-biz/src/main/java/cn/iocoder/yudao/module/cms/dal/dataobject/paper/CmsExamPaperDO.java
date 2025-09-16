package cn.iocoder.yudao.module.cms.dal.dataobject.paper;

import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;
import cn.iocoder.yudao.module.cms.dal.dto.PaperTypeDistributionDTO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler;
import lombok.*;

import java.math.BigDecimal;
import java.util.List;

/**
 * 试卷 DO
 *
 * @author Lilia
 */
@TableName(value = CmsExamPaperDO.TABLE_NAME, autoResultMap = true)
@KeySequence("cms_info_exam_paper_seq") // 用于 Oracle、PostgreSQL、Kingbase、DB2、H2 数据库的主键自增。如果是 MySQL 等数据库，可不写。
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CmsExamPaperDO extends BaseDO {

    public static final String TABLE_NAME = "cms_info_exam_paper";

    /**
     * 索引
     */
    @TableId
    private Long id;
    /**
     * 试卷标题
     */
    private String title;
    /**
     * 试卷描述
     */
    private String description;
    /**
     * 试卷总分
     */
    private BigDecimal totalScore;

    /**
     * 通过分数
     */
    private BigDecimal passScore;

    /**
     * 试卷总题数
     */
    private Integer totalQuestions;
    /**
     * 考试限时（单位：分钟）
     */
    private Integer durationMinutes;
    /**
     * 试卷难度：1 = 易，2 = 中，3 = 难
     */
    private Integer difficulty;
    /**
     * 是否发布：0=已发布，1=未发布（未发布试卷用户不可见）
     */
    private Boolean isPublished;
    /**
     * 创建人（系统=0，用户自定义时存用户ID）
     */
    private Long userId;
    /**
     * 试卷类型（1=模拟卷，2=正式考试，3=练习卷）
     */
    private Integer type;
    /**
     * 状态（0=可用，1=停用）
     */
    private Integer status;

    /**
     * 题目类型
     */
    @TableField(typeHandler = JacksonTypeHandler.class)
    private List<PaperTypeDistributionDTO> typeDistribution;

}
