package cn.iocoder.yudao.module.cms.controller.admin.dynamicPage.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;
import com.alibaba.excel.annotation.*;

@Schema(description = "管理后台 - 动态页面 Response VO")
@Data
@ExcelIgnoreUnannotated
public class CmsDynamicPageRespVO {

    @Schema(description = "ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "13206")
    @ExcelProperty("ID")
    private Long id;

    @Schema(description = "站点ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "24342")
    @ExcelProperty("站点ID")
    private Long siteId;

    @Schema(description = "名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "芋艿")
    @ExcelProperty("名称")
    private String name;

    @Schema(description = "编码", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("编码")
    private String code;

    @Schema(description = "路径", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("路径")
    private String path;

    @Schema(description = "描述", requiredMode = Schema.RequiredMode.REQUIRED, example = "你说的对")
    @ExcelProperty("描述")
    private String description;

    @Schema(description = "初始数据类型", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("初始数据类型")
    private List<String> initDataTypes;

    @Schema(description = "发布通道模板配置", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("发布通道模板配置")
    private Map<String, String> templates;

    @Schema(description = "创建时间", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("创建时间")
    private LocalDateTime createTime;

    @Schema(description = "备注", requiredMode = Schema.RequiredMode.REQUIRED, example = "随便")
    @ExcelProperty("备注")
    private String remark;

}