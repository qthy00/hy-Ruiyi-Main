package cn.iocoder.yudao.module.search.controller.admin.log.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import jakarta.validation.constraints.*;

@Schema(description = "管理后台 - 搜索日志新增/修改 Request VO")
@Data
public class SearchLogSaveReqVO {

    @Schema(description = "主键ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "1733")
    private Long id;

    @Schema(description = "搜索词", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty(message = "搜索词不能为空")
    private String word;

    @Schema(description = "Header:UserAgent")
    private String userAgent;

    @Schema(description = "IP地址")
    private String ip;

    @Schema(description = "Header:Referer")
    private String referer;

    @Schema(description = "搜索客户端类型", example = "2")
    private String clientType;

    @Schema(description = "来源")
    private String source;

    @Schema(description = "属地")
    private String location;

}