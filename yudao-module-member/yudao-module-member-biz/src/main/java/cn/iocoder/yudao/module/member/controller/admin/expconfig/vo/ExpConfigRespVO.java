package cn.iocoder.yudao.module.member.controller.admin.expconfig.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import java.util.*;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;
import com.alibaba.excel.annotation.*;
import cn.iocoder.yudao.framework.excel.core.annotations.DictFormat;
import cn.iocoder.yudao.framework.excel.core.convert.DictConvert;

@Schema(description = "管理后台 - 指定行为，获取奖励配置表 Response VO")
@Data
@ExcelIgnoreUnannotated
public class ExpConfigRespVO {

    @Schema(description = "索引", requiredMode = Schema.RequiredMode.REQUIRED, example = "18468")
    @ExcelProperty("索引")
    private Long id;

    @Schema(description = "操作项唯一标识", requiredMode = Schema.RequiredMode.REQUIRED, example = "2")
    @ExcelProperty(value = "操作项唯一标识", converter = DictConvert.class)
    @DictFormat("member_action") // TODO 代码优化：建议设置到对应的 DictTypeConstants 枚举类中
    private String opType;

    @Schema(description = "等级类型", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @ExcelProperty("等级类型")
    private String levelType;

    @Schema(description = "经验值", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("经验值")
    private Integer exp;

    @Schema(description = "每日经验值生效次数上限", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("每日经验值生效次数上限")
    private Integer dayLimit;

    @Schema(description = "总经验值生效次数上限", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("总经验值生效次数上限")
    private Integer totalLimit;

    @Schema(description = "备忘")
    @ExcelProperty("备忘")
    private String text;

    @Schema(description = "状态", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @ExcelProperty("状态")
    private Boolean status;

    @Schema(description = "创建时间")
    @ExcelProperty("创建时间")
    private LocalDateTime createTime;

    @Schema(description = "删除时间")
    @ExcelProperty("删除时间")
    private LocalDateTime deletedTime;

}