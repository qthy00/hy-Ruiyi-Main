package cn.iocoder.yudao.module.cms.controller.admin.content.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

/**
 * @author Lilia
 * @Description
 * @date 2025/3/8 23:15
 **/
@Schema(description = "管理后台 - 操作内容信息 Request VO")
@Data
public class PublishContentReqVO {

    @Schema(description = "内容IDs")
    public List<Long> ids;

    @Schema(description = "内容类型")
    public List<String> types;

    @Schema(description = "内容状态")
    private String status;
}
