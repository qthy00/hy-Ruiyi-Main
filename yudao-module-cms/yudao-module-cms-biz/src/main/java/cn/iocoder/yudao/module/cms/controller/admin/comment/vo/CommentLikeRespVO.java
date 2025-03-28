package cn.iocoder.yudao.module.cms.controller.admin.comment.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;
import com.alibaba.excel.annotation.*;

@Schema(description = "管理后台 - CMS回复点赞 Response VO")
@Data
@ExcelIgnoreUnannotated
public class CommentLikeRespVO {

    @Schema(description = "ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "7357")
    @ExcelProperty("ID")
    private Long id;

    @Schema(description = "评论ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "30797")
    @ExcelProperty("评论ID")
    private Long commentId;

    @Schema(description = "点赞用户ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "8556")
    @ExcelProperty("点赞用户ID")
    private Long uid;

    @Schema(description = "创建时间", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("创建时间")
    private LocalDateTime createTime;

}