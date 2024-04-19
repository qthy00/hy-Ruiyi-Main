package cn.iocoder.yudao.module.cms.controller.admin.config.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

/**
 * @author Lilia
 * @Description
 * @date 2024/4/19 18:05
 **/
@Schema(description = "CMS - 数据表表和字段的新增/修改 Request VO")
@Data
public class CmsDataUpdateReqVO {
    @Valid // 校验内嵌的字段
    @NotNull(message = "表定义不能为空")
    private CmsDataTableSaveReqVO table;

    private List<CmsDataColumnSaveReqVO> columns;
}
