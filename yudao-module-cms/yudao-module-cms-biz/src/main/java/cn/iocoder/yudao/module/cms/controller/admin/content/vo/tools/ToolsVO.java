package cn.iocoder.yudao.module.cms.controller.admin.content.vo.tools;

import cn.iocoder.yudao.module.cms.controller.admin.column.vo.CmsColumnTagRespVO;
import cn.iocoder.yudao.module.cms.controller.admin.content.vo.ContentVO;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.CmsContentDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.tools.CmsToolsDO;
import cn.iocoder.yudao.module.cms.dal.dataobject.content.tools.CmsToolsHistory;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler;
import lombok.Getter;
import lombok.Setter;

import java.util.List;
import java.util.Objects;

/**
 * @author Lilia
 * @Description
 * @date 2025/3/4 23:20
 **/
@Getter
@Setter
public class ToolsVO extends ContentVO {

    /**
     * 工具编号
     */
    private Integer series;
    /**
     * 版本号
     */
    private String version;
    /**
     * 工具名称
     */
    private String name;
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
     * 工具价格
     */
    private Integer price;
    /**
     * 是否在前端展示价格：1=是，0=否
     */
    private Boolean showPrice;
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
     * 使用次数
     */
    private Long usageCount;
    /**
     * 路由路径
     */
    private String path;
    /**
     * 组件
     */
    private String component;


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
    /**
     * 历史版本
     */
    @TableField(typeHandler = JacksonTypeHandler.class)
    private List<CmsToolsHistory> historyVersion;


    private CmsColumnTagRespVO relationCateInfo;

    public static ToolsVO newInstance(CmsContentDO content, CmsToolsDO tools) {
        ToolsVO vo = new ToolsVO();
        vo.initByContent(content, true);
        if (Objects.nonNull(tools)) {
            vo.setSeries(tools.getSeries());
            vo.setVersion(tools.getVersion());
            vo.setDescription(tools.getDescription());
            vo.setUpdateDescription(tools.getUpdateDescription());
            vo.setReleaseNotes(tools.getReleaseNotes());
            vo.setPaid(tools.getPaid());
            vo.setPrice(tools.getPrice());
            vo.setTrialNum(tools.getTrialNum());
            vo.setDiscount(tools.getDiscount());
            vo.setPaymentType(tools.getPaymentType());
            vo.setHistoryVersion(tools.getHistoryVersion());
            vo.setIcon(tools.getIcon());
            vo.setRating(tools.getRating());
            vo.setComponent(tools.getComponent());
            vo.setUsageCount(tools.getUsageCount());
            vo.setShowPrice(tools.getShowPrice());
            vo.setLogo(tools.getLogo());
            vo.setAffiliateType(tools.getAffiliateType());
            vo.setFirstAffiliatePrice(tools.getFirstAffiliatePrice());
            vo.setSecondAffiliatePrice(tools.getSecondAffiliatePrice());
        }
        return vo;
    }
}
