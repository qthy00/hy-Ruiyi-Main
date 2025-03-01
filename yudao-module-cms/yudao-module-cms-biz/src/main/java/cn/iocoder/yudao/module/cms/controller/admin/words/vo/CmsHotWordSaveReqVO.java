package cn.iocoder.yudao.module.cms.controller.admin.words.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import jakarta.validation.constraints.*;

@Schema(description = "管理后台 - 热词新增/修改 Request VO")
@Data
public class CmsHotWordSaveReqVO {

    @Schema(description = "主键ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "3508")
    private Long id;

    @Schema(description = "分组ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "12037")
    private Long groupId;

    @Schema(description = "词汇", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty(message = "词汇不能为空")
    private String word;

    @Schema(description = "跳转链接", requiredMode = Schema.RequiredMode.REQUIRED, example = "https://www.qthy.cc")
    @NotEmpty(message = "跳转链接不能为空")
    private String url;

    @Schema(description = "跳转方式", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty(message = "跳转方式不能为空")
    private String urlTarget;

    @Schema(description = "备注", requiredMode = Schema.RequiredMode.REQUIRED, example = "你猜")
    private String remark;

}