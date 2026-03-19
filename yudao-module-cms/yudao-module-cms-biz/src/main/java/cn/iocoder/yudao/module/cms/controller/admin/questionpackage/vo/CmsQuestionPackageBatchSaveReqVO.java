package cn.iocoder.yudao.module.cms.controller.admin.questionpackage.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

@Schema(description = "管理后台 - 题库套餐批量新增 Request VO")
@Data
public class CmsQuestionPackageBatchSaveReqVO {

    @Schema(description = "关联栏目ID列表", requiredMode = Schema.RequiredMode.REQUIRED, example = "[100, 101, 102]")
    @NotEmpty(message = "关联栏目ID列表不能为空")
    private List<Long> columnIds;

    @Schema(description = "套餐价格（单位：分）", requiredMode = Schema.RequiredMode.REQUIRED, example = "9900")
    @NotNull(message = "套餐价格不能为空")
    private Integer price;

    @Schema(description = "原价（单位：分）", example = "19900")
    private Integer originalPrice;

    @Schema(description = "有效期（天），0表示永久有效", example = "30")
    private Integer validDays;

    @Schema(description = "题目数量限制，0表示不限制", example = "0")
    private Integer questionLimit;

    @Schema(description = "允许做题次数，0表示不限制", example = "100")
    private Integer practiceLimit;

    @Schema(description = "套餐描述")
    private String description;

    @Schema(description = "套餐图标")
    private String icon;

    @Schema(description = "排序", example = "0")
    private Integer sort;

    @Schema(description = "状态 0-启用 1-禁用", example = "0")
    private Integer status;

}
