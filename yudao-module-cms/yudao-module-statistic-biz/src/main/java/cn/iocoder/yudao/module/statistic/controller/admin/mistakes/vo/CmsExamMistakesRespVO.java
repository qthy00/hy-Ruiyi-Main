package cn.iocoder.yudao.module.statistic.controller.admin.mistakes.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import java.util.*;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;
import com.alibaba.excel.annotation.*;
/**
 * @author Lilia
 * @Description
 * @date 2024-09-16 1:08
 **/
@Schema(description = "管理后台 - 用户错题记录 Response VO")
@Data
@ExcelIgnoreUnannotated
public class CmsExamMistakesRespVO {

    @Schema(description = "编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "18573")
    @ExcelProperty("编号")
    private Long id;

    @Schema(description = "用户唯一id", requiredMode = Schema.RequiredMode.REQUIRED, example = "1700")
    @ExcelProperty("用户唯一id")
    private String uid;

    @Schema(description = "错误的题目ID", example = "10742")
    @ExcelProperty("错误的题目ID")
    private Long questionId;

    @Schema(description = "错误次数", example = "4108")
    @ExcelProperty("错误次数")
    private Integer mistakeCount;

    @Schema(description = "创建时间", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("创建时间")
    private LocalDateTime createTime;

}