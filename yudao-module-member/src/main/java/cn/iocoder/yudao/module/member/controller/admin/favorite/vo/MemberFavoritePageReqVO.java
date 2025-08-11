package cn.iocoder.yudao.module.member.controller.admin.favorite.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.Data;
import lombok.ToString;

@Schema(description = "用户APP - 用户收藏列表 Request VO")
@Data
@ToString(callSuper = true)
public class MemberFavoritePageReqVO {

    @Schema(description = "会员ID", example = "8695")
    private Long userId;

    @Schema(description = "收藏类型: 0 论坛帖子", example = "1")
    private Integer type;

    @Schema(description = "内容类型", example = "1")
    private String contentType;

    @Schema(description = "题型", example = "1")
    private Integer questionType;

    @Schema(description = "题目来源类型", example = "1")
    private Integer sourceType;

    @Schema(description = "题目来源类型", example = "1")
    private String content;

    @Schema(description = "游标", requiredMode = Schema.RequiredMode.REQUIRED,example = "1")
    @Min(0)
    private Long offset;

    @Schema(description = "每页条数，最大值为 100", requiredMode = Schema.RequiredMode.REQUIRED, example = "10")
    @Min(value = 1, message = "每页条数最小值为 1")
    @Max(value = 100, message = "每页条数最大值为 100")
    private Integer limit = 20;






}