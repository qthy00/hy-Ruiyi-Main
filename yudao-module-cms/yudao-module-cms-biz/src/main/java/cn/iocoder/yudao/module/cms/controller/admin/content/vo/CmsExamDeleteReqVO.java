package cn.iocoder.yudao.module.cms.controller.admin.content.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

import java.util.List;

/**
 * @author Lilia
 * @Description
 * @date 2024/4/26 22:43
 **/
@Schema(description = "CMS - 信息删除 Request VO")
@Data
public class CmsExamDeleteReqVO {

    @Schema(description = "删除id集")
    private List<Long> ids;

    private Long siteId;


    @Schema(description = "合并id集")
    private List<List<Long>> idsList;
}
