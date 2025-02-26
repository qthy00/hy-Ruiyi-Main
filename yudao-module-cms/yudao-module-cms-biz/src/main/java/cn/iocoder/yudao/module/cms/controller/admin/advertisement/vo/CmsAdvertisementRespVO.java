package cn.iocoder.yudao.module.cms.controller.admin.advertisement.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;
import com.alibaba.excel.annotation.*;

@Schema(description = "管理后台 - 广告 Response VO")
@Data
@ExcelIgnoreUnannotated
public class CmsAdvertisementRespVO {

    @Schema(description = "ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "19593")
    @ExcelProperty("ID")
    private Long id;

    @Schema(description = "所属站点ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "23466")
    @ExcelProperty("所属站点ID")
    private Long siteId;

    @Schema(description = "所属广告位ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "29807")
    @ExcelProperty("所属广告位ID")
    private Long adSpaceId;

    @Schema(description = "类型", requiredMode = Schema.RequiredMode.REQUIRED, example = "2")
    @ExcelProperty("类型")
    private String type;

    @Schema(description = "名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "王五")
    @ExcelProperty("名称")
    private String name;

    @Schema(description = "权重", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("权重")
    private Integer weight;

    @Schema(description = "关键词")
    @ExcelProperty("关键词")
    private String keywords;

    @Schema(description = "状态", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @ExcelProperty("状态")
    private Boolean status;

    @Schema(description = "上线时间", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("上线时间")
    private LocalDateTime onlineDate;

    @Schema(description = "下线时间", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("下线时间")
    private LocalDateTime offlineDate;

    @Schema(description = "跳转地址", example = "https://www.qthy.cc")
    @ExcelProperty("跳转地址")
    private String redirectUrl;

    @Schema(description = "素材地址")
    @ExcelProperty("素材地址")
    private String resourcePath;

    @Schema(description = "创建时间", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("创建时间")
    private LocalDateTime createTime;

    @Schema(description = "备注", example = "你说的对")
    @ExcelProperty("备注")
    private String remark;

}