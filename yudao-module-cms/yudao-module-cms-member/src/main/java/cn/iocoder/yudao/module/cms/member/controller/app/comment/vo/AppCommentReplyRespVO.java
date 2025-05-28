package cn.iocoder.yudao.module.cms.member.controller.app.comment.vo;

import com.alibaba.excel.annotation.ExcelIgnoreUnannotated;
import com.alibaba.excel.annotation.ExcelProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Schema(description = "管理后台 - CMS回复 Response VO")
@Data
@ExcelIgnoreUnannotated
public class AppCommentReplyRespVO {

    @Schema(description = "索引ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "6945")
    @ExcelProperty("索引ID")
    private Long id;

    @Schema(description = "评论ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "27019")
    @ExcelProperty("评论ID")
    private Long commentId;

    @Schema(description = "用户唯一ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "6821")
    @ExcelProperty("用户唯一ID")
    private Long uid;

    @Schema(description = "用户头像", requiredMode = Schema.RequiredMode.REQUIRED, example = "https://www.iocoder.cn/xx.png")
    @ExcelProperty("用户头像")
    private String avatar;

    @Schema(description = "用户昵称", requiredMode = Schema.RequiredMode.REQUIRED, example = "赵六")
    @ExcelProperty("用户昵称")
    private String nickname;

    @Schema(description = "父回复ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "31542")
    @ExcelProperty("父回复ID")
    private Long pid;

    @Schema(description = "被回复用户ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "29642")
    @ExcelProperty("被回复用户ID")
    private Long toUid;

    @Schema(description = "被回复用户", requiredMode = Schema.RequiredMode.REQUIRED, example = "29642")
    @ExcelProperty("被回复用户")
    private String toNickname;

    @Schema(description = "图片地址", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("图片地址")
    private List<String> media;

    @Schema(description = "评论内容", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("评论内容")
    private String content;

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

    @Schema(description = "创建时间", requiredMode = Schema.RequiredMode.REQUIRED)
    @ExcelProperty("创建时间")
    private LocalDateTime createTime;


}