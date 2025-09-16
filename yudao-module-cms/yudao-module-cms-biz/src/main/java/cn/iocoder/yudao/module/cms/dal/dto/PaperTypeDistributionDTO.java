package cn.iocoder.yudao.module.cms.dal.dto;

import lombok.Data;

import java.math.BigDecimal;

/**
 * @author Lilia
 * @Description
 * @date 2025/9/16 14:42
 **/
@Data
public class PaperTypeDistributionDTO {
    /**
     * 题型
     */
    private Integer type;
    /**
     * 显示名称
     */
    private String displayName;
    /**
     * 数量
     */
    private Integer count;
    /**
     * 分值
     */
    private BigDecimal score;
    /**
     * 总分
     */
    private BigDecimal totalScore;
}
