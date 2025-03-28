package cn.iocoder.yudao.module.cms.controller.admin.comment.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;
import lombok.ToString;

import java.util.List;

/**
 * @author Lilia
 * @Description
 * @date 2025/3/18 09:56
 **/
@Schema(description = "管理后台 - CMS回复分页 Request VO")
@Data
@ToString(callSuper = true)
public class AuditCommentReqVO {

    /**
     * 评论ID
     */
    @Schema(description = "评论ID")
    @NotEmpty
    private List<Long> commentIds;

    /**
     * 通过/不通过（Y/N）
     */
    @Schema(description = "通过/不通过")
    @NotEmpty
    private Boolean auditFlag;

    @Schema(description = "用户ID")
    private Long userId;
}
