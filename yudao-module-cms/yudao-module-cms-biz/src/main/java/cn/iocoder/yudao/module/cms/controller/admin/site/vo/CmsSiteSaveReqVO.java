package cn.iocoder.yudao.module.cms.controller.admin.site.vo;

import cn.iocoder.yudao.module.cms.controller.admin.publishPipe.vo.CmsPublishPipePropVO;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

import java.util.List;
import java.util.Map;

/**
 * @author qthy-Lilia
 */
@Schema(description = "管理后台 - 网站管理新增/修改 Request VO")
@Data
public class CmsSiteSaveReqVO {

    @Schema(description = "站点ID", example = "16555")
    private Long id;

    @Schema(description = "父站点ID")
    private Long parentId;

    @Schema(description = "所属部门")
    private Long deptId;

    @Schema(description = "网站名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "好游科技")
    @NotEmpty(message = "网站名称不能为空")
    private String name;

    @Schema(description = "描述", example = "")
    private String description;

    @Schema(description = "站点LOGO")
    private String logo;

    @Schema(description = "站点根目录" , requiredMode = Schema.RequiredMode.REQUIRED, example = "qthy")
    @Pattern(regexp = "^[A-Za-z0-9]+$", message = "站点目录只能使用大小写字母及数字组合")
    private String path;

//    @Schema(description = "续费日期")
//    private LocalDateTime overdueTime;

    @Schema(description = "icp信息")
    private String icp;

    @Schema(description = "排序", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "排序不能为空")
    private Integer myOrder;

    @Schema(description = "状态",  example = "1")
    private Integer status;

    @Schema(description = "站点资源访问域名")
    private String resourceUrl;

    @Schema(description = "静态文件后缀名")
    private String staticSuffix;

    @Schema(description = "SEO关键词")
    private String seoKeywords;

    @Schema(description = "SEO描述")
    private String seoDescription;

    @Schema(description = "SEO标题")
    private String seoTitle;

    @Schema(description = "扩展属性配置")
    private Map<String, String> configProps;

    @Schema(description = "发布通道配置")
    private List<CmsPublishPipePropVO> publishPipeData;

    @Schema(description = "扩展字段属性")
    private Map<String, Object> params;
}