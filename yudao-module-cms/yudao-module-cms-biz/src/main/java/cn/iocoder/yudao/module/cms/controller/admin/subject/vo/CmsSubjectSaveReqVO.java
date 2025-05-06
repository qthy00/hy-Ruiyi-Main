package cn.iocoder.yudao.module.cms.controller.admin.subject.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import jakarta.validation.constraints.*;

/**
 * @author Lilia
 * @Description
 * @date 2024-05-31 17:04
 **/
@Schema(description = "管理后台 - 科目新增/修改 Request VO")
@Data
public class CmsSubjectSaveReqVO {

    @Schema(description = "编号")
    private Long id;

    @Schema(description = "科目名")
    private String name;

    @Schema(description = "科目简称")
    private String aliasName;

    @Schema(description = "所属栏目ID")
    private Long categoryId;

    private Long siteId;

    private Integer isDefault;

    private Integer myOrder;

}