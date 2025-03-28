package cn.iocoder.yudao.module.cms.controller.admin.core.vo;

import cn.iocoder.yudao.module.cms.service.dynamicPage.CmsDynamicPageTypeService;
import com.alibaba.excel.annotation.ExcelIgnoreUnannotated;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

/**
 * @author Lilia
 * @Description
 * @date 2025/2/21 00:49
 **/
@Schema(description = "管理后台 - 系统动态模板 Response VO")
@Data
@ExcelIgnoreUnannotated
public class CmsDynamicPageTypeVO {

    private String type;

    private String name;

    private String desc;

    private String requestPath;

    private String publishPipeKey;

    private List<CmsDynamicPageTypeService.RequestArg> requestArgs;

    public static CmsDynamicPageTypeVO newInstance(CmsDynamicPageTypeService dynamicPageType) {
        CmsDynamicPageTypeVO vo = new CmsDynamicPageTypeVO();
        vo.setType(dynamicPageType.getType());
        vo.setName(dynamicPageType.getName());
        vo.setDesc(dynamicPageType.getDesc());
        vo.setRequestPath(dynamicPageType.getRequestPath());
        vo.setPublishPipeKey(dynamicPageType.getPublishPipeKey());
        vo.setRequestArgs(dynamicPageType.getRequestArgs());
        return vo;
    }
}
