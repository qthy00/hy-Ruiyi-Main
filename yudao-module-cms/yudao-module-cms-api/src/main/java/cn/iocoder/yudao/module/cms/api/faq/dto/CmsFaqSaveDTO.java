package cn.iocoder.yudao.module.cms.api.faq.dto;

import lombok.Data;

/**
 * @author Lilia
 * @Description
 * @date 2025/3/4 08:19
 **/
@Data
public class CmsFaqSaveDTO {

    /**
     * 站点ID
     */
    private Long siteId;
    /**
     * 状态
     */
    private Integer status;
    /**
     * 问题标题
     */
    private String question;
    /**
     * 问题解答内容
     */
    private String answer;
    /**
     * 问题分类
     */
    private Integer category;
    /**
     * 排序
     */
    private Integer sort;
}
