package cn.iocoder.yudao.module.cms.controller.app.content.vo;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * @author Lilia
 * @Description
 * @date 2025/6/30 23:45
 **/
@Schema(description = "用户 App - 在线工具库 Request VO")
@Data
public class CmsToolsReqVO extends PageParam {

    @Schema(description = "站点ID")
    private Long siteId;

    @Schema(description = "分类ID")
    private Long categoryId;


}
