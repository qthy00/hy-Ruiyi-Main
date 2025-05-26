package cn.iocoder.yudao.module.bbs.controller.admin.post.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;
import java.util.*;
import jakarta.validation.constraints.*;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;
/**
 * @author Lilia
 * @Description
 * @date 2024-12-09 21:06
 **/
@Schema(description = "论坛帖子新增/修改 Request VO")
@Data
public class ForumPostSaveReqVO {

    @Schema(description = "索引ID", example = "32502")
    private Long id;

    @Schema(description = "用户唯一码", requiredMode = Schema.RequiredMode.REQUIRED, example = "12003")
    private String uid;

    @Schema(description = "话题ID", example = "22412")
    private List<String> topicIds;

    @Schema(description = "是否允许评论")
    private Integer allow;

    @Schema(description = "标题")
    private String title;

    @Schema(description = "内容", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty(message = "内容不能为空")
    private String content;

    @Schema(description = "媒体文件")
    private List<String> images;

    @Schema(description = "是否为员工")
    private Boolean staff;

    @Schema(description = "状态")
    private Integer status;

    @Schema(description = "是否设置为私密")
    private Boolean privacy;

}