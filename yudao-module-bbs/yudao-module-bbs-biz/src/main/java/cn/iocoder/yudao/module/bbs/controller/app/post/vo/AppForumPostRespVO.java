package cn.iocoder.yudao.module.bbs.controller.app.post.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import org.apache.poi.ss.formula.functions.T;
import org.checkerframework.checker.units.qual.N;

import java.time.LocalDateTime;
import java.util.List;

/**
 * @author Lilia
 * @Description
 * @date 2024-12-10 18:01
 **/
@Schema(description = "用户 APP - 帖子详情 Resp VO")
@Data
public class AppForumPostRespVO {

    @Schema(description = "编号", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    private Long id;

    @Schema(description = "用户唯一ID", requiredMode = Schema.RequiredMode.REQUIRED, example = "1")
    private String uid;

    @Schema(description = "用户昵称", requiredMode = Schema.RequiredMode.REQUIRED, example = "张三")
    private String nickname;

    @Schema(description = "用户头像")
    private String avatar;

    @Schema(description = "是否为员工")
    private Boolean staff;

    @Schema(description = "是否为精华")
    private Boolean essence;

    @Schema(description = "是否为置顶")
    private Boolean top;

    @Schema(description = "标题")
    private String title;

    @Schema(description = "摘要")
    private String content;

    @Schema(description = "可浏览用户组")
    private List<String> allowRoleViewList;

    @Schema(description = "红包ID")
    private Long redEnvelopeId;

    @Schema(description = "图像列表")
    private List<String> imageList;

    @Schema(description = "评论数")
    private Integer commentCount;

    @Schema(description = "浏览量")
    private Integer viewCount;

    @Schema(description = "赞同量")
    private Integer likeCount;

    @Schema(description = "收藏量")
    private Integer collectCount;

    @Schema(description = "话题列表")
    private List<String> topics;

    @Schema(description = "发布时间", requiredMode = Schema.RequiredMode.REQUIRED)
    private LocalDateTime createTime;

    @Schema(description = "评论权限")
    private Integer allow;

    @Schema(description = "是否为私密")
    private Boolean privacy;




}
