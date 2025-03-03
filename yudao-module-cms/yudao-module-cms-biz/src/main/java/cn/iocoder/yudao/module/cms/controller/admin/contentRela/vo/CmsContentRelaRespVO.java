package cn.iocoder.yudao.module.cms.controller.admin.contentRela.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;
import com.alibaba.excel.annotation.*;

@Schema(description = "管理后台 - 相关内容 Response VO")
@Data
@ExcelIgnoreUnannotated
public class CmsContentRelaRespVO {

    @Schema(description = "ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "20515")
    @ExcelProperty("ID")
    private Long id;

    @Schema(description = "内容ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "18980")
    @ExcelProperty("内容ID")
    private Long contentId;

    @Schema(description = "关联内容ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "20159")
    @ExcelProperty("关联内容ID")
    private Long relaContentId;

    @Schema(description = "创建时间", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("创建时间")
    private LocalDateTime createTime;

    @Schema(description = "备注", example = "你说的对")
    @ExcelProperty("备注")
    private String remark;

    @Schema(description = "所属站点ID", example = "14228")
    @ExcelProperty("所属站点ID")
    private Long siteId;

}