package cn.iocoder.yudao.module.cms.controller.admin.chapter.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

import java.time.LocalDateTime;
import com.alibaba.excel.annotation.*;
/**
 * @author Lilia
 * @Description
 * @date 2024-06-29 15:50
 **/
@Schema(description = "管理后台 - 章节 Response VO")
@Data
@ExcelIgnoreUnannotated
public class CmsChapterRespVO {

    @Schema(description = "编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "20659")
    @ExcelProperty("编号")
    private Long id;

    @Schema(description = "章节名", requiredMode = Schema.RequiredMode.REQUIRED, example = "王五")
    @ExcelProperty("章节名")
    private String name;

    @Schema(description = "所属科目ID", example = "17985")
    @ExcelProperty("所属科目ID")
    private Long subjectId;

    @Schema(description = "所属站点ID", example = "26507")
    @ExcelProperty("所属站点ID")
    private Long siteId;

    @Schema(description = "创建时间")
    @ExcelProperty("创建时间")
    private LocalDateTime createTime;

}