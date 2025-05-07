package cn.iocoder.yudao.module.cms.controller.admin.advertisement.vo;

import lombok.*;
import io.swagger.v3.oas.annotations.media.Schema;
import cn.iocoder.yudao.framework.common.pojo.PageParam;

@Schema(description = "管理后台 - 广告分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class CmsAdvertisementPageReqVO extends PageParam {

    @Schema(description = "所属广告位ID", example = "29807")
    private Long adSpaceId;

    @Schema(description = "名称", example = "王五")
    private String name;

    @Schema(description = "状态", example = "1")
    private Integer status;

}