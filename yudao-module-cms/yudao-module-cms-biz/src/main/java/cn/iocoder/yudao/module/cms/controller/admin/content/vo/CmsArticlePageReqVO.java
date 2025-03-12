package cn.iocoder.yudao.module.cms.controller.admin.content.vo;

import lombok.*;
import java.util.*;
import io.swagger.v3.oas.annotations.media.Schema;
import cn.iocoder.yudao.framework.common.pojo.PageParam;

@Schema(description = "管理后台 - 文章详情分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class CmsArticlePageReqVO extends PageParam {

    @Schema(description = "站点ID", example = "13728")
    private Long siteId;

    @Schema(description = "文章正文（json格式）")
    private String contentHtml;

    @Schema(description = "分页标题")
    private String pageTitles;

    @Schema(description = "是否下载远程图片")
    private Boolean downloadRemoteImage;

    @Schema(description = "控件类型")
    private String format;

}