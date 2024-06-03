package cn.iocoder.yudao.module.cms.controller.admin.columnManager.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

import java.time.LocalDateTime;
import com.alibaba.excel.annotation.*;
/**
 * @author Lilia
 * @Description
 * @date 2024-05-31 17:04
 **/
@Schema(description = "管理后台 - 标签 Response VO")
@Data
@ExcelIgnoreUnannotated
public class CmsTagRespVO {

    @Schema(description = "编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "19160")
    @ExcelProperty("编号")
    private Long id;

    @Schema(description = "标签名", requiredMode = Schema.RequiredMode.REQUIRED, example = "张三")
    @ExcelProperty("标签名")
    private String name;

}