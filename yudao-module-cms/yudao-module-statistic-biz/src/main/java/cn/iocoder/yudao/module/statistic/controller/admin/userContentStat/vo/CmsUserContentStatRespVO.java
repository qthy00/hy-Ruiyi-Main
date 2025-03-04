package cn.iocoder.yudao.module.statistic.controller.admin.userContentStat.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;
import com.alibaba.excel.annotation.*;

@Schema(description = "管理后台 - 后台用户内容统计数据 Response VO")
@Data
@ExcelIgnoreUnannotated
public class CmsUserContentStatRespVO {

    @Schema(description = "ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "6525")
    @ExcelProperty("ID")
    private Long id;

    @Schema(description = "站点ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "7391")
    @ExcelProperty("站点ID")
    private Long siteId;

    @Schema(description = "用户ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "28347")
    @ExcelProperty("用户ID")
    private Long userId;

    @Schema(description = "用户名", requiredMode = Schema.RequiredMode.REQUIRED, example = "王五")
    @ExcelProperty("用户名")
    private String userName;

    @Schema(description = "初稿内容数", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("初稿内容数")
    private Integer draftTotal;

    @Schema(description = "待发布内容数", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("待发布内容数")
    private Integer toPublishTotal;

    @Schema(description = "已发布内容数", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("已发布内容数")
    private Integer publishedTotal;

    @Schema(description = "已下线内容数", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("已下线内容数")
    private Integer offlineTotal;

    @Schema(description = "重新编辑内容数", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("重新编辑内容数")
    private Integer editingTotal;

    @Schema(description = "创建时间", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("创建时间")
    private LocalDateTime createTime;

}