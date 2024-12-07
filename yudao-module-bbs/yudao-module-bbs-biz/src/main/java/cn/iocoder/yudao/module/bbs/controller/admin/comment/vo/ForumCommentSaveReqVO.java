package cn.iocoder.yudao.module.bbs.controller.admin.comment.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import jakarta.validation.constraints.*;

@Schema(description = "管理后台 - 论坛评论新增/修改 Request VO")
@Data
public class ForumCommentSaveReqVO {

    @Schema(description = "索引ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "8176")
    private Long id;

    @Schema(description = "用户唯一ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "4908")
    @NotEmpty(message = "用户唯一ID不能为空")
    private String uid;

    @Schema(description = "帖子ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "16098")
    @NotNull(message = "帖子ID不能为空")
    private Long postId;

    @Schema(description = "是否为员工", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "是否为员工不能为空")
    private Boolean staff;

    @Schema(description = "话题", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty(message = "话题不能为空")
    private String content;

    @Schema(description = "排序", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "排序不能为空")
    private Integer sort;

    @Schema(description = "IP地址", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty(message = "IP地址不能为空")
    private String ip;

    @Schema(description = "状态 10.待审核 20.已发布 110.待审核用户删除 120.已发布用户删除 100010.待审核员工删除 100020.已发布员工删除", requiredMode = Schema.RequiredMode.REQUIRED, example = "2")
    @NotNull(message = "状态 10.待审核 20.已发布 110.待审核用户删除 120.已发布用户删除 100010.待审核员工删除 100020.已发布员工删除不能为空")
    private Integer status;

}