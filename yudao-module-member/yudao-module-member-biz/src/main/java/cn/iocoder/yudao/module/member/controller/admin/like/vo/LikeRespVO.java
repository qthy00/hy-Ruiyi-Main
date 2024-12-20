package cn.iocoder.yudao.module.member.controller.admin.like.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import java.util.*;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;
import com.alibaba.excel.annotation.*;

@Schema(description = "管理后台 - 用户点赞表 Response VO")
@Data
@ExcelIgnoreUnannotated
public class LikeRespVO {

    @Schema(description = "索引id", requiredMode = Schema.RequiredMode.REQUIRED, example = "9995")
    @ExcelProperty("索引id")
    private Long id;

    @Schema(description = "会员ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "18783")
    @ExcelProperty("会员ID")
    private Long userId;

    @Schema(description = "点赞信息类型: 0 论坛帖子", requiredMode = Schema.RequiredMode.REQUIRED, example = "2")
    @ExcelProperty("点赞信息类型: 0 论坛帖子")
    private Integer type;

    @Schema(description = "点赞信息ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "13173")
    @ExcelProperty("点赞信息ID")
    private Long dataId;

    @Schema(description = "创建时间", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("创建时间")
    private LocalDateTime createTime;

}