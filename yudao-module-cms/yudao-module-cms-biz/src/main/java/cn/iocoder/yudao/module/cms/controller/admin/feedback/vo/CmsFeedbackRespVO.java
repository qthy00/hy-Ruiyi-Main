package cn.iocoder.yudao.module.cms.controller.admin.feedback.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import java.util.*;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;
import com.alibaba.excel.annotation.*;

@Schema(description = "管理后台 - 用户反馈 Response VO")
@Data
@ExcelIgnoreUnannotated
public class CmsFeedbackRespVO {

    @Schema(description = "索引id", requiredMode = Schema.RequiredMode.REQUIRED, example = "17485")
    @ExcelProperty("索引id")
    private Long id;

    @Schema(description = "用户ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "16309")
    @ExcelProperty("用户ID")
    private Long userId;

    @Schema(description = "用户昵称", example = "赵六")
    @ExcelProperty("用户昵称")
    private String userNickname;

    @Schema(description = "是否匿名", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("是否匿名")
    private Boolean anonymous;

    @Schema(description = "错误类型", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    @ExcelProperty("错误类型")
    private Integer type;

    @Schema(description = "关联信息ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "16360")
    @ExcelProperty("关联信息ID")
    private Long dataId;

    @Schema(description = "反馈内容")
    @ExcelProperty("反馈内容")
    private String text;

    @Schema(description = "反馈回复")
    @ExcelProperty("反馈回复")
    private String reply;

    @Schema(description = "创建时间")
    @ExcelProperty("创建时间")
    private LocalDateTime createTime;

}