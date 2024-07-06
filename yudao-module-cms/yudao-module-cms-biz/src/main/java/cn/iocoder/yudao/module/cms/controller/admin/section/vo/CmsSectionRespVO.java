package cn.iocoder.yudao.module.cms.controller.admin.section.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

import java.time.LocalDateTime;
import com.alibaba.excel.annotation.*;
/**
 * @author Lilia
 * @Description
 * @date 2024-06-29 15:53
 **/
@Schema(description = "管理后台 - 章节下的小节 Response VO")
@Data
@ExcelIgnoreUnannotated
public class CmsSectionRespVO {

    @Schema(description = "编号")
    @ExcelProperty("编号")
    private Long id;

    @Schema(description = "小节名")
    @ExcelProperty("小节名")
    private String name;

    @Schema(description = "所属章节ID", example = "14011")
    @ExcelProperty("所属章节ID")
    private Long chapterId;

    @Schema(description = "章节名")
    @ExcelProperty("章节名")
    private String chapterName;

    @Schema(description = "排序")
    private Integer myOrder;

    @Schema(description = "所属站点ID", example = "32315")
    @ExcelProperty("所属站点ID")
    private Long siteId;

}