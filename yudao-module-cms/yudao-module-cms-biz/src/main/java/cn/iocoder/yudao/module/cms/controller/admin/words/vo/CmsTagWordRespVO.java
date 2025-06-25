package cn.iocoder.yudao.module.cms.controller.admin.words.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;
import com.alibaba.excel.annotation.*;

@Schema(description = "管理后台 - 标签词 Response VO")
@Data
@ExcelIgnoreUnannotated
public class CmsTagWordRespVO {

    @Schema(description = "主键ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "4967")
    @ExcelProperty("主键ID")
    private Long id;

    @Schema(description = "分组ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "6541")
    @ExcelProperty("分组ID")
    private Long groupId;

    @Schema(description = "词汇", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("词汇")
    private String word;

    @Schema(description = "编码", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("编码")
    private String code;

    @Schema(description = "跳转链接", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("跳转链接")
    private String logo;

    @Schema(description = "引用次数", requiredMode = Schema.RequiredMode.REQUIRED, example = "18591")
    @ExcelProperty("引用次数")
    private Integer useCount;

    @Schema(description = "点击次数", requiredMode = Schema.RequiredMode.REQUIRED, example = "19828")
    @ExcelProperty("点击次数")
    private Long hitCount;

    @Schema(description = "排序标识", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("排序标识")
    private Long sortFlag;

    @Schema(description = "创建时间", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("创建时间")
    private LocalDateTime createTime;

    @Schema(description = "备注", requiredMode = Schema.RequiredMode.REQUIRED, example = "你猜")
    @ExcelProperty("备注")
    private String remark;

    @Schema(description = "所属站点", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("所属站点")
    private String owner;

    @Schema(description = "所属内容类型")
    @ExcelProperty("所属内容类型")
    private String type;

    @Schema(description = "是否需要静态化列表")
    @ExcelProperty("是否需要静态化列表")
    private Boolean forList;


}