package cn.iocoder.yudao.module.activation.controller.admin.code.vo;

import cn.idev.excel.annotation.ExcelIgnoreUnannotated;
import cn.idev.excel.annotation.ExcelProperty;
import cn.iocoder.yudao.framework.excel.core.annotations.DictFormat;
import cn.iocoder.yudao.framework.excel.core.convert.DictConvert;
import cn.iocoder.yudao.framework.excel.core.convert.MoneyConvert;
import cn.iocoder.yudao.module.system.enums.DictTypeConstants;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

@Schema(description = "管理后台 - 激活码主 Response VO")
@Data
@ExcelIgnoreUnannotated
public class ActivationCodeRespVO {

    @Schema(description = "索引ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "17610")
    @ExcelProperty("索引ID")
    private Long id;

    @Schema(description = "所属批次ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "15301")
    @ExcelProperty("所属批次ID")
    private Long batchId;

    @Schema(description = "激活码", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("激活码")
    private String code;

    @Schema(description = "状态", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @ExcelProperty(value = "状态", converter = DictConvert.class)
    @DictFormat(DictTypeConstants.ACTIVATION_CODE_STATUS)
    private Integer status;

    @Schema(description = "激活时间")
    @ExcelProperty("激活时间")
    private LocalDateTime activatedTime;

    @Schema(description = "销售价格", example = "31228")
    @ExcelProperty(value ="销售价格(元)", converter = MoneyConvert.class)
    private Integer price;

    @Schema(description = "销售时间")
    private LocalDateTime soldTime;

    @Schema(description = "激活码失效时间")
    @ExcelProperty("激活码失效时间")
    private LocalDateTime expireTime;


}
