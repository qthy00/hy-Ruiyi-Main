package cn.iocoder.yudao.module.cms.api.content.dto;

import lombok.Data;

/**
 * @author Lilia
 * @Description
 * @date 2025/7/4 03:31
 **/
@Data
public class CmsToolsDTO {

    /**
     * 信息ID
     */
    private Long contentId;

    /**
     * 工具编号
     */
    private Integer series;

    /**
     * 工具名称
     */
    private String name;
    /**
     * 工具描述
     */
    private String description;

    /**
     * 图标
     */
    private String icon;
    /**
     * 路由路径
     */
    private String path;
    /**
     * 组件
     */
    private String component;
    /**
     * 是否为付费工具：1=是，0=否
     */
    private Boolean paid;
    /**
     * 工具价格
     */
    private Integer price;
    /**
     * 免费试用次数，0表示无试用
     */
    private Integer trialNum;
    /**
     * 折扣率，100表示无折扣
     */
    private Integer discount;
    /**
     * 付费类型：1=单次购买，2=订阅制，3=按次付费
     */
    private Integer paymentType;
    /**
     * 付费类型：1=单次购买，2=订阅制，3=按次付费
     */
    private String logo;

    // ========== 分销相关字段 =========

    /**
     * 分销类型
     *
     * false - 默认
     * true - 自行设置
     */
    private Boolean affiliateType;

    /**
     * 一级分销的佣金，单位：分
     */
    private Integer firstAffiliatePrice;
    /**
     * 二级分销的佣金，单位：分
     */
    private Integer secondAffiliatePrice;


}
