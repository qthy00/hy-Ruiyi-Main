package cn.iocoder.yudao.module.cms.controller.admin.publishPipe.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;
import com.alibaba.excel.annotation.*;

@Schema(description = "管理后台 - 发布通道 Response VO")
@Data
@ExcelIgnoreUnannotated
public class CmsPublishPipeRespVO {

    @Schema(description = "主键ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "12963")
    @ExcelProperty("主键ID")
    private Long id;

    @Schema(description = "站点ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "3349")
    @ExcelProperty("站点ID")
    private Long siteId;

    @Schema(description = "发布点名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "王五")
    @ExcelProperty("发布点名称")
    private String name;

    @Schema(description = "发布点编码（同站点唯一标识）", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("发布点编码（同站点唯一标识）")
    private String code;

    @Schema(description = "状态 0 启用 1 关闭 ", requiredMode = Schema.RequiredMode.REQUIRED, example = "2")
    @ExcelProperty("状态 0 启用 1 关闭 ")
    private Integer status;

    @Schema(description = "排序", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("排序")
    private Long sort;

    @Schema(description = "创建时间", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("创建时间")
    private LocalDateTime createTime;

    @Schema(description = "备注", example = "你说的对")
    @ExcelProperty("备注")
    private String remark;

}