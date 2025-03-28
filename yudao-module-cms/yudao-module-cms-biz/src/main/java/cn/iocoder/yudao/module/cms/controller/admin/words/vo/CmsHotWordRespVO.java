package cn.iocoder.yudao.module.cms.controller.admin.words.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;
import com.alibaba.excel.annotation.*;

@Schema(description = "管理后台 - 热词 Response VO")
@Data
@ExcelIgnoreUnannotated
public class CmsHotWordRespVO {

    @Schema(description = "主键ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "3508")
    @ExcelProperty("主键ID")
    private Long id;

    @Schema(description = "分组ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "12037")
    @ExcelProperty("分组ID")
    private Long groupId;

    @Schema(description = "词汇", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("词汇")
    private String word;

    @Schema(description = "跳转链接", requiredMode = Schema.RequiredMode.REQUIRED, example = "https://www.qthy.cc")
    @ExcelProperty("跳转链接")
    private String url;

    @Schema(description = "跳转方式", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("跳转方式")
    private String urlTarget;

    @Schema(description = "引用次数", requiredMode = Schema.RequiredMode.REQUIRED, example = "13349")
    @ExcelProperty("引用次数")
    private Integer useCount;

    @Schema(description = "点击次数", requiredMode = Schema.RequiredMode.REQUIRED, example = "4969")
    @ExcelProperty("点击次数")
    private Long hitCount;

    @Schema(description = "创建时间", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("创建时间")
    private LocalDateTime createTime;

    @Schema(description = "备注", requiredMode = Schema.RequiredMode.REQUIRED, example = "你猜")
    @ExcelProperty("备注")
    private String remark;

    @Schema(description = "所属站点", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("所属站点")
    private String owner;

}