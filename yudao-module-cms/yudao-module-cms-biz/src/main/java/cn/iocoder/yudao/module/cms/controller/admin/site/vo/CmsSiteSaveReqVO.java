package cn.iocoder.yudao.module.cms.controller.admin.site.vo;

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

//    @Schema(description = "父站点ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "16555")
//    @NotNull(message = "父站点ID不能为空")
//    private Long parentId;

    @Schema(description = "网站名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "好游科技")
    @NotEmpty(message = "网站名称不能为空")
    private String name;

    @Schema(description = "描述", example = "")
    private String description;

    @Schema(description = "站点LOGO")
    private String logo;

    @Schema(description = "网站链接", example = "https://www.qthy.cc")
    private String url;

    @Schema(description = "网站路径")
    private String path;

//    @Schema(description = "续费日期")
//    private LocalDateTime overdueTime;

//    @Schema(description = "icp信息", requiredMode = Schema.RequiredMode.REQUIRED)
//    @NotEmpty(message = "icp信息不能为空")
//    private String icp;

    @Schema(description = "icp信息")
    private String icp;

    @Schema(description = "排序", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "排序不能为空")
    private Integer myOrder;

    @Schema(description = "状态", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @NotNull(message = "状态不能为空")
    private Integer status;

}