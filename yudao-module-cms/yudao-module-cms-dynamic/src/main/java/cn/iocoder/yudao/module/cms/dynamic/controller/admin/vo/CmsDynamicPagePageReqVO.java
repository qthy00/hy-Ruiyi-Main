package cn.iocoder.yudao.module.cms.dynamic.controller.admin.vo;

import lombok.*;
import io.swagger.v3.oas.annotations.media.Schema;
import cn.iocoder.yudao.framework.common.pojo.PageParam;

@Schema(description = "管理后台 - 动态页面分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class CmsDynamicPagePageReqVO extends PageParam {

    @Schema(description = "站点ID", example = "24342")
    private Long siteId;

    @Schema(description = "查询参数")
    private String query;



}