package cn.iocoder.yudao.module.tools.controller.admin.games.props.vo;

import lombok.*;
import io.swagger.v3.oas.annotations.media.Schema;
import cn.iocoder.yudao.framework.common.pojo.PageParam;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;

import static cn.iocoder.yudao.framework.common.util.date.DateUtils.FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND;

@Schema(description = "管理后台 - 道具物品（方块大陆）分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class ToolsGamesPropsPageReqVO extends PageParam {

    @Schema(description = "道具类型，1武器，2防具，3材料，4其他", example = "1")
    private Integer type;

    @Schema(description = "道具背景色，1=#dcdedf，2=#66e176，3=#35b8e4，4=#b143e1，5=#dfbb3b，6=")
    private Integer color;

    @Schema(description = "T级，T1，T2等")
    private Integer level;

    @Schema(description = "道具名称", example = "王五")
    private String name;

    @Schema(description = "图片链接", example = "https://www.qthy.cc")
    private String fileUrl;

    @Schema(description = "是否禁用，0可用，非0禁用", example = "1")
    private Integer status;

    @Schema(description = "排序号")
    private Integer sort;


}