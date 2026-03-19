package cn.iocoder.yudao.module.cms.controller.admin.column.vo;

import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

import java.util.List;
import java.util.Map;

/**
 * @author Lilia
 * @Description
 * @date 2025/3/7 07:44
 **/
@Data
public class CatalogBatchSettingReqVO {

    /*
     * 指定更新的目标栏目Ids
     */
    @NotEmpty
    public List<Long> catalogIds;
    /**
     * 是否显示到导航
     */
    public Boolean visible;
    /**
     * 栏目类型
     */
    public String catalogType;
    /**
     * 链接栏目地址
     */
    public String redirectUrl;
    /**
     * 内容路径规则
     */
    public String detailNameRule;
    /**
     * 是否静态化
     */
    public Boolean staticFlag;
    /**
     * 是否为终极栏目
     */
    public Boolean tagIgnore;
    /**
     * 栏目标签忽略
     */
    public Boolean isLast;

    /*
     * 指定应用的扩展属性Keys
     */
    public Map<String, Map<String, Object>> publishPipeProps;
}
