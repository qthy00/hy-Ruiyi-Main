package cn.iocoder.yudao.module.cms.controller.admin.comment.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

/**
 * @author Lilia
 * @Description 
 * @date 2025/5/27 03:50
 **/
@Schema(description = "管理后台 - CMS审核评论 Request VO")
@Data
public class AuditCommentReqVO {

     @Schema(description = "用户ID")
     private Long userId;

     @Schema(description = "信息ID")
     @NotNull
     private List<Long> ids;

     @Schema(description = "信息状态")
     private Integer status;

     @Schema(description = "审核状态")
     private Boolean auditFlag;
}
