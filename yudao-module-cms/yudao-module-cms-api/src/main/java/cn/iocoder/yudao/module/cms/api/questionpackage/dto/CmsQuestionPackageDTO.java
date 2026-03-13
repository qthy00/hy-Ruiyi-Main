package cn.iocoder.yudao.module.cms.api.questionpackage.dto;

import lombok.Data;

import java.io.Serializable;

/**
 * 题库套餐DTO
 */
@Data
public class CmsQuestionPackageDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;
    private String name;
    private Long columnId;
    private Integer price;
    private Integer originalPrice;
    private Integer validDays;
    private Integer questionLimit;
    private Integer practiceLimit;
    private String description;
    private String icon;
    private Integer status;

}