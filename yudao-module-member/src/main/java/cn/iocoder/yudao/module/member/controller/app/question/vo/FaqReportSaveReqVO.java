package cn.iocoder.yudao.module.member.controller.app.question.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

@Schema(description = "管理后台 - 用户问题反馈新增 Request VO")
@Data
public class FaqReportSaveReqVO {

    @Schema(description = "问题分类")
    private Integer category;

    @Schema(description = "联系方式")
    private String email;

    @Schema(description = "信息ID")
    private Long dataId;

    @Schema(description = "问题标题")
    private String question;

    @Schema(description = "补充说明")
    private String description;

    @Schema(description = "附件")
    private List<String> attachments;

    @Schema(description = "备注")
    private String remark;


}