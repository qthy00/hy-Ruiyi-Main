package cn.iocoder.yudao.module.cms.controller.admin.content.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

/**
 * @author Lilia
 * @Description
 * @date 2024/4/26 22:43
 **/
@Schema(description = "CMS - 信息删除 Request VO")
@Data
public class CmsContentDeleteReqVO {
    @Schema(description = "所属表名")
    private String tableName;

    @Schema(description = "删除id集")
    private List<Long> ids;

    private Long siteId;
}
