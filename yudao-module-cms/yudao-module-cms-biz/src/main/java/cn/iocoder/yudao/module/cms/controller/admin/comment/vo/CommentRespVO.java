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

    @Schema(description = "索引ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "6945")
    @ExcelProperty("索引ID")
    private Long id;

    @Schema(description = "用户唯一ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "6821")
    @ExcelProperty("用户唯一ID")
    private String uid;

    @Schema(description = "用户昵称", requiredMode = Schema.RequiredMode.REQUIRED, example = "赵六")
    @ExcelProperty("用户昵称")
    private String nickname;

    @Schema(description = "信息ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "5339")
    @ExcelProperty("信息ID")
    private Long postId;

    @Schema(description = "是否为员工", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("是否为员工")
    private Boolean staff;

    @Schema(description = "图片地址", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("图片地址")
    private List<String> media;

    @Schema(description = "评论内容", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("评论内容")
    private String content;

    @Schema(description = "排序", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("排序")
    private Integer sort;

    @Schema(description = "IP地址", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("IP地址")
    private String ip;

    @Schema(description = "属地", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("属地")
    private String area;

    @Schema(description = "赞同数", requiredMode = Schema.RequiredMode.REQUIRED, example = "5746")
    @ExcelProperty("赞同数")
    private Long likeCount;

    @Schema(description = "不赞同数", requiredMode = Schema.RequiredMode.REQUIRED, example = "6272")
    @ExcelProperty("不赞同数")
    private Long dislikeCount;

    @Schema(description = "回复数", requiredMode = Schema.RequiredMode.REQUIRED, example = "29513")
    @ExcelProperty("回复数")
    private Long replyCount;

    @Schema(description = "状态", requiredMode = Schema.RequiredMode.REQUIRED, example = "2")
    @ExcelProperty("状态")
    private Integer status;

    @Schema(description = "创建时间", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("创建时间")
    private LocalDateTime createTime;

}