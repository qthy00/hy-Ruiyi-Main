package cn.iocoder.yudao.module.cms.controller.admin.columnManager.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import jakarta.validation.constraints.*;

import java.util.List;

/**
 * @author Lilia
 * @Description
 * @date 2024-05-31 17:04
 **/
@Schema(description = "管理后台 - 标签新增/修改 Request VO")
@Data
public class CmsTagSaveReqVO {

    @Schema(description = "编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "19160")
    private Long id;

    @Schema(description = "标签名", requiredMode = Schema.RequiredMode.REQUIRED, example = "张三")
    @NotEmpty(message = "标签名不能为空")
    private String name;

    @Schema(description = "所属栏目ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "29518")
    private Long columnId;

    private Long siteId;

}