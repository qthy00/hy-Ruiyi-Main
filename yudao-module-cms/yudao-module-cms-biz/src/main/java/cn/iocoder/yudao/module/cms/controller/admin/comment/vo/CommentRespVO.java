package cn.iocoder.yudao.module.cms.controller.admin.comment.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;
import com.alibaba.excel.annotation.*;

@Schema(description = "管理后台 - CMS回复 Response VO")
@Data
@ExcelIgnoreUnannotated
public class CommentRespVO {

    @Schema(description = "ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "29151")
    @ExcelProperty("ID")
    private Long id;

    @Schema(description = "评论用户ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "2191")
    @ExcelProperty("评论用户ID")
    private Long uid;

    @Schema(description = "父级评论ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "23393")
    @ExcelProperty("父级评论ID")
    private Long parentId;

    @Schema(description = "回复用户ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "8642")
    @ExcelProperty("回复用户ID")
    private Long replyUid;

    @Schema(description = "回复数", requiredMode = Schema.RequiredMode.REQUIRED, example = "16313")
    @ExcelProperty("回复数")
    private Integer replyCount;

    @Schema(description = "评论对象类型", requiredMode = Schema.RequiredMode.REQUIRED, example = "2")
    @ExcelProperty("评论对象类型")
    private String sourceType;

    @Schema(description = "评论对象ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "1205")
    @ExcelProperty("评论对象ID")
    private String sourceId;

    @Schema(description = "评论内容", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("评论内容")
    private String content;

    @Schema(description = "评论点赞数", requiredMode = Schema.RequiredMode.REQUIRED, example = "7703")
    @ExcelProperty("评论点赞数")
    private Integer likeCount;

    @Schema(description = "评论审核状态", requiredMode = Schema.RequiredMode.REQUIRED, example = "2")
    @ExcelProperty("评论审核状态")
    private Integer auditStatus;

    @Schema(description = "IP地址", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("IP地址")
    private String ip;

    @Schema(description = "属地")
    @ExcelProperty("属地")
    private String location;

    @Schema(description = "客户端类型", example = "1")
    @ExcelProperty("客户端类型")
    private String clientType;

    @Schema(description = "User-Agent")
    @ExcelProperty("User-Agent")
    private String userAgent;

    @Schema(description = "创建时间", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("创建时间")
    private LocalDateTime createTime;

}