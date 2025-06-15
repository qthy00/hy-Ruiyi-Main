package cn.iocoder.yudao.module.cms.controller.admin.content.vo;

import cn.iocoder.yudao.module.system.api.user.dto.AdminUserRespDTO;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * @author Lilia
 * @Description
 * @date 2025/3/8 23:15
 **/
@Schema(description = "管理后台 - 操作内容信息 Request VO")
@Data
public class OpContentReqVO {

    @Schema(description = "复制类型")
    public Integer copyType;

    @Schema(description = "内容IDs")
    @NotEmpty
    public List<Long> ids;

    @Schema(description = "目标栏目IDs")
    public List<Long> catalogIds;

    @Schema(description = "目标栏目ID")
    public Long catalogId;

    @Schema(description = "源栏目ID")
    public Long fromCatalogId;

    @Schema(description = "操作人")
    private AdminUserRespDTO operator;

    @Schema(description = "置顶结束时间")
    public LocalDateTime topEndTime;

    @Schema(description = "内容属性")
    private String attr;
}
