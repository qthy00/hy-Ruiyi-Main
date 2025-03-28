package cn.iocoder.yudao.module.search.controller.admin.log.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;
import com.alibaba.excel.annotation.*;

@Schema(description = "管理后台 - 搜索日志 Response VO")
@Data
@ExcelIgnoreUnannotated
public class SearchLogRespVO {

    @Schema(description = "主键ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "1733")
    @ExcelProperty("主键ID")
    private Long id;

    @Schema(description = "搜索词", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("搜索词")
    private String word;

    @Schema(description = "Header:UserAgent")
    @ExcelProperty("Header:UserAgent")
    private String userAgent;

    @Schema(description = "IP地址")
    @ExcelProperty("IP地址")
    private String ip;

    @Schema(description = "Header:Referer")
    @ExcelProperty("Header:Referer")
    private String referer;

    @Schema(description = "搜索客户端类型", example = "2")
    @ExcelProperty("搜索客户端类型")
    private String clientType;

    @Schema(description = "来源")
    @ExcelProperty("来源")
    private String source;

    @Schema(description = "属地")
    @ExcelProperty("属地")
    private String location;

    @Schema(description = "创建时间", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("创建时间")
    private LocalDateTime createTime;

}