package cn.iocoder.yudao.module.cms.controller.admin.core.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

/**
 * @author Lilia
 * @Description
 * @date 2025/3/22 17:30
 **/
@Getter
@Setter
@Builder
@Schema(description = "管理后台 - 获取CMS参数 Response VO")
public class CmsConfigurationDashboardVO {

    @Schema(description = "网站名称")
    private String siteName;

    @Schema(description = "站点域名")
    private String url;

    @Schema(description = "发布策略")
    private String publishStrategy;

    @Schema(description = "资源根路径", example = "http://localhost:8080/cms/")
    private String resourceRoot;


}
