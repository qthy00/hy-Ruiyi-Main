package cn.iocoder.yudao.module.cms.controller.admin.site.vo;

import cn.iocoder.yudao.module.cms.controller.admin.publishPipe.vo.CmsPublishPipePropVO;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

import java.util.*;

import jakarta.validation.constraints.*;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDateTime;

/**
 * @author qthy-Lilia
 */
@Schema(description = "管理后台 - 网站管理新增/修改 Request VO")
@Data
public class CmsSiteSaveReqVO {
    @Schema(description = "站点ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "16555")
    private Long id;

    @Schema(description = "父站点ID")
    private Long parentId;

    @Schema(description = "网站名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "好游科技")
    @NotEmpty(message = "网站名称不能为空")
    private String name;

    @Schema(description = "描述", example = "")
    private String description;

    @Schema(description = "站点LOGO")
    private String logo;

    @Schema(description = "网站链接", example = "https://www.qthy.cc")
    private String url;

    @Schema(description = "站点根目录")
    private String path;

//    @Schema(description = "续费日期")
//    private LocalDateTime overdueTime;

    @Schema(description = "icp信息")
    private String icp;

    @Schema(description = "排序", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "排序不能为空")
    private Integer myOrder;

    @Schema(description = "状态", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    private Integer status;

    @Schema(description = "站点资源访问域名", requiredMode = Schema.RequiredMode.REQUIRED)
    private String resourceUrl;
    @Schema(description = "静态文件后缀名", requiredMode = Schema.RequiredMode.REQUIRED)
    private String staticSuffix;
    @Schema(description = "SEO关键词", requiredMode = Schema.RequiredMode.REQUIRED)
    private String seoKeywords;
    @Schema(description = "SEO描述", requiredMode = Schema.RequiredMode.REQUIRED)
    private String seoDescription;
    @Schema(description = "SEO标题", requiredMode = Schema.RequiredMode.REQUIRED)
    private String seoTitle;

    @Schema(description = "扩展属性配置", requiredMode = Schema.RequiredMode.REQUIRED)
    private Map<String, String> configProps;
    @Schema(description = "发布通道配置", requiredMode = Schema.RequiredMode.REQUIRED)
    private List<CmsPublishPipePropVO> publishPipeData;
    @Schema(description = "扩展字段属性", requiredMode = Schema.RequiredMode.REQUIRED)
    private Map<String, Object> params;
}