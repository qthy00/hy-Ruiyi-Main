package cn.iocoder.yudao.module.cms.controller.admin.modelrecord.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import jakarta.validation.constraints.*;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;

@Schema(description = "管理后台 - 信息内容数据表记录新增/修改 Request VO")
@Data
public class ModelRecordSaveReqVO {

    @Schema(description = "索引id", requiredMode = Schema.RequiredMode.REQUIRED, example = "19418")
    private Integer id;

    @Schema(description = "表类型", example = "2")
    private Integer type;

    @Schema(description = "表名称", example = "赵六")
    private String bname;

    @Schema(description = "表说明", example = "王五")
    private String name;

    @Schema(description = "状态（0正常 1停用）", requiredMode = Schema.RequiredMode.REQUIRED, example = "2")
    @NotNull(message = "状态（0正常 1停用）不能为空")
    private Integer status;

    @Schema(description = "删除时间")
    private LocalDateTime deletedTime;

}