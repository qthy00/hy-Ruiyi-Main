package cn.iocoder.yudao.module.cms.controller.admin.dynamicPage.vo;

import cn.iocoder.yudao.module.cms.service.dynamicPage.IDynamicPageInitData;
import com.alibaba.excel.annotation.ExcelIgnoreUnannotated;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * @author Lilia
 * @Description
 * @date 2025/2/22 14:36
 **/
@Schema(description = "管理后台 - 自定义动态页面初始化数据类型 Response VO")
@Data
@ExcelIgnoreUnannotated
public class DynamicPageInitDataTypeVO {

    @Schema(description = "类型")
    private String type;


    @Schema(description = "名称")
    private String name;

    public static DynamicPageInitDataTypeVO newInstance(IDynamicPageInitData dynamicPageInitData) {
        DynamicPageInitDataTypeVO vo = new DynamicPageInitDataTypeVO();
        vo.setType(dynamicPageInitData.getType());
        vo.setName(dynamicPageInitData.getName());
        return vo;
    }
}
