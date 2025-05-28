package cn.iocoder.yudao.module.cms.controller.admin.comment.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;
import com.alibaba.excel.annotation.*;

@Schema(description = "管理后台 - 论坛回复 Response VO")
@Data
@ExcelIgnoreUnannotated
public class CommentReplyRespVO extends CommentRespVO{


    @Schema(description = "父回复ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "31542")
    @ExcelProperty("父回复ID")
    private Long pid;

    @Schema(description = "被回复用户ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "29642")
    @ExcelProperty("被回复用户ID")
    private Long toUid;

    @Schema(description = "被回复用户", requiredMode = Schema.RequiredMode.REQUIRED, example = "29642")
    @ExcelProperty("被回复用户")
    private String toNickname;

    @Schema(description = "评论ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "27019")
    @ExcelProperty("评论ID")
    private Long commentId;


}