package cn.iocoder.yudao.module.cms.controller.app.questionpackage.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

@Schema(description = "客户端 - 题库套餐 Response VO")
@Data
public class AppCmsQuestionPackageRespVO {

    @Schema(description = "套餐ID", example = "1")
    private Long id;

    @Schema(description = "套餐名称", example = "教师资格证题库-冲刺班")
    private String name;

    @Schema(description = "关联栏目ID", example = "100")
    private Long columnId;

    @Schema(description = "套餐价格（单位：分）", example = "9900")
    private Integer price;

    @Schema(description = "原价（单位：分）", example = "19900")
    private Integer originalPrice;

    @Schema(description = "有效期（天），0表示永久", example = "30")
    private Integer validDays;

    @Schema(description = "题目数量限制，0表示不限制", example = "0")
    private Integer questionLimit;

    @Schema(description = "允许做题次数，0表示不限制", example = "100")
    private Integer practiceLimit;

    @Schema(description = "套餐描述")
    private String description;

    @Schema(description = "套餐图标")
    private String icon;

}