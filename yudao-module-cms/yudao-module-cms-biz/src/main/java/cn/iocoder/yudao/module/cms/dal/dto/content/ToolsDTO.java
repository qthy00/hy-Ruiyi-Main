package cn.iocoder.yudao.module.cms.dal.dto.content;

import cn.iocoder.yudao.module.cms.dal.dataobject.content.CmsContentDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.tools.CmsToolsDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.tools.CmsToolsHistory;
import lombok.Data;
import org.springframework.beans.BeanUtils;

import java.util.List;

/**
 * @author Lilia
 * @Description
 * @date 2025/6/30 10:42
 **/
@Data
public class ToolsDTO extends ContentDTO {

    /**
     * 工具编号
     */
    private Integer series;
    /**
     * 版本号
     */
    private String version;
    /**
     * 工具描述
     */
    private String description;
    /**
     * 版本更新说明
     */
    private String updateDescription;
    /**
     * 发布说明
     */
    private String releaseNotes;
    /**
     * 是否为付费工具：1=是，0=否
     */
    private Boolean paid;
    /**
     * 是否在前端展示价格：1=是，0=否
     */
    private Boolean showPrice;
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
     * 评分
     */
    private Integer rating;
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
     * 历史版本
     */
    private List<CmsToolsHistory> historyVersion;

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

    private Long relationCategory;

    public static ToolsDTO newInstance(CmsContentDO content, CmsToolsDO tools, boolean preview) {
        ToolsDTO dto = new ToolsDTO();
        dto.initByContent(content, preview);
        BeanUtils.copyProperties(tools, dto);
        return dto;
    }

}

