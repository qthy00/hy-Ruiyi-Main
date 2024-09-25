package cn.iocoder.yudao.module.cms.controller.admin.config.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

/**
 * @author Lilia
 * @Description
 * @date 2024/4/19 23:26
 **/
@Schema(description = "CMS - 数据表和字段的明细 Response VO")
@Data
public class CmsDataDetailRespVO {
    @Schema(description = "表定义")
    private CmsDataTableRespVO table;

    @Schema(description = "字段定义")
    private List<CmsDataColumnRespVO> columns;
}
