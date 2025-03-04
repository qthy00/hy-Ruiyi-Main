package cn.iocoder.yudao.module.cms.controller.admin.content.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;
import com.alibaba.excel.annotation.*;

@Schema(description = "管理后台 - 内容操作记录 Response VO")
@Data
@ExcelIgnoreUnannotated
public class CmsContentOpLogRespVO {

    @Schema(description = "ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "4285")
    @ExcelProperty("ID")
    private Long id;

    @Schema(description = "站点ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "11956")
    @ExcelProperty("站点ID")
    private Long siteId;

    @Schema(description = "内容ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "1409")
    @ExcelProperty("内容ID")
    private Long contentId;

    @Schema(description = "操作方式", requiredMode = Schema.RequiredMode.REQUIRED, example = "2")
    @ExcelProperty("操作方式")
    private String type;

    @Schema(description = "操作明细")
    @ExcelProperty("操作明细")
    private String details;

    @Schema(description = "操作人类型", requiredMode = Schema.RequiredMode.REQUIRED, example = "2")
    @ExcelProperty("操作人类型")
    private String operatorType;

    @Schema(description = "操作人", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("操作人")
    private String operator;

    @Schema(description = "日志时间", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("日志时间")
    private LocalDateTime logTime;

}