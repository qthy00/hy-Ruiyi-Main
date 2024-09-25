package cn.iocoder.yudao.module.cms.controller.admin.config.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import java.time.LocalDateTime;
import com.alibaba.excel.annotation.*;
/**
 * @author Lilia
 * @Description
 * @date 2024-05-19 4:51
 **/
@Schema(description = "管理后台 - 组合数据详情 Response VO")
@Data
@ExcelIgnoreUnannotated
public class CmsSettingsGroupDataRespVO {

    @Schema(description = "组合数据详情ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "4880")
    @ExcelProperty("组合数据详情ID")
    private Long id;

    @Schema(description = "对应的数据组id", requiredMode = Schema.RequiredMode.REQUIRED, example = "18131")
    @ExcelProperty("对应的数据组id")
    private Long gid;

    @Schema(description = "数据组对应的数据值")
    @ExcelProperty("数据组对应的数据值")
    private String value;

    @Schema(description = "数据排序", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("数据排序")
    private Integer sort;

    @Schema(description = "状态（1：开启；2：关闭；）", requiredMode = Schema.RequiredMode.REQUIRED, example = "2")
    @ExcelProperty("状态（1：开启；2：关闭；）")
    private Integer status;

    @Schema(description = "创建时间")
    @ExcelProperty("创建时间")
    private LocalDateTime createTime;

    //
    //public CmsSettingsGroupDataRespVO(Long id, Long gid, Integer sort, LocalDateTime createTime, Boolean status, Map<String, Object> value) {
    //    this.id = id;
    //    this.gid = gid;
    //    this.sort = sort;
    //    this.createTime = createTime;
    //    this.status = status;
    //    this.value = value;
    //}

}