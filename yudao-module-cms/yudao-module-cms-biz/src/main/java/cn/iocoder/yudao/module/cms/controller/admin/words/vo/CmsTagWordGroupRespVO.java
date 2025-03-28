package cn.iocoder.yudao.module.cms.controller.admin.words.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;
import com.alibaba.excel.annotation.*;

@Schema(description = "管理后台 - 标签词组 Response VO")
@Data
@ExcelIgnoreUnannotated
public class CmsTagWordGroupRespVO {

    @Schema(description = "主键ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "3963")
    @ExcelProperty("主键ID")
    private Long id;

    @Schema(description = "父级ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "1718")
    @ExcelProperty("父级ID")
    private Long parentId;

    @Schema(description = "名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "王五")
    @ExcelProperty("名称")
    private String name;

    @Schema(description = "唯一编码", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("唯一编码")
    private String code;

    @Schema(description = "图片", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("图片")
    private String logo;

    @Schema(description = "排序标识", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("排序标识")
    private Long sortFlag;

    @Schema(description = "创建时间", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("创建时间")
    private LocalDateTime createTime;

    @Schema(description = "备注", requiredMode = Schema.RequiredMode.REQUIRED, example = "随便")
    @ExcelProperty("备注")
    private String remark;

    @Schema(description = "所属站点", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("所属站点")
    private String owner;

    @Schema(description = "总词数", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("总词数")
    private Long wordTotal;

}