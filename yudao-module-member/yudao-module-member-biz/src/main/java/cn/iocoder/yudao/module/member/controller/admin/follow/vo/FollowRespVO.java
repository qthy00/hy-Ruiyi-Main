package cn.iocoder.yudao.module.member.controller.admin.follow.vo;

import com.alibaba.excel.annotation.ExcelIgnoreUnannotated;
import com.alibaba.excel.annotation.ExcelProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

@Schema(description = "管理后台 - 用户关注表 Response VO")
@Data
@ExcelIgnoreUnannotated
public class FollowRespVO {

    @Schema(description = "索引", requiredMode = Schema.RequiredMode.REQUIRED, example = "17963")
    @ExcelProperty("索引")
    private Long id;

    @Schema(description = "用户UID", requiredMode = Schema.RequiredMode.REQUIRED, example = "7846")
    @ExcelProperty("用户UID")
    private Long uerId;

    @Schema(description = "关注话题id", requiredMode = Schema.RequiredMode.REQUIRED, example = "7230")
    @ExcelProperty("关注话题id")
    private Long topicId;

    @Schema(description = "关注用户id", requiredMode = Schema.RequiredMode.REQUIRED, example = "28878")
    @ExcelProperty("关注用户id")
    private Long memberId;

    @Schema(description = "类型：0 用户 1 话题", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @ExcelProperty("类型：0 用户 1 话题")
    private Integer type;

    @Schema(description = "创建时间", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("创建时间")
    private LocalDateTime createTime;

    @Schema(description = "删除时间", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("删除时间")
    private LocalDateTime deletedTime;

}