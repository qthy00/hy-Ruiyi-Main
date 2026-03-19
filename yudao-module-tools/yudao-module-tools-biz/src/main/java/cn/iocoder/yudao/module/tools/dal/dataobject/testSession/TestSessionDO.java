package cn.iocoder.yudao.module.tools.dal.dataobject.testSession;

import cn.iocoder.yudao.module.tools.enums.questionnaire.QuestionnaireTypeEnum;
import com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler;
import lombok.*;
import java.util.*;
import java.time.LocalDateTime;
import java.time.LocalDateTime;
import com.baomidou.mybatisplus.annotation.*;
import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;

/**
 * 测试记录 DO
 *
 * @author Lilia
 */
@TableName(value = TestSessionDO.TABLE_NAME, autoResultMap = true)
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TestSessionDO extends BaseDO {

    public static final String TABLE_NAME = "cms_tools_test_session";

    /**
     * 索引ID
     */
    @TableId
    private Long id;
    /**
     * 站点ID
     */
    private Long siteId;
    /**
     * 用户ID，可匿名测试
     */
    private Long userId;

    /**
     * 测试类型
     * @see QuestionnaireTypeEnum
     */
    private Integer testType;

    /**
     *  题号 → A/B
     */
    @TableField(typeHandler = JacksonTypeHandler.class)
    private Map<Integer, String> answers;

    /**
     * 测试开始时间
     */
    private LocalDateTime testTime;

    /**
     * 提交时间
     */
    private LocalDateTime submittedTime;

    /**
     * E/I/S/N/T/F/J/P 分数
     */
    @TableField(typeHandler = JacksonTypeHandler.class)
    private Map<String, Integer> dimensionScores;

    /**
     * 结果类型
     */
    private String resultType;

    /**
     * 结果简介
     */
    private String resultSummary;
    /**
     * 职业建议 / 沟通建议等
     */
    private String recommendation;


}