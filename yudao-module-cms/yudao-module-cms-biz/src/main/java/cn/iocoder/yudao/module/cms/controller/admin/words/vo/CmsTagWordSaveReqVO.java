package cn.iocoder.yudao.module.cms.controller.admin.words.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import jakarta.validation.constraints.*;

@Schema(description = "管理后台 - 标签词新增/修改 Request VO")
@Data
public class CmsTagWordSaveReqVO {

    @Schema(description = "主键ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "4967")
    private Long id;

    @Schema(description = "分组ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "6541")
    @NotNull(message = "分组ID不能为空")
    private Long groupId;

    @Schema(description = "词汇", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty(message = "词汇不能为空")
    private String word;

    @Schema(description = "编码", requiredMode = Schema.RequiredMode.REQUIRED)
    private String code;

    @Schema(description = "跳转链接", requiredMode = Schema.RequiredMode.REQUIRED)
    private String logo;


    @Schema(description = "排序标识", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long sortFlag;

    @Schema(description = "备注", requiredMode = Schema.RequiredMode.REQUIRED, example = "你猜")
    private String remark;

    @Schema(description = "所属内容类型")
    private String type;

    @Schema(description = "是否需要静态化列表")
    private Boolean forList;


}