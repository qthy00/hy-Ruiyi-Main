package cn.iocoder.yudao.module.cms.controller.admin.content.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import jakarta.validation.constraints.*;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;

@Schema(description = "管理后台 - 内容操作记录新增/修改 Request VO")
@Data
public class CmsContentOpLogSaveReqVO {

    @Schema(description = "ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "4285")
    private Long id;

    @Schema(description = "站点ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "11956")
    @NotNull(message = "站点ID不能为空")
    private Long siteId;

    @Schema(description = "内容ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "1409")
    @NotNull(message = "内容ID不能为空")
    private Long contentId;

    @Schema(description = "操作方式", requiredMode = Schema.RequiredMode.REQUIRED, example = "2")
    @NotEmpty(message = "操作方式不能为空")
    private String type;

    @Schema(description = "操作明细")
    private String details;

    @Schema(description = "操作人类型", requiredMode = Schema.RequiredMode.REQUIRED, example = "2")
    @NotEmpty(message = "操作人类型不能为空")
    private String operatorType;

    @Schema(description = "操作人", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty(message = "操作人不能为空")
    private String operator;

    @Schema(description = "日志时间", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "日志时间不能为空")
    private LocalDateTime logTime;

}