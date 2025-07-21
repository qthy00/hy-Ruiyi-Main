package cn.iocoder.yudao.module.member.controller.admin.question.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;

import org.checkerframework.checker.units.qual.N;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;
import com.alibaba.excel.annotation.*;

@Schema(description = "管理后台 - 用户问题反馈 Response VO")
@Data
@ExcelIgnoreUnannotated
public class FaqQuestionRespVO {

    @Schema(description = "索引ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "22023")
    @ExcelProperty("索引ID")
    private Long id;

    @Schema(description = "用户ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "2868")
    @ExcelProperty("用户ID")
    private Long userId;

    @Schema(description = "用户名", requiredMode = Schema.RequiredMode.REQUIRED, example = "2868")
    @ExcelProperty("用户名")
    private String userName;

    @Schema(description = "联系方式")
    @ExcelProperty("联系方式")
    private String contact;

    @Schema(description = "问题标题")
    @ExcelProperty("问题标题")
    private String question;

    @Schema(description = "补充说明", requiredMode = Schema.RequiredMode.REQUIRED, example = "随便")
    @ExcelProperty("补充说明")
    private String description;

    @Schema(description = "管理员答复内容")
    @ExcelProperty("管理员答复内容")
    private String reply;

    @Schema(description = "问题分类", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("问题分类")
    private Integer category;

    @Schema(description = "问题分类", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("问题分类")
    private String categoryName;

    @Schema(description = "状态", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @ExcelProperty("状态")
    private Integer status;

    @Schema(description = "状态", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @ExcelProperty("状态")
    private String statusName;

    @Schema(description = "是否公开到FAQ", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("是否公开到FAQ")
    private Boolean isPublic;

    @Schema(description = "排序", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("排序")
    private Integer sort;

    @Schema(description = "回复时间")
    @ExcelProperty("回复时间")
    private LocalDateTime repliedAt;

    @Schema(description = "回复人")
    @ExcelProperty("回复人")
    private String repliedBy;

    @Schema(description = "创建时间", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("创建时间")
    private LocalDateTime createTime;

    @Schema(description = "附件")
    @ExcelProperty("附件")
    private List<String> attachments;

}