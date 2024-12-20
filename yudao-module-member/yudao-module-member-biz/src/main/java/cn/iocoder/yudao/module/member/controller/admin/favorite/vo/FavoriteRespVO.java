package cn.iocoder.yudao.module.member.controller.admin.favorite.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import java.util.*;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;
import com.alibaba.excel.annotation.*;

@Schema(description = "管理后台 - 用户收藏表 Response VO")
@Data
@ExcelIgnoreUnannotated
public class FavoriteRespVO {

    @Schema(description = "索引", requiredMode = Schema.RequiredMode.REQUIRED, example = "2155")
    @ExcelProperty("索引")
    private Long id;

    @Schema(description = "会员ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "8695")
    @ExcelProperty("会员ID")
    private Long userId;

    @Schema(description = "收藏类型: 0 论坛帖子", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @ExcelProperty("收藏类型: 0 论坛帖子")
    private Integer type;

    @Schema(description = "收藏信息ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "12933")
    @ExcelProperty("收藏信息ID")
    private Long dataId;

    @Schema(description = "创建时间", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("创建时间")
    private LocalDateTime createTime;

}