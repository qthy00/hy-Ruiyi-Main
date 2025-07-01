package cn.iocoder.yudao.module.tools.controller.admin.games.props.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

import java.time.LocalDateTime;
import com.alibaba.excel.annotation.*;

@Schema(description = "管理后台 - 道具物品（方块大陆） Response VO")
@Data
@ExcelIgnoreUnannotated
public class ToolsGamesPropsRespVO {

    @Schema(description = "索引", requiredMode = Schema.RequiredMode.REQUIRED, example = "2512")
    @ExcelProperty("索引")
    private Integer id;

    @Schema(description = "道具类型，1武器，2防具，3材料，4其他", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @ExcelProperty("道具类型，1武器，2防具，3材料，4其他")
    private Integer type;

    @Schema(description = "道具背景色，1=#dcdedf，2=#66e176，3=#35b8e4，4=#b143e1，5=#dfbb3b，6=", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("道具背景色，1=#dcdedf，2=#66e176，3=#35b8e4，4=#b143e1，5=#dfbb3b，6=")
    private Integer color;

    @Schema(description = "T级，T1，T2等", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("T级，T1，T2等")
    private Integer level;

    @Schema(description = "道具名称", requiredMode = Schema.RequiredMode.REQUIRED, example = "王五")
    @ExcelProperty("道具名称")
    private String name;

    @Schema(description = "图片链接", requiredMode = Schema.RequiredMode.REQUIRED, example = "https://www.qthy.cc")
    @ExcelProperty("图片链接")
    private String fileUrl;

    @Schema(description = "是否禁用，0可用，非0禁用", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @ExcelProperty("是否禁用，0可用，非0禁用")
    private Integer status;

    @Schema(description = "排序号", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("排序号")
    private Integer sort;

    @Schema(description = "创建时间", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("创建时间")
    private LocalDateTime createTime;

}