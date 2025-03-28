package cn.iocoder.yudao.module.cms.controller.admin.link.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;
import com.alibaba.excel.annotation.*;

@Schema(description = "管理后台 - 友链分组 Response VO")
@Data
@ExcelIgnoreUnannotated
public class CmsLinkGroupRespVO {

    @Schema(description = "主键ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "6599")
    @ExcelProperty("主键ID")
    private Long id;

    @Schema(description = "所属站点ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "607")
    @ExcelProperty("所属站点ID")
    private Long siteId;

    @Schema(description = "分组名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "赵六")
    @ExcelProperty("分组名称")
    private String name;

    @Schema(description = "分组编码", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("分组编码")
    private String code;

    @Schema(description = "排序标识", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("排序标识")
    private Long sortFlag;

    @Schema(description = "更新时间", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("更新时间")
    private LocalDateTime updateTime;

    @Schema(description = "备注", example = "你说的对")
    @ExcelProperty("备注")
    private String remark;

}