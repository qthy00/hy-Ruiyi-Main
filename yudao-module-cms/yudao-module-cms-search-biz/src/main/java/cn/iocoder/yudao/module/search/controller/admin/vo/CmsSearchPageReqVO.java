package cn.iocoder.yudao.module.search.controller.admin.vo;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * @author Lilia
 * @Description
 * @date 2025/3/24 13:41
 **/
@Schema(description = "CMS - 全文检索（内容） Request VO")
@Data
public class CmsSearchPageReqVO extends PageParam {

    @Schema(description = "关键词")
    private String query;

    @Schema(description = "是否为标题")
    private Boolean onlyTitle;

    @Schema(description = "内容类型")
    private String contentType;


}
