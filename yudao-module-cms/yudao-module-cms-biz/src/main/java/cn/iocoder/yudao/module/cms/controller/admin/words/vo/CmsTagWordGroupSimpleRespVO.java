package cn.iocoder.yudao.module.cms.controller.admin.words.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * @author Lilia
 * @Description
 * @date 2025/2/28 18:17
 **/
@Schema(description = "管理后台 - 标签词组 Response VO")
@Data
public class CmsTagWordGroupSimpleRespVO {
    @Schema(description = "主键ID",  example = "3963")
    private Long id;

    @Schema(description = "主键ID",  example = "3963")
    private Long parentId;

    @Schema(description = "名称",  example = "王五")
    private String name;

    @Schema(description = "唯一编码")
    private String code;

}
