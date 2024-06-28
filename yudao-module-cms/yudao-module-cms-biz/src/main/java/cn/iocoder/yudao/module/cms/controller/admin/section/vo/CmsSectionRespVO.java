package cn.iocoder.yudao.module.cms.controller.admin.section.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

import java.time.LocalDateTime;
import com.alibaba.excel.annotation.*;

@Schema(description = "管理后台 - 章节下的小节 Response VO")
@Data
@ExcelIgnoreUnannotated
public class CmsSectionRespVO {

    @Schema(description = "编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "18103")
    @ExcelProperty("编号")
    private Long id;

    @Schema(description = "小节名", requiredMode = Schema.RequiredMode.REQUIRED, example = "张三")
    @ExcelProperty("小节名")
    private String name;

    @Schema(description = "所属章节ID", example = "14011")
    @ExcelProperty("所属章节ID")
    private Long chapterId;

    @Schema(description = "所属站点ID", example = "32315")
    @ExcelProperty("所属站点ID")
    private Long siteId;

    @Schema(description = "创建时间", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("创建时间")
    private LocalDateTime createTime;

}