package cn.iocoder.yudao.module.cms.controller.admin.site.vo;

import cn.iocoder.yudao.framework.security.core.LoginUser;
import cn.iocoder.yudao.module.cms.controller.admin.publishPipe.vo.CmsPublishPipePropVO;
import com.alibaba.excel.annotation.ExcelIgnoreUnannotated;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

import java.util.List;

/**
 * @author Lilia
 * @Description
 * @date 2025/2/19 12:05
 **/
@Schema(description = "管理后台 - 站点默认模板 Response VO")
@Data
@ExcelIgnoreUnannotated
public class CmsSiteDefaultTemplateVO {
    /*
     * 站点ID
     */
    @Schema(description = "站点ID", example = "17985")
    public Long siteId;

    /*
     * 已用到指定栏目IDs
     */
    @Schema(description = "已用到指定栏目IDs", example = "17985")
    public List<Long> toCatalogIds;

    /*
     * 默认模板属性
     */
    @Schema(description = "默认模板属性", example = "17985")
    @NotEmpty(message = "默认模板属性不能为空")
    public List<CmsPublishPipePropVO> publishPipeProps;

    private LoginUser operator;
}
