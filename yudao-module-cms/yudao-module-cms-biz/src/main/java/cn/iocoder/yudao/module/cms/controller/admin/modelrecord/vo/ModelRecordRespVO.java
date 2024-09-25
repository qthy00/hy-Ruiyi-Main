package cn.iocoder.yudao.module.cms.controller.admin.modelrecord.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import java.util.*;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;
import com.alibaba.excel.annotation.*;

@Schema(description = "管理后台 - 信息内容数据表记录 Response VO")
@Data
@ExcelIgnoreUnannotated
public class ModelRecordRespVO {

    @Schema(description = "索引id", requiredMode = Schema.RequiredMode.REQUIRED, example = "19418")
    @ExcelProperty("索引id")
    private Integer id;

    @Schema(description = "表类型", example = "2")
    @ExcelProperty("表类型")
    private Integer type;

    @Schema(description = "表名称", example = "赵六")
    @ExcelProperty("表名称")
    private String bname;

    @Schema(description = "表说明", example = "王五")
    @ExcelProperty("表说明")
    private String name;

    @Schema(description = "状态（0正常 1停用）", requiredMode = Schema.RequiredMode.REQUIRED, example = "2")
    @ExcelProperty("状态（0正常 1停用）")
    private Integer status;

    @Schema(description = "创建时间", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("创建时间")
    private LocalDateTime createTime;

    @Schema(description = "删除时间")
    @ExcelProperty("删除时间")
    private LocalDateTime deletedTime;

}