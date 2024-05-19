package cn.iocoder.yudao.module.cms.controller.admin.config.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import jakarta.validation.constraints.*;
/**
 * @author Lilia
 * @Description
 * @date 2024-05-19 4:51
 **/
@Schema(description = "管理后台 - 组合数据详情新增/修改 Request VO")
@Data
public class CmsSettingsGroupDataSaveReqVO {

    @Schema(description = "组合数据详情ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "4880")
    private Long id;

    @Schema(description = "对应的数据组id", requiredMode = Schema.RequiredMode.REQUIRED, example = "18131")
    @NotNull(message = "对应的数据组id不能为空")
    private Long gid;

    @Schema(description = "数据组对应的数据值（json数据）")
    private String value;

    @Schema(description = "添加数据时间", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "添加数据时间不能为空")
    private Integer addTime;

    @Schema(description = "数据排序", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "数据排序不能为空")
    private Integer sort;

    @Schema(description = "状态（1：开启；2：关闭；）", requiredMode = Schema.RequiredMode.REQUIRED, example = "2")
    @NotNull(message = "状态（1：开启；2：关闭；）不能为空")
    private Boolean status;

}