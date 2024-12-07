package cn.iocoder.yudao.module.bbs.controller.admin.reply.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import jakarta.validation.constraints.*;

@Schema(description = "管理后台 - 论坛回复新增/修改 Request VO")
@Data
public class ReplySaveReqVO {

    @Schema(description = "索引ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "4216")
    private Long id;

    @Schema(description = "父回复ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "3928")
    @NotNull(message = "父回复ID不能为空")
    private Long pid;

    @Schema(description = "用户唯一ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "11447")
    @NotEmpty(message = "用户唯一ID不能为空")
    private String uid;

    @Schema(description = "被回复用户ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "17101")
    @NotEmpty(message = "被回复用户ID不能为空")
    private String toUid;

    @Schema(description = "评论ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "19855")
    @NotNull(message = "评论ID不能为空")
    private Long commentId;

    @Schema(description = "是否为员工", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "是否为员工不能为空")
    private Boolean staff;

    @Schema(description = "内容", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty(message = "内容不能为空")
    private String content;

    @Schema(description = "排序", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "排序不能为空")
    private Integer sort;

    @Schema(description = "IP地址", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty(message = "IP地址不能为空")
    private String ip;

    @Schema(description = "状态 10.待审核 20.已发布 ", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @NotNull(message = "状态 10.待审核 20.已发布 不能为空")
    private Integer status;

}