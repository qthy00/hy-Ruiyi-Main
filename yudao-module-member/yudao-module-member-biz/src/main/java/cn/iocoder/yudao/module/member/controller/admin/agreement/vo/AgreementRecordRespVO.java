package cn.iocoder.yudao.module.member.controller.admin.agreement.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;
import com.alibaba.excel.annotation.*;

@Schema(description = "管理后台 - 用户签署协议记录 Response VO")
@Data
@ExcelIgnoreUnannotated
public class AgreementRecordRespVO {

    @Schema(description = "索引ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "26022")
    @ExcelProperty("索引ID")
    private Long id;

    @Schema(description = "用户ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "2215")
    @ExcelProperty("用户ID")
    private String userId;

    @Schema(description = "协议内容id", requiredMode = Schema.RequiredMode.REQUIRED, example = "28421")
    @ExcelProperty("协议内容id")
    private String agreementId;

    @Schema(description = "协议标题")
    @ExcelProperty("协议标题")
    private String agreementTitle;

    @Schema(description = "协议版本")
    @ExcelProperty("协议版本")
    private String version;

    @Schema(description = "是否已签署", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("是否已签署")
    private Boolean signed;

    @Schema(description = "签署时间", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("签署时间")
    private LocalDateTime signedTime;

    @Schema(description = "IP", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("IP")
    private String ip;

    @Schema(description = "创建时间", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("创建时间")
    private LocalDateTime createTime;

}