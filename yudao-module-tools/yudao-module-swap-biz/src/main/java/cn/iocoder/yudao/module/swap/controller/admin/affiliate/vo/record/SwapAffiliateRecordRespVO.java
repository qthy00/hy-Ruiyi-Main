package cn.iocoder.yudao.module.swap.controller.admin.affiliate.vo.record;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

import java.time.LocalDateTime;
import com.alibaba.excel.annotation.*;

@Schema(description = "管理后台 - 佣金记录 Response VO")
@Data
@ExcelIgnoreUnannotated
public class SwapAffiliateRecordRespVO extends AffiliateRecordBaseVO {

    @Schema(description = "编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "19836")
    @ExcelProperty("编号")
    private Integer id;

    @Schema(description = "创建时间", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("创建时间")
    private LocalDateTime createTime;

    // ========== 用户信息 ==========

    @Schema(description = "用户头像", example = "https://www.qthy.cc/xxx.png")
    private String userAvatar;
    @Schema(description = "用户昵称", example = "李四")
    private String userNickname;

    // ========== 来源用户信息 ==========

    @Schema(description = "来源用户头像", example = "https://www.qthy.cc/xxx.png")
    private String sourceUserAvatar;
    @Schema(description = "来源用户昵称", example = "李四")
    private String sourceUserNickname;

}