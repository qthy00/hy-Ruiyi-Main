package cn.iocoder.yudao.module.member.controller.admin.searchHistory.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import java.util.*;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;
import com.alibaba.excel.annotation.*;

@Schema(description = "管理后台 - 用户搜索记录表 Response VO")
@Data
@ExcelIgnoreUnannotated
public class MemberSearchHistoryRespVO {

    @Schema(description = "编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "27590")
    @ExcelProperty("编号")
    private Long id;

    @Schema(description = "用户uid", requiredMode = Schema.RequiredMode.REQUIRED, example = "9807")
    @ExcelProperty("用户uid")
    private Integer uid;

    @Schema(description = "搜索关键词", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("搜索关键词")
    private String keyword;

    @Schema(description = "关键词分词", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("关键词分词")
    private String vicword;

    @Schema(description = "搜索次数", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("搜索次数")
    private Integer num;

    @Schema(description = "搜索结果")
    @ExcelProperty("搜索结果")
    private String result;

    @Schema(description = "创建时间", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("创建时间")
    private LocalDateTime createTime;

}