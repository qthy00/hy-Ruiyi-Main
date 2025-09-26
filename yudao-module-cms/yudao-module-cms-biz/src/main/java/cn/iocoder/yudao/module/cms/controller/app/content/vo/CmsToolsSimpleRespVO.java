package cn.iocoder.yudao.module.cms.controller.app.content.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * @author Lilia
 * @Description
 * @date 2025/6/30 23:49
 **/
@Data
@Schema(description = "用户 APP - 在线工具库 Response VO")
public class CmsToolsSimpleRespVO {

    @Schema(description = "工具ID")
    private Long contentId;

    @Schema(description = "工具名")
    private String name;

}
