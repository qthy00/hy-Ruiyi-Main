package cn.iocoder.yudao.module.cms.dal.dataobject.content.tools;

import cn.iocoder.yudao.framework.datasource.domain.IBackupable;
import com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler;
import lombok.*;
import com.baomidou.mybatisplus.annotation.*;
import org.springframework.beans.BeanUtils;

import java.util.List;

/**
 * 工具模型 DO
 *
 * @author Lilia
 */
@TableName(value = CmsToolsDO.TABLE_NAME, autoResultMap = true)
@Data
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CmsToolsDO implements IBackupable<BCmsToolsDO> {

    public static final String TABLE_NAME = "cms_models_tools";

    /**
     * 信息ID
     */
    @TableId
    private Long contentId;
    /**
     * 站点ID
     */
    private Long siteId;
    /**
     * 工具编号
     */
    private Integer series;
    /**
     * 工具名称
     */
    private String name;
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

    /**
     * 内容属性
     */
    private Integer attributesCopy;

    /**
     * 工具LOGO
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


    /**
     * 分类编号
     */
    @TableField(exist = false)
    private Long categoryId;

    @TableField(exist = false)
    private String categoryName;
    /**
     * 历史版本
     */
    @TableField(typeHandler = JacksonTypeHandler.class)
    private List<CmsToolsHistory> historyVersion;


    private Long relationCategory;

    @Override
    public BCmsToolsDO toBackupEntity() {
        BCmsToolsDO backupEntity = new BCmsToolsDO();
        BeanUtils.copyProperties(this, backupEntity);
        return backupEntity;
    }

}