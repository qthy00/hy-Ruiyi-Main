package cn.iocoder.yudao.module.cms.controller.admin.column.vo;

import lombok.Data;

import java.util.List;

/**
 * @author Lilia
 * @Description
 * @date 2025/3/7 07:44
 **/
@Data
public class CatalogApplyConfigPropsReqVO {
    /*
     * 源栏目ID
     */
    public Long id;

    /*
     * 指定更新的目标栏目Ids，为空表示更新所有子栏目
     */
    public List<Long> toCatalogIds;

    /*
     * 是否覆盖所有扩展属性配置
     */
    public boolean allExtends;

    /*
     * 指定应用的扩展属性Keys
     */
    public List<String> configPropKeys;

    public String publishPipeCode;

    public List<String> publishPipePropKeys;
}
