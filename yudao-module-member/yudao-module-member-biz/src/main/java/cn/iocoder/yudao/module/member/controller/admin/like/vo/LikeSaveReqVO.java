package cn.iocoder.yudao.module.member.controller.admin.like.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import jakarta.validation.constraints.*;
/**
 * @author Lilia
 * @Description
 * @date 2024-12-19 2:54
 **/
@Schema(description = "管理后台 - 用户点赞表新增/修改 Request VO")
@Data
public class LikeSaveReqVO {

    @Schema(description = "索引id", requiredMode = Schema.RequiredMode.REQUIRED, example = "9995")
    private Long id;

    @Schema(description = "会员ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "18783")
    private Long userId;

    @Schema(description = "类型", requiredMode = Schema.RequiredMode.REQUIRED, example = "2")
    private Integer type;

    @Schema(description = "点赞信息ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "13173")
    @NotNull(message = "点赞信息ID不能为空")
    private Long dataId;

}