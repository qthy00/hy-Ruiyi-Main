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

    @Schema(description = "工具名称")
    private String name;

    @Schema(description = "工具编号")
    private Integer series;

    @Schema(description = "查询类型")
    private String queryType;

    @Schema(description = "是否分销")
    private Boolean affiliateType;
}
