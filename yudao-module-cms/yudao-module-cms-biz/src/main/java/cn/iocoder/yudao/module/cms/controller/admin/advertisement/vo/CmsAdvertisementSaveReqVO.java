package cn.iocoder.yudao.module.cms.controller.admin.advertisement.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import jakarta.validation.constraints.*;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;

@Schema(description = "管理后台 - 广告新增/修改 Request VO")
@Data
public class CmsAdvertisementSaveReqVO {

    @Schema(description = "ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "19593")
    private Long id;

    @Schema(description = "所属站点ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "23466")
    @NotNull(message = "所属站点ID不能为空")
    private Long siteId;

    @Schema(description = "所属广告位ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "29807")
    @NotNull(message = "所属广告位ID不能为空")
    private Long adSpaceId;

    @Schema(description = "类型", requiredMode = Schema.RequiredMode.REQUIRED, example = "2")
    @NotEmpty(message = "类型不能为空")
    private String type;

    @Schema(description = "名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "王五")
    @NotEmpty(message = "名称不能为空")
    private String name;

    @Schema(description = "权重", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "权重不能为空")
    private Integer weight;

    @Schema(description = "关键词")
    private String keywords;

    @Schema(description = "状态", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @NotNull(message = "状态不能为空")
    private Boolean status;

    @Schema(description = "上线时间", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "上线时间不能为空")
    private LocalDateTime onlineDate;

    @Schema(description = "下线时间", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "下线时间不能为空")
    private LocalDateTime offlineDate;

    @Schema(description = "跳转地址", example = "https://www.qthy.cc")
    private String redirectUrl;

    @Schema(description = "素材地址")
    private String resourcePath;

    @Schema(description = "备注", example = "你说的对")
    private String remark;

}