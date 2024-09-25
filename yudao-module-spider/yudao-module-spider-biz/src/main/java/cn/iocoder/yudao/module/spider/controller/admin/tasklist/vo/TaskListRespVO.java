package cn.iocoder.yudao.module.spider.controller.admin.tasklist.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import java.util.*;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;
import com.alibaba.excel.annotation.*;
import cn.iocoder.yudao.framework.excel.core.annotations.DictFormat;
import cn.iocoder.yudao.framework.excel.core.convert.DictConvert;

@Schema(description = "管理后台 - 任务列表 Response VO")
@Data
@ExcelIgnoreUnannotated
public class TaskListRespVO {

    @Schema(description = "创建时间", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("创建时间")
    private LocalDateTime createTime;

    @Schema(description = "索引id", requiredMode = Schema.RequiredMode.REQUIRED, example = "8066")
    @ExcelProperty("索引id")
    private Integer id;

    @Schema(description = "状态", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @ExcelProperty(value = "状态", converter = DictConvert.class)
    @DictFormat("common_status") // TODO 代码优化：建议设置到对应的 DictTypeConstants 枚举类中
    private Integer status;

    @Schema(description = "任务名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "芋艿")
    @ExcelProperty("任务名称")
    private String taskName;

    @Schema(description = "已采集量", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("已采集量")
    private Integer dataVolume;

    @Schema(description = "入口链接", example = "https://www.qthy.cc")
    @ExcelProperty("入口链接")
    private String taskUrl;

    @Schema(description = "任务说明")
    @ExcelProperty("任务说明")
    private String taskText;

}