package cn.iocoder.yudao.module.cms.controller.admin.content.vo;

import cn.iocoder.yudao.module.system.api.user.dto.AdminUserRespDTO;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

/**
 * @author Lilia
 * @Description
 * @date 2025/3/9 01:47
 **/
@Schema(description = "管理后台 - 内容信息排序 Request VO")
@Data
public class SortContentReqVO {


    @Schema(description = "排序内容ID")
    @NotEmpty
    public Long contentId;

    @Schema(description = "排序目标内容ID")
    @NotEmpty
    public Long targetContentId;

    @Schema(description = "操作人")
    private AdminUserRespDTO operator;
}
